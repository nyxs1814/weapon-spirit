package com.mcstudio.weaponspirit.util;

import net.minecraft.ChatFormatting;
import net.minecraft.util.RandomSource;

/**
 * 武器性格。病娇 = 数值 +20%、成长更快、并会排斥其它器灵武器。
 * 权重：傲娇 30 / 阳光 30 / 高冷 25 / 病娇 15。
 */
public enum LifePersona {
    // 存的是文本 id，不是文本本身：枚举在类初始化时就构造，写死文本会把语言冻结在第一次加载的那一刻
    TAUNT("taunt", "book.taunt.name", ChatFormatting.LIGHT_PURPLE),
    SUNNY("sunny", "book.sunny.name", ChatFormatting.YELLOW),
    COLD("cold", "book.cold.name", ChatFormatting.AQUA),
    YANDERE("yandere", "book.yandere.name", ChatFormatting.RED);

    private final String key;
    private final String nameId;
    private final ChatFormatting color;

    LifePersona(String key, String nameId, ChatFormatting color) {
        this.key = key;
        this.nameId = nameId;
        this.color = color;
    }

    public String key() {
        return key;
    }

    /** 性格名（按当前语言）。名字是“傲娇/阳光/高冷/病娇”。 */
    public String zhName() {
        return WsText.get(nameId);
    }

    public ChatFormatting color() {
        return color;
    }

    public boolean isYandere() {
        return this == YANDERE;
    }

    public static LifePersona byId(int id) {
        LifePersona[] values = values();
        return values[Math.floorMod(id, values.length)];
    }

    public static LifePersona byKey(String key) {
        for (LifePersona p : values()) {
            if (p.key.equalsIgnoreCase(key) || p.name().equalsIgnoreCase(key)
                    || WsText.get(WsText.Lang.ZH, p.nameId).equals(key)
                    || WsText.get(WsText.Lang.EN, p.nameId).equalsIgnoreCase(key)) {
                return p;
            }
        }
        return null;
    }

    public static LifePersona random(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 30) {
            return TAUNT;
        }
        if (roll < 60) {
            return SUNNY;
        }
        if (roll < 85) {
            return COLD;
        }
        return YANDERE;
    }
}
