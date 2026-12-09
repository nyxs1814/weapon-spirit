package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.evolution.PerkSet;
import com.mcstudio.weaponspirit.evolution.SevenSins;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.WsText;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 七大罪里需要**监听事件**的那部分：傲慢的 buff 免疫 / 无来源伤害免疫，暴食的右键喂食。
 *
 * <p>伤害结算（嫉妒 / 暴怒 / 傲慢的真伤转换）和每 tick 的维护在各自调用点，
 * 这里只放“必须由事件触发”的规则。</p>
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SevenSinsEvents {

    private SevenSinsEvents() {
    }

    /**
     * 傲慢：持有期间**任何** buff 都上不上（正面负面、原版模组一律拒绝）。
     *
     * <p>用 HIGHEST 优先级，别让别的模组在后面又把结果改回 allow。</p>
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!SevenSins.blocksBuffs(player)) {
            return;
        }
        event.setResult(Event.Result.DENY);
    }

    /**
     * 傲慢：保险丝。
     *
     * <p>有些模组的 buff 不走 {@code Applicable}（自己 mixin 塞、或者同一 tick 反复续期），
     * 光靠"拒绝"拦不住。这里在 effect **已经挂上去之后**再摘一次，
     * 配合每 tick 的清扫，续期也追不上。</p>
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!SevenSins.blocksBuffs(player)) {
            return;
        }
        player.removeEffect(event.getEffectInstance().getEffect());
    }

    /** 傲慢：免疫所有“没有来源”的伤害（环境伤害、指令、自伤型 effect 等）。 */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!PerkSet.hasSin(held, com.mcstudio.weaponspirit.evolution.Perk.SIN_PRIDE)) {
            return;
        }
        if (SevenSins.blocksSourceless(event.getSource())) {
            event.setAmount(0.0F);
            event.setCanceled(true);
        }
    }

    /**
     * 暴食：鼠标拿着食物右键武器即可喂食。
     *
     * <p>容器里“用鼠标拿着 A 右键点 B 槽位”正好对应 {@link ItemStackedOnOtherEvent}：
     * {@code getStackOnCursor()} 是手里的食物，{@code getSlot()} 里是武器。</p>
     */
    @SubscribeEvent
    public static void onStackedOnOther(ItemStackedOnOtherEvent event) {
        ItemStack food = event.getCarriedItem();
        ItemStack weapon = event.getStackedOnItem();
        if (food.isEmpty() || weapon.isEmpty() || !food.isEdible()) {
            return;
        }
        if (!PerkSet.hasSin(weapon, com.mcstudio.weaponspirit.evolution.Perk.SIN_GLUTTONY)) {
            return;
        }
        Player raw = event.getPlayer();
        if (!(raw instanceof ServerPlayer player)) {
            return;
        }
        var properties = food.getItem().getFoodProperties(food, player);
        int gained = SevenSins.feed(player, weapon, properties);
        if (gained <= 0) {
            return;
        }
        // 吃掉一份（光标上的食物减少 1）
        food.shrink(1);
        event.setCanceled(true);
        player.containerMenu.broadcastChanges();
        player.displayClientMessage(net.minecraft.network.chat.Component
                .literal(WsText.get(WsText.of(player), "ui.SevenSins.gluttonyFed",
                        String.valueOf(SevenSins.gluttonyAttackBonus(weapon))))
                .withStyle(net.minecraft.ChatFormatting.GREEN), true);
        LifeEnchant.LOGGER.debug("[weapon_spirit] 暴食吃掉 {}，累计攻击加成 {}",
                food.getItem(), SevenSins.gluttonyAttackBonus(weapon));
    }

    /**
     * 傲慢：受到的伤害视为真实伤害。
     *
     * <p>原版流程里护甲/抗性在 hurt 之后才结算，这里把事件掐掉、用模组的 VOID 伤害类型
     * （带 bypasses_armor）重新打一次，等效于“不受任何减免”。</p>
     */
    @SubscribeEvent
    public static void onIncomingTrueDamage(LivingHurtEvent event) {
        if (SevenSins.inTrueDamage()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!PerkSet.hasSin(held, com.mcstudio.weaponspirit.evolution.Perk.SIN_PRIDE)) {
            return;
        }
        if (LifeHelper.hasConnection(player) == false) {
            return;
        }
        float amount = event.getAmount();
        if (amount <= 0.0F) {
            return;
        }
        event.setCanceled(true);
        SevenSins.trueDamage(player, player, amount);
    }
}
