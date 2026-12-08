package com.mcstudio.weaponspirit.util;

import java.util.Locale;

/**
 * 指令回显文本（纯字符串拼装，不碰任何 Minecraft 类型，方便单元测试）。
 *
 * <p>存在的理由：{@code /spirit info} 这行格式串曾经**多传了一个参数**，
 * 整张参数表错位一格，把 int 的 {@code getMaxDamage()} 喂给了 {@code %.1f}，
 * 执行指令时直接抛 {@code IllegalFormatConversionException}。</p>
 *
 * <p>约定：{@link #info} 的形参顺序**必须**和格式串里的说明符一一对应，
 * 改动任何一个都要同步改另一处，并跑 {@code CommandTextTest}。</p>
 */
public final class LifeInfoText {

    private LifeInfoText() {
    }

    /**
     * /spirit info 的一行。
     *
     * @param level          附魔等级
     * @param awakened       是否已觉醒
     * @param persona        性格名（未觉醒传“未觉醒”）
     * @param kills          杀敌数
     * @param awakenKills    觉醒所需杀敌数
     * @param durability     当前耐久（最大耐久 - 已损耗）
     * @param maxDurability  最大耐久
     * @param points         有效成长进度
     * @param percent        当前攻击力加成百分比（已是百分数，如 125.0 表示 +125%）
     * @param owner          主人名（无主传“无”）
     * @param forceKills     强行使用次数
     * @param guardCount     挡刀次数
     * @param frenzy         狂热状态（“中” / “无”）
     * @param overflowPending 待结算的溢出伤害
     */
    public static String info(int level, boolean awakened, String persona, int kills, int awakenKills,
                              int durability, int maxDurability, double points, double percent,
                              String owner, int forceKills, int guardCount, String frenzy,
                              double overflowPending) {
        return String.format(Locale.ROOT,
                com.mcstudio.weaponspirit.util.WsText.get("ui.LifeInfoText.43.0")
                        + com.mcstudio.weaponspirit.util.WsText.get("ui.LifeInfoText.44.0"),
                level,
                awakened ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifeInfoText.46.0") : com.mcstudio.weaponspirit.util.WsText.get("ui.LifeInfoText.46.1"),
                persona,
                kills,
                awakenKills,
                durability,
                maxDurability,
                points,
                percent,
                owner,
                forceKills,
                guardCount,
                frenzy,
                overflowPending);
    }
}
