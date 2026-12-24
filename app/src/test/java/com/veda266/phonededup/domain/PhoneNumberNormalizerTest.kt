package com.veda266.phonededup.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumberNormalizerTest {
    @Test
    fun `normalizes punctuation and spaces`() {
        assertEquals("+15551234567", normalizePhoneNumber("(555) 123-4567"))
    }

    @Test
    fun `rejects empty input`() {
        assertEquals("", normalizePhoneNumber("not a number"))
    }

    @Test
    fun `requires three reports`() {
        assertFalse(isLikelySpam(2))
        assertTrue(isLikelySpam(3))
    }
}
