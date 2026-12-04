package com.mcstudio.weaponspirit.util;

import net.minecraft.ChatFormatting;
import net.minecraft.util.RandomSource;

/**
 * 武器性格。病娇 = 数值 +20%、成长更快、并会排斥其它器灵武器。
 * 权重：傲娇 30 / 阳光 30 / 高冷 25 / 病娇 15。
 */
public enum LifePersona {
    TAUNT("taunt", "傲娇", ChatFormatting.LIGHT_PURPLE),
    SUNNY("sunny", "阳光", ChatFormatting.YELLOW),
    COLD("cold", "高冷", ChatFormatting.AQUA),
    YANDERE("yandere", "病娇", ChatFormatting.RED);

    private final String key;
    private final String zhName;
    private final ChatFormatting color;

    LifePersona(String key, String zhName, ChatFormatting color) {
        this.key = key;
        this.zhName = zhName;
        this.color = color;
    }

    public String key() {
        return key;
    }

    public String zhName() {
        return zhName;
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
            if (p.key.equalsIgnoreCase(key) || p.name().equalsIgnoreCase(key) || p.zhName.equals(key)) {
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
