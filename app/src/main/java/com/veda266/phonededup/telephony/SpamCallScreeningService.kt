package com.veda266.phonededup.telephony

import android.telecom.Call
import android.telecom.CallScreeningService
import com.google.firebase.firestore.FirebaseFirestore
import com.veda266.phonededup.domain.normalizePhoneNumber

class SpamCallScreeningService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        val rawNumber = callDetails.handle?.schemeSpecificPart
        val normalized = normalizePhoneNumber(rawNumber.orEmpty())
        if (normalized.isBlank()) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val documentId = normalized.replace("/", "_").replace("+", "plus_")
        FirebaseFirestore.getInstance()
            .collection("spam_numbers")
            .document(documentId)
            .get()
            .addOnSuccessListener { snapshot ->
                val count = (snapshot.getLong("reportCount") ?: 0L).toInt()
                val response = CallResponse.Builder()
                    .setRejectCall(count >= 3)
                    .setSkipCallLog(false)
                    .setSkipNotification(false)
                    .build()
                respondToCall(callDetails, response)
            }
            .addOnFailureListener {
                respondToCall(callDetails, CallResponse.Builder().build())
            }
    }
}
