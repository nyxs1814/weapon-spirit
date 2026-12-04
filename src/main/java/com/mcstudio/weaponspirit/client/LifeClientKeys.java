package com.mcstudio.weaponspirit.client;

/**
 * 客户端按键文案工具（第 11 期）。
 *
 * 武器的 tooltip 里原来写死了「Shift + 右键」，但真正的大招键是 `LifeKeybinds.ULTIMATE`（默认 R，玩家可以改）。
 * 这里把**玩家当前绑定**的按键名取出来给 tooltip 用，避免文案和实际操作对不上。
 *
 * 只在客户端类里引用 `KeyMapping`，服务端不会加载本类。
 */
public final class LifeClientKeys {

    private LifeClientKeys() {
    }

    /** 玩家当前绑定的大招键（例如 "R"、"鼠标右键"），取不到时退回 "R"。 */
    public static String ultimateKeyName() {
        try {
            return LifeKeybinds.ULTIMATE.getTranslatedKeyMessage().getString();
        } catch (Throwable ignored) {
            return "R";
        }
    }

    /** 面板键（H 默认）。 */
    public static String panelKeyName() {
        try {
            return LifeKeybinds.PANEL.getTranslatedKeyMessage().getString();
        } catch (Throwable ignored) {
            return "H";
        }
    }
}
