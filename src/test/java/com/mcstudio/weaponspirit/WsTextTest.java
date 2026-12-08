package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.util.WsText;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 语言层：语言码判定、按语言取文本、占位符套用。
 */
class WsTextTest {

    private static final String ID = "dialogue.low.taunt.awaken.1";

    @Test
    void languageCodeDetection() {
        assertEquals(WsText.Lang.ZH, WsText.ofCode("zh_cn"));
        assertEquals(WsText.Lang.ZH, WsText.ofCode("zh_tw"));
        assertEquals(WsText.Lang.ZH, WsText.ofCode("ZH_CN"));
        assertEquals(WsText.Lang.EN, WsText.ofCode("en_us"));
        assertEquals(WsText.Lang.EN, WsText.ofCode("ja_jp"));
        assertEquals(WsText.Lang.EN, WsText.ofCode(null));
    }

    @Test
    void sameIdResolvesToDifferentLanguages() {
        String zh = WsText.get(WsText.Lang.ZH, ID);
        String en = WsText.get(WsText.Lang.EN, ID);
        assertTrue(zh.contains("杂鱼") || zh.contains("弱鸡"), "中文原文: " + zh);
        assertTrue(en.matches("(?s).*[A-Za-z].*"), "英文译文应含拉丁字母: " + en);
        assertTrue(!zh.equals(en), "中英不应相同");
    }

    @Test
    void placeholdersAreFilled() {
        // 这条模板带 %s
        String id = "dialogue.low.taunt.milestone.1";
        String zh = WsText.get(WsText.Lang.ZH, id, "100");
        String en = WsText.get(WsText.Lang.EN, id, "100");
        assertTrue(zh.contains("100"), "中文应填入 100: " + zh);
        assertTrue(en.contains("100"), "英文应填入 100: " + en);
        assertTrue(!zh.contains("%s") && !en.contains("%s"), "占位符必须被替换掉");
    }

    @Test
    void unknownIdIsVisibleNotSilent() {
        assertEquals("[no.such.id]", WsText.get(WsText.Lang.ZH, "no.such.id"));
    }

    @Test
    void tableCoversEveryLanguage() {
        assertTrue(WsText.size() > 1500, "对照表条目数应 >1500，实际 " + WsText.size());
    }
}
