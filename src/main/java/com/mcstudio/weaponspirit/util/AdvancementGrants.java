package com.mcstudio.weaponspirit.util;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 成就发放。
 *
 * 全部成就的判定标准都是 {@code minecraft:impossible}，由代码在对应时机用
 * {@link net.minecraft.server.PlayerAdvancements#award} 手动授予；
 * 这样不依赖原版触发器能否表达我们的事件（例如「武器自己飞回来」）。
 */
public final class AdvancementGrants {

    /** 成就 id（不含命名空间路径前缀）。 */
    public static final String ROOT = "root";
    public static final String LOYALTY = "loyalty";
    public static final String KILLS_100 = "kills_100";
    public static final String KILLS_1000 = "kills_1000";
    public static final String KILLS_10000 = "kills_10000";
    public static final String YANDERE_BREAK = "yandere_break";
    public static final String YANDERE_OUTRANKED = "yandere_outranked";
    public static final String RESTORED = "restored";
    public static final String GUARD_SAVE = "guard_save";
    public static final String PIERCE = "pierce";
    /** 隐藏线：击杀最大生命 ≥ 666 的生物。 */
    public static final String DAVID_AND_GOLIATH = "david_and_goliath";
    /** 隐藏线：染血之枪击杀过凋零 + 神名人类。 */
    public static final String JESUS_AND_JUDAS = "jesus_and_judas";
    /** 隐藏线终局：灵魂充盈下用染血之枪击杀末影龙。 */
    public static final String ZARATHUSTRA = "zarathustra";
    /** 灵体转移台：第一次把器灵搬进新武器。 */
    public static final String SHIP_OF_THESEUS = "ship_of_theseus";
    /** 隐藏：用弓近战击杀末影人，第一次获得「末影猎杀者」。 */
    public static final String END_HUNTER = "end_hunter";
    public static final String LUCIFER = "lucifer";
    public static final String CRUCIFIED = "crucified";

    /**
     * 本次服务端进程里“判定要发”的成就（按玩家分）。
     *
     * <p>存在的理由：GameTest 用的 FakePlayer 没有真实连接，`PlayerAdvancements.award`
     * 对它恒返回 false（实测 direct-award=false），所以自动化测试没法从成就存档里读结果。
     * 这里记录的是**我们的判定**，供测试断言；真正入库仍由原版 PlayerAdvancements 负责。</p>
     */
    private static final java.util.Map<java.util.UUID, java.util.Set<String>> GRANTED =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** 该玩家在本进程内被判定发过的成就 id（测试与排查用）。 */
    public static java.util.Set<String> grantedIds(ServerPlayer player) {
        return GRANTED.getOrDefault(player.getUUID(), java.util.Set.of());
    }

    private AdvancementGrants() {
    }

    /** 授予成就（重复调用无副作用）。返回是否**这次**真的推进了进度（便于测试与排查）。 */
    public static boolean grant(ServerPlayer player, String id, String criterion) {
        if (player == null) {
            return false;
        }
        // FakePlayer / 某些构造路径下 player.server 可能是 null，退回用当前 level 的 server，
        // 否则成就会被静默丢弃（第 6 期新增成就的自动化测试就是被这个坑掉的）。
        var server = player.server != null ? player.server : player.level().getServer();
        if (server == null) {
            return false;
        }
        ResourceLocation key = new ResourceLocation(LifeEnchant.MOD_ID, id);
        Advancement holder = server.getAdvancements().getAdvancement(key);
        if (holder == null) {
            return false;
        }
        GRANTED.computeIfAbsent(player.getUUID(), k -> java.util.concurrent.ConcurrentHashMap.newKeySet()).add(id);
        boolean awarded = player.getAdvancements().award(holder, criterion);
        if (!awarded) {
            LifeEnchant.LOGGER.debug("[weapon_spirit] 成就未推进：{}（可能已完成，或是没有存档的假玩家）", id);
        }
        return awarded;
    }

    /**
     * 只有「已经觉醒的器灵 II」才允许发这条成就。
     *
     * <p>规则（用户要求）：**1 级器灵不触发任何器灵成就**。觉醒本身要求器灵 II + 100 杀，
     * 所以这里把两个条件都显式判一遍，任何走这条入口的成就都不会被 1 级武器拿到。</p>
     */
    public static boolean grantForSpirit(ServerPlayer player, ItemStack weapon, String id) {
        if (player == null || weapon == null || weapon.isEmpty()) {
            return false;
        }
        if (!LifeHelper.isLifeWeapon(weapon)) {
            return false;
        }
        if (LifeHelper.level(weapon) < 2) {
            return false;
        }
        if (!LifeHelper.isAwakened(weapon)) {
            return false;
        }
        return grant(player, id);
    }

    public static boolean grant(ServerPlayer player, String id) {
        return grant(player, id, "unlock");
    }
}
