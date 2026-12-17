package com.likhon.nokshikeyboard.core

import com.likhon.nokshikeyboard.core.field.FieldInfo
import com.likhon.nokshikeyboard.core.layout.LayoutFactory
import com.likhon.nokshikeyboard.core.model.KeyAction
import com.likhon.nokshikeyboard.core.model.KeyboardPage
import com.likhon.nokshikeyboard.core.model.LayoutId
import org.junit.Assert.assertTrue
import org.junit.Test

class PackLayoutsTest {
    @Test fun packLayoutsHaveKeysAndSpace() {
        val factory = LayoutFactory()
        listOf(LayoutId.NEPALI, LayoutId.CHAKMA, LayoutId.SYLHETI, LayoutId.GERMAN, LayoutId.SPANISH, LayoutId.PORTUGUESE, LayoutId.CHINESE, LayoutId.JAPANESE).forEach { id ->
            val layout = factory.build(id, KeyboardPage.LETTERS, false, FieldInfo())
            assertTrue(id.name, layout.rows.size >= 4)
            assertTrue(id.name, layout.rows.flatMap { it.keys }.any { it.action is KeyAction.Space })
            assertTrue(id.name, layout.rows.flatMap { it.keys }.any { it.action is KeyAction.Text })
        }
    }
}
