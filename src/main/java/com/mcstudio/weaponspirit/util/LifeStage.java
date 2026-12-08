package com.mcstudio.weaponspirit.util;

/**
 * 武器成长阶段：用杀敌数对应的成长档位，2 级附魔额外 +1 阶。
 * 阶梯：0 / 100 / 1k / 1w / 2w / 3w / 4w / 5w（用户定稿，见 docs/STAGE_NAMES.txt）。
 */
public final class LifeStage {

    private static final int[] DEFAULT_ANCHORS = {0, 100, 1_000, 10_000, 20_000, 30_000, 40_000, 50_000};

    /** 每个性格的 0..8 阶段名（索引 1 = 百杀、2 = 千杀、3 = 万杀）。 */
    // 存 id 而不是文本：这些数组是静态初始化，写死文本会把语言冻结
    // （文本由 label(...) 按当前语言解析）
    private static final String[] SUNNY = {"ui.LifeStage.12.0", "ui.LifeStage.12.1", "ui.LifeStage.12.2", "ui.LifeStage.12.3", "ui.LifeStage.12.4", "ui.LifeStage.12.5", "ui.LifeStage.12.6", "ui.LifeStage.12.7", "ui.LifeStage.12.8"};
    private static final String[] TAUNT = {"ui.LifeStage.12.0", "ui.LifeStage.13.1", "ui.LifeStage.13.2", "ui.LifeStage.13.3", "ui.LifeStage.13.4", "ui.LifeStage.13.5", "ui.LifeStage.13.6", "ui.LifeStage.14.0", "ui.LifeStage.14.1"};
    private static final String[] COLD = {"ui.LifeStage.15.0", "ui.LifeStage.15.1", "ui.LifeStage.15.2", "ui.LifeStage.15.3", "ui.LifeStage.15.4", "ui.LifeStage.15.5", "ui.LifeStage.15.6", "ui.LifeStage.15.7", "ui.LifeStage.15.8"};
    private static final String[] YANDERE = {"ui.LifeStage.16.0", "ui.LifeStage.16.1", "ui.LifeStage.16.2", "ui.LifeStage.16.3", "ui.LifeStage.16.4", "ui.LifeStage.16.5", "ui.LifeStage.17.0", "ui.LifeStage.17.1", "ui.LifeStage.17.2"};
    private static final String[] NEUTRAL = {"ui.LifeStage.18.0", "ui.LifeStage.18.1", "ui.LifeStage.18.2", "ui.LifeStage.18.3", "ui.LifeStage.18.4", "ui.LifeStage.18.5", "ui.LifeStage.18.6", "ui.LifeStage.18.7", "ui.LifeStage.12.8"};
    private LifeStage() {
    }

    /** 默认门槛（配置没加载时的兜底，也是 config 里的默认值来源）。 */
    public static int[] defaultAnchors() {
        return DEFAULT_ANCHORS.clone();
    }

    public static int[] anchors() {
        return com.mcstudio.weaponspirit.config.LifeConfig.stageAnchors();
    }

    /** 0（未满 100 杀）～7（5 万杀），2 级再 +1，上限 = 档位数。 */
    public static int of(int kills, int level) {
        int[] anchors = anchors();
        int stage = 0;
        for (int i = anchors.length - 1; i >= 0; i--) {
            if (kills >= anchors[i]) {
                stage = i;
                break;
            }
        }
        return Math.min(anchors.length, stage + (level >= 2 ? 1 : 0));
    }

    public static int defaultAnchor(int index) {
        if (index < 0 || index >= DEFAULT_ANCHORS.length) {
            return DEFAULT_ANCHORS[DEFAULT_ANCHORS.length - 1];
        }
        return DEFAULT_ANCHORS[index];
    }

    /** 下一个阶段需要的杀敌数；已经到顶返回 -1。 */
    public static int nextAnchor(int kills, int level) {
        int[] anchors = anchors();
        int stage = of(kills, level);
        int baseStage = Math.min(anchors.length - 1, stage);
        for (int i = 0; i < anchors.length; i++) {
            if (kills < anchors[i]) {
                return anchors[i];
            }
        }
        // 已到最高档：再往上是 2 级额外那一阶，不再有门槛
        if (baseStage >= anchors.length - 1) {
            return -1;
        }
        return anchors[Math.min(anchors.length - 1, baseStage + 1)];
    }

    /** 阶段名（用于 tooltip 文案），按性格取不同的说法。 */
    public static String label(int stage) {
        return WsText.get(NEUTRAL[Math.min(NEUTRAL.length - 1, Math.max(0, stage))]);
    }

    public static String label(LifePersona persona, int stage) {
        String[] ids = switch (persona) {
            case SUNNY -> SUNNY;
            case TAUNT -> TAUNT;
            case COLD -> COLD;
            case YANDERE -> YANDERE;
        };
        return WsText.get(ids[Math.min(ids.length - 1, Math.max(0, stage))]);
    }

    public static int defaultCount() {
        return DEFAULT_ANCHORS.length;
    }
}
