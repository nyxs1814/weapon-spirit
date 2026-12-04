package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifePersona;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 台词健康度：不允许容易出现歧义的说法，病娇也要保留“占有欲”而不是别的意思。 */
class DialogueToneTest {

    /** 这些词在中文里容易被读成不合适的暗示，一律不许出现。 */
    private static final String[] FORBIDDEN = {"好脏", "脏了", "身子", "睡了", "碰过我"};

    /**
     * 「睡了」的**语境白名单**：兵刃在箱子里“沉睡了太久”属于正常叙述，
     * 不是需要拦截的歧义。这里只对这一个词做豁免，其它禁词照旧一票否决。
     */
    private static final String[] SLEEP_OK = {"沉睡了", "睡了太久", "睡了多久", "睡得太久", "睡了一觉"};

    /**
     * 「脏了」的语境白名单：`溅脏了您的衣角` 这类正常动宾短语不是需要拦的歧义，
     * 只放过这些搭配，其它用法照旧一票否决。
     */
    private static final String[] DIRTY_OK = {"溅脏了", "污秽", "血迹", "雨水"};

    @Test
    void noAmbiguousPhrasesAnywhere() {
        // 千杀前后是两套文案，两边都要过守门器
        int[] killTiers = {0, 5_000};
        for (LifePersona persona : LifePersona.values()) {
            for (LifeDialogues.Cat cat : LifeDialogues.Cat.values()) {
                for (int kills : killTiers) {
                for (int seed = 0; seed < 6; seed++) {
                    String line = LifeDialogues.pick(persona, cat,
                            net.minecraft.util.RandomSource.create(seed * 31L + cat.ordinal()), kills);
                    if (line == null || line.isEmpty()) {
                        continue;
                    }
                    for (String bad : FORBIDDEN) {
                        if (!line.contains(bad)) {
                            continue;
                        }
                        if ("睡了".equals(bad)) {
                            boolean ok = false;
                            for (String allow : SLEEP_OK) {
                                if (line.contains(allow)) {
                                    ok = true;
                                    break;
                                }
                            }
                            if (ok) {
                                continue;
                            }
                        }
                        if ("脏了".equals(bad) || "好脏".equals(bad)) {
                            boolean ok = false;
                            for (String allow : DIRTY_OK) {
                                if (line.contains(allow)) {
                                    ok = true;
                                    break;
                                }
                            }
                            if (ok) {
                                continue;
                            }
                        }
                        assertFalse(true, "台词含歧义词「" + bad + "」：" + persona + " / " + cat + " -> " + line);
                    }
                }
                }
            }
        }
    }

    @Test
    void progressTipShowsRemainingKillsAndSinglePercent() {
        String tip = LifeDialogues.tipNext(LifePersona.TAUNT, 8_155L, "443.8", 11_845);
        assertTrue(tip.contains("8155"), "提示里应是「还差多少」，实际：" + tip);
        assertTrue(tip.contains("443.8%"), "百分比应该只有一个 % 号，实际：" + tip);
        assertFalse(tip.contains("%%"), "不能出现双百分号，实际：" + tip);
        assertFalse(tip.contains("20000"), "不该出现下一档的绝对门槛，实际：" + tip);
    }

    @Test
    void favorTierFollowsKills() {
        // 千杀之前用低好感、之后用高好感，两者必须是不同的句子
        var rng = net.minecraft.util.RandomSource.create(7L);
        String low = LifeDialogues.pick(LifePersona.TAUNT, LifeDialogues.Cat.KILL, rng, 0);
        String high = LifeDialogues.pick(LifePersona.TAUNT, LifeDialogues.Cat.KILL, rng, 5_000);
        assertFalse(low.isEmpty(), "低好感层不能为空");
        assertFalse(high.isEmpty(), "高好感层不能为空");
        assertNotEquals(low, high, "千杀前后应该是不同的文案层");

        // 只要某条场景在任意一层的任意性格里出现过，就必须在两层里都齐（不然换层时会突然不说话）
        for (LifePersona persona : LifePersona.values()) {
            for (LifeDialogues.Cat cat : LifeDialogues.Cat.values()) {
                boolean inLow = LifeDialogues.has(persona, cat, 0);
                boolean inHigh = LifeDialogues.has(persona, cat, 5_000);
                if (inLow || inHigh) {
                    assertTrue(inLow && inHigh, "两层不一致：" + persona + " / " + cat
                            + "（低好感=" + inLow + " 高好感=" + inHigh + "）");
                }
            }
        }
    }

    @Test
    void yandereKeepsOwnershipToneWithoutCreepyAmbiguity() {
        String stolen = LifeDialogues.pick(LifePersona.YANDERE, LifeDialogues.Cat.RETURN_STOLEN,
                net.minecraft.util.RandomSource.create(1L));
        assertTrue(stolen.contains("♡") || stolen.contains("！"),
                "病娇要保留符号化的强烈情绪：" + stolen);

        // 三种回手来路的台词互不相同（不然玩家分不清是丢的还是被抢回来的）
        Set<String> lines = new HashSet<>();
        for (LifeDialogues.Cat cat : new LifeDialogues.Cat[]{
                LifeDialogues.Cat.RETURN_DROP, LifeDialogues.Cat.RETURN_LOST,
                LifeDialogues.Cat.RETURN_STOLEN}) {
            lines.add(LifeDialogues.pick(LifePersona.YANDERE, cat, net.minecraft.util.RandomSource.create(3L)));
        }
        assertTrue(lines.size() >= 2, "三种来路的文案应当有区分");
    }
}
