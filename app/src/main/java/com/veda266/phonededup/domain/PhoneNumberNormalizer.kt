package com.veda266.phonededup.domain

fun normalizePhoneNumber(input: String): String {
    val digits = input.filter(Char::isDigit)
    return if (digits.isEmpty()) "" else "+" + digits
}

fun isLikelySpam(reportCount: Int): Boolean = reportCount >= 3
