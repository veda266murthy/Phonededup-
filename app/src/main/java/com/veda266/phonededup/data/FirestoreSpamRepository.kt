package com.veda266.phonededup.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreSpamRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : SpamRepository {

    override suspend fun lookup(normalizedNumber: String): SpamNumber? {
        val document = firestore.collection("spam_numbers")
            .document(normalizedNumber.documentId())
            .get()
            .await()
        if (!document.exists()) return null
        return SpamNumber(
            number = normalizedNumber,
            reportCount = (document.getLong("reportCount") ?: 0L).toInt(),
            reasons = readReasons(document.get("reasons"))
        )
    }

    override suspend fun report(normalizedNumber: String, reason: String): SpamNumber {
        val document = firestore.collection("spam_numbers")
            .document(normalizedNumber.documentId())
        val cleanReason = reason.trim().ifEmpty { "Unwanted call" }

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(document)
            val currentCount = (snapshot.getLong("reportCount") ?: 0L).toInt()
            val reasons = readReasons(snapshot.get("reasons")).toMutableMap()
            reasons[cleanReason] = (reasons[cleanReason] ?: 0) + 1
            val updated = SpamNumber(normalizedNumber, currentCount + 1, reasons)
            transaction.set(document, mapOf(
                "number" to normalizedNumber,
                "reportCount" to updated.reportCount,
                "reasons" to reasons,
                "updatedAt" to System.currentTimeMillis()
            ), SetOptions.merge())
            updated
        }.await()

        return lookup(normalizedNumber) ?: SpamNumber(normalizedNumber, 1, mapOf(cleanReason to 1))
    }

    private fun readReasons(value: Any?): Map<String, Int> {
        val raw = value as? Map<*, *> ?: return emptyMap()
        return raw.entries.associate { (key, count) ->
            key.toString() to (count as? Number)?.toInt().orIfZero()
        }
    }

    private fun String.documentId(): String = replace("/", "_").replace("+", "plus_")
}

private fun Int?.orIfZero(): Int = this ?: 0
