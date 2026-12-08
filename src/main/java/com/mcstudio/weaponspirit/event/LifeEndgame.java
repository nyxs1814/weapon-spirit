package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.registry.ModEffects;
import com.mcstudio.weaponspirit.registry.ModItems;
import com.mcstudio.weaponspirit.util.AdvancementGrants;
import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.ItemStack;

/**
 * 隐藏线的三个成就（第 6 期）：
 *
 * <ol>
 *   <li><b>大卫与歌莉娅</b>：用**已觉醒**的器灵武器击杀最大生命 ≥ 666 的生物；</li>
 *   <li><b>耶稣与犹大</b>：用**染血的朗基努斯之枪**击杀过凋零，也击杀过带神之名的村民 / 灾厄村民；</li>
 *   <li><b>查拉图斯特拉</b>：前两个都完成后，在**灵魂充盈**buff 下用染血之枪击杀末影龙，
 *       获得物品「人性」。</li>
 * </ol>
 *
 * 为什么把「耶稣与犹大」拆成两个标记：要求是“击杀**过**凋零**和**神名人类”，
 * 顺序不限、也不要求同一局内连续完成，所以用玩家持久化 NBT 记录两个前置标记，
 * 两个都亮起时才发成就。查拉图斯特拉额外要求这两个标记（而不是只看成就面板），
 * 这样即使服主手动清过成就，逻辑也自洽。
 */
public final class LifeEndgame {

    /** 玩家持久化标记：用染血之枪杀过凋零 / 杀过神名人类。 */
    private static final String PD_WITHER = "life_judas_wither";
    private static final String PD_GOD = "life_judas_god";

    /** 「大卫与歌莉娅」的生命值门槛。 */
    public static final float GOLIATH_HEALTH = 666.0F;

    private LifeEndgame() {
    }

    /**
     * 由 {@link LifeEvents} 在击杀结算后调用（weapon 是这把武器记功的那一把）。
     *
     * @return 本次**判定成立**的成就 id 列表（调用方通常忽略；GameTest 用它钉住判定逻辑，
     *         因为 FakePlayer 没有真实成就持久化，直接读成就面板不可靠）
     */
    public static java.util.List<String> onKill(ServerPlayer player, ItemStack weapon, LivingEntity victim) {
        java.util.List<String> awarded = new java.util.ArrayList<>(2);
        if (player == null || victim == null || !LifeHelper.isLifeWeapon(weapon)) {
            return awarded;
        }

        // 1) 大卫与歌莉娅：已觉醒的器灵武器击杀最大生命 ≥ 666 的目标
        if (LifeHelper.isAwakened(weapon) && victim.getMaxHealth() >= GOLIATH_HEALTH) {
            AdvancementGrants.grant(player, AdvancementGrants.DAVID_AND_GOLIATH);
            awarded.add(AdvancementGrants.DAVID_AND_GOLIATH);
        }

        // 下面三段都要求「染血的朗基努斯之枪」
        if (!LifeHelper.hasBloodLonginus(weapon)) {
            return awarded;
        }
        CompoundTag pd = player.getPersistentData();

        if (victim instanceof WitherBoss) {
            pd.putBoolean(PD_WITHER, true);
        }
        if (com.mcstudio.weaponspirit.evolution.PerkEffects.isHumanoidTarget(victim)
                && com.mcstudio.weaponspirit.evolution.PerkEffects.bearsGodName(victim)) {
            pd.putBoolean(PD_GOD, true);
        }

        boolean witherDone = pd.getBoolean(PD_WITHER);
        boolean godDone = pd.getBoolean(PD_GOD);
        if (witherDone && godDone) {
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, com.mcstudio.weaponspirit.util.AdvancementGrants.JESUS_AND_JUDAS);
            awarded.add(AdvancementGrants.JESUS_AND_JUDAS);
        }

        // 2) 查拉图斯特拉：两个前置 + 灵魂充盈 + 末影龙
        if (victim instanceof EnderDragon && witherDone && godDone
                && player.hasEffect(ModEffects.SOUL_FULL.get())) {
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, com.mcstudio.weaponspirit.util.AdvancementGrants.ZARATHUSTRA);
            awarded.add(AdvancementGrants.ZARATHUSTRA);
            boolean first = !player.getPersistentData().getBoolean("life_zarathustra_done");
            if (first) {
                player.getPersistentData().putBoolean("life_zarathustra_done", true);
                ItemStack humanity = new ItemStack(ModItems.HUMANITY.get());
                if (!player.getInventory().add(humanity)) {
                    player.drop(humanity, false);
                }
                player.displayClientMessage(Component.literal(
                                com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEndgame.95.0"))
                        .withStyle(ChatFormatting.DARK_PURPLE), false);
            }
        }
        return awarded;
    }
}
