package com.veda266.phonededup.data

interface SpamRepository {
    suspend fun lookup(normalizedNumber: String): SpamNumber?
    suspend fun report(normalizedNumber: String, reason: String): SpamNumber
}

data class SpamNumber(
    val number: String = "",
    val reportCount: Int = 0,
    val reasons: Map<String, Int> = emptyMap()
)
