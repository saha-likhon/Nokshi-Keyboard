package com.yeamin.jolpai.core

import com.yeamin.jolpai.core.field.FieldInfo
import com.yeamin.jolpai.core.layout.LayoutFactory
import com.yeamin.jolpai.core.model.KeyAction
import com.yeamin.jolpai.core.model.KeyboardPage
import com.yeamin.jolpai.core.model.LayoutId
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
