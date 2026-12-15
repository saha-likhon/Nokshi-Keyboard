package com.yeamin.jolpai.core.layout

import com.yeamin.jolpai.core.model.EnterAction
import com.yeamin.jolpai.core.model.Key
import com.yeamin.jolpai.core.model.KeyAction
import com.yeamin.jolpai.core.model.KeyStyle
import com.yeamin.jolpai.core.model.KeyboardLayout
import com.yeamin.jolpai.core.model.KeyboardPage
import com.yeamin.jolpai.core.model.LayoutId

/** Layouts for the downloadable language packs (packs-v4). Dictionary words come from the pack. */
object PackLayouts {
    fun build(id: LayoutId, shifted: Boolean, enter: EnterAction): KeyboardLayout {
        val rows = when (id) {
            LayoutId.GERMAN -> listOf("qwertzuiopü", "asdfghjklöä", "yxcvbnmß")
            LayoutId.SPANISH -> listOf("qwertyuiop", "asdfghjklñ", "zxcvbnmáé")
            LayoutId.PORTUGUESE -> listOf("qwertyuiop", "asdfghjklç", "zxcvbnmãõ")
            LayoutId.CHINESE -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
            LayoutId.NEPALI -> listOf("कखगघङचछजझञ", "टठडढणतथदधन", "पफबभमयरलवश", "षसहािीुूेैोौ")
            LayoutId.CHAKMA -> listOf("𑄃𑄄𑄅𑄆𑄇𑄈𑄉𑄊𑄋𑄌", "𑄍𑄎𑄏𑄐𑄑𑄒𑄓𑄔𑄕𑄖", "𑄗𑄘𑄙𑄚𑄛𑄜𑄝𑄞𑄟𑄠", "𑄡𑄢𑄣𑄤𑄥𑄦𑄧𑄨𑄩𑄪")
            LayoutId.SYLHETI -> listOf("ꠀꠁꠂꠃꠄꠅ꠆ꠇꠈꠉ", "ꠊꠋꠌꠍꠎꠏꠐꠑꠒꠓ", "ꠔꠕꠖꠗꠘꠙꠚꠛꠜꠝ", "ꠞꠟꠠꠡꠢꠣꠤꠥꠦꠧ")
            LayoutId.JAPANESE -> if (shifted) listOf("アカサタナハマヤラワ", "イキシチニヒミリ", "ウクスツヌフムユルヲ", "エケセテネヘメレ", "オコソトノホモヨロン") else listOf("あかさたなはまやらわ", "いきしちにひみり", "うくすつぬふむゆるを", "えけせてねへめれ", "おこそとのほもよろん")
            else -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
        }
        fun graphemes(row: String): List<String> { val out = mutableListOf<String>(); var i = 0; while (i < row.length) { val cp = Character.codePointAt(row, i); out.add(String(Character.toChars(cp))); i += Character.charCount(cp) }; return out }
        fun key(s: String): Key { val label = if (shifted) s.uppercase() else s; return Key(label, KeyAction.Text(label)) }
        val out = mutableListOf<List<Key>>()
        rows.forEachIndexed { index, row ->
            val keys = graphemes(row).map { key(it) }.toMutableList()
            if (index == rows.lastIndex) {
                keys.add(0, Key("⇧", KeyAction.Shift, weight = 1.5f, style = if (shifted) KeyStyle.ACTIVE else KeyStyle.FUNCTION))
                keys.add(Key("⌫", KeyAction.Delete, weight = 1.5f, style = KeyStyle.FUNCTION))
            }
            out.add(keys)
        }
        out.add(listOf(
            Key("?123", KeyAction.SwitchPage(KeyboardPage.SYMBOLS), weight = 1.5f, style = KeyStyle.FUNCTION),
            Key(",", KeyAction.Text(",")),
            Key(id.title, KeyAction.Space, weight = 4f),
            Key(".", KeyAction.Text(".")),
            Key(enter.label, KeyAction.Enter, weight = 1.5f, style = KeyStyle.FUNCTION)
        ))
        return KeyboardLayout(out)
    }
}
