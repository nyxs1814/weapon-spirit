package com.mcstudio.weaponspirit.util;

/**
 * 武器成长阶段：用杀敌数对应的成长档位，2 级附魔额外 +1 阶。
 * 阶梯：0 / 100 / 1k / 1w / 2w / 3w / 4w / 5w（用户定稿，见 docs/STAGE_NAMES.txt）。
 */
public final class LifeStage {

    private static final int[] DEFAULT_ANCHORS = {0, 100, 1_000, 10_000, 20_000, 30_000, 40_000, 50_000};

    /** 每个性格的 0..8 阶段名（索引 1 = 百杀、2 = 千杀、3 = 万杀）。 */
    private static final String[] SUNNY = {"初遇", "初识", "熟悉", "恋慕", "依赖", "眷恋", "痴迷", "依存", "永恒"};
    private static final String[] TAUNT = {"初遇", "眼熟", "还凑合", "有点在意", "嘴硬", "舍不得", "口是心非",
            "勉强承认你！", "姑且算是唯一吧！"};
    private static final String[] COLD = {"陌生", "观察", "合格", "可用", "信任", "托付", "羁绊", "真爱", "唯一"};
    private static final String[] YANDERE = {"注视", "喜爱", "爱不释手", "至死不渝", "不容拒绝", "只看我就好了",
            "我爱你我爱你我爱你...", "（翻找数据栈中）这种东西也配定义我的爱？！", "已超出int类型上限？？"};
    private static final String[] NEUTRAL = {"初醒", "见血", "成势", "锋利", "凶名", "传说", "神话", "不灭", "永恒"};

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
        return NEUTRAL[Math.min(NEUTRAL.length - 1, Math.max(0, stage))];
    }

    public static String label(LifePersona persona, int stage) {
        String[] names = switch (persona) {
            case SUNNY -> SUNNY;
            case TAUNT -> TAUNT;
            case COLD -> COLD;
            case YANDERE -> YANDERE;
        };
        return names[Math.min(names.length - 1, Math.max(0, stage))];
    }

    public static int defaultCount() {
        return DEFAULT_ANCHORS.length;
    }
}
