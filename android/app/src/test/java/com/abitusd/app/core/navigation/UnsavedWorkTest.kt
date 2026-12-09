package com.abitusd.app.core.navigation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnsavedWorkTest {
    @Test
    fun anyIsTrueWhileAnEditorIsDirty() {
        UnsavedWork.set("a", true)
        UnsavedWork.set("b", true)
        UnsavedWork.set("a", false)
        assertTrue(UnsavedWork.any)
        UnsavedWork.set("b", false)
        assertFalse(UnsavedWork.any)
    }
}
