package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.util.LifeInfoText;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 指令回显文本的格式化串测试。
 *
 * <p>存在的理由：{@code /spirit info} 曾经多传了一个参数，整张参数表错位一格，
 * 把 int 的最大耐久喂给了 {@code %.1f}，执行指令直接抛
 * {@code IllegalFormatConversionException}。这里用互不相同的数值盯住每一格。</p>
 */
class CommandTextTest {

    /** 和旧 bug 完全一样的输入组合：耐久是 int，进度/加成/溢出是 double。 */
    @Test
    void infoLineNoLongerThrowsOnIntegerDurability() {
        assertDoesNotThrow(() -> LifeInfoText.info(
                2, true, "傲娇", 1500, 100, 1234, 1561, 987.6D, 250.5D, "Steve", 3, 7, "中", 12.5D));
    }

    /** 每一格都要落在自己的标签后面（错位一格就会被抓出来）。 */
    @Test
    void infoLinePutsEveryValueInItsOwnSlot() {
        String text = LifeInfoText.info(
                2, true, "傲娇", 1500, 100, 1234, 1561, 987.6D, 250.5D, "Steve", 3, 7, "中", 12.5D);

        assertTrue(text.contains("等级=2"), "level: " + text);
        assertTrue(text.contains("觉醒=是"), "awakened: " + text);
        assertTrue(text.contains("性格=傲娇"), "persona: " + text);
        assertTrue(text.contains("杀敌=1500（觉醒需 100）"), "kills/threshold: " + text);
        assertTrue(text.contains("耐久=1234/1561"), "durability/max: " + text);
        assertTrue(text.contains("有效进度=987.6"), "points: " + text);
        assertTrue(text.contains("加成=250.5%"), "percent: " + text);
        assertTrue(text.contains("主人=Steve"), "owner: " + text);
        assertTrue(text.contains("强用=3"), "force kills: " + text);
        assertTrue(text.contains("挡刀=7"), "guard count: " + text);
        assertTrue(text.contains("狂热=中"), "frenzy: " + text);
        assertTrue(text.contains("溢出=12.5"), "overflow: " + text);
    }

    /** 觉醒门槛不能跟着杀敌数走（旧 bug 的第一个症状就是“觉醒需”印成了杀敌数）。 */
    @Test
    void awakenThresholdIsNotTheKillCount() {
        String text = LifeInfoText.info(
                2, false, "未觉醒", 5, 100, 9, 10, 0.0D, 0.0D, "无", 0, 0, "无", 0.0D);

        assertTrue(text.contains("杀敌=5（觉醒需 100）"), "kill count and threshold must differ: " + text);
        assertFalse(text.contains("觉醒需 5"), "threshold must never echo the kill count: " + text);
        assertTrue(text.contains("觉醒=否"), "unawakened flag: " + text);
        assertTrue(text.contains("性格=未觉醒"), "persona fallback: " + text);
    }
}
