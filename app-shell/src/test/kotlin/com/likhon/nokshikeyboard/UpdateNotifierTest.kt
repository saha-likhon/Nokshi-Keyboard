package com.likhon.nokshikeyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateNotifierTest {
    @Test fun `notification strings follow the app language`() {
        // Unit tests run with the app's default language (English): the English strings.
        // The Bengali twins live in the same tr() calls in UpdateNotifier.
        assertEquals("Nokshi Keyboard update available", UpdateNotifier.title())
        assertEquals("Version 1.0.4 is available. Tap to update.", UpdateNotifier.body("1.0.4"))
        assertEquals("Update now", UpdateNotifier.action())
    }
}
