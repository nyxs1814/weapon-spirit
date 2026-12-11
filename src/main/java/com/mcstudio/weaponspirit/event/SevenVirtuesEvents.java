package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.evolution.Perk;
import com.mcstudio.weaponspirit.evolution.SevenVirtues;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SevenVirtuesEvents {
    private SevenVirtuesEvents() { }

    @SubscribeEvent
    public static void onItemJoin(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity item
                && SevenVirtues.active(item.getItem(), Perk.VIRTUE_DILIGENCE)) protectDrop(item);
    }

    public static void protectDrop(net.minecraft.world.entity.item.ItemEntity item) {
        if (!SevenVirtues.active(item.getItem(), Perk.VIRTUE_DILIGENCE)) return;
        if (!item.getPersistentData().contains("ws_diligence_original_invulnerable")) {
            item.getPersistentData().putBoolean("ws_diligence_original_invulnerable", item.isInvulnerable());
        }
        item.setInvulnerable(true);
        item.clearFire();
        if (item.getY() < item.level().getMinBuildHeight()) {
            item.teleportTo(item.getX(), item.level().getMinBuildHeight() + 2.0D, item.getZ());
            item.setDeltaMovement(0.0D, 0.0D, 0.0D);
        }
    }

    @SubscribeEvent
    public static void onItemExpire(net.minecraftforge.event.entity.item.ItemExpireEvent event) {
        if (SevenVirtues.active(event.getEntity().getItem(), Perk.VIRTUE_DILIGENCE)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLevelTick(net.minecraftforge.event.TickEvent.LevelTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END
                || !(event.level instanceof net.minecraft.server.level.ServerLevel level)) return;
        for (var entity : level.getAllEntities()) {
            if (!(entity instanceof net.minecraft.world.entity.item.ItemEntity item)) continue;
            if (SevenVirtues.active(item.getItem(), Perk.VIRTUE_DILIGENCE)) protectDrop(item);
            else if (item.getPersistentData().contains("ws_diligence_original_invulnerable")) {
                item.setInvulnerable(item.getPersistentData().getBoolean("ws_diligence_original_invulnerable"));
                item.getPersistentData().remove("ws_diligence_original_invulnerable");
            }
        }
    }

    /** Duration-based items refund only after Finish, never after a cancelled use. */
    @SubscribeEvent
    public static void onConsume(net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || player.getUsedItemHand() != net.minecraft.world.InteractionHand.OFF_HAND
                || !isConsumable(event.getItem())) return;
        var state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        if (player.isCreative() || !state.temperanceRestore.isEmpty() || now < state.virtueNextUse
                || !SevenVirtues.active(player.getMainHandItem(), Perk.VIRTUE_TEMPERANCE)
                || player.getRandom().nextFloat() >= 0.67F) return;
        state.temperanceRestore = event.getItem().copyWithCount(1);
        state.temperanceHand = net.minecraft.world.InteractionHand.OFF_HAND;
        state.temperanceConfirmed = true;
        state.temperanceRestoreAt = now + 1L;
    }

    @SubscribeEvent
    public static void onInstantUse(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != net.minecraft.world.InteractionHand.OFF_HAND
                || !(event.getEntity() instanceof ServerPlayer player)
                || player.isCreative() || !isConsumable(event.getItemStack())
                || event.getItemStack().getUseDuration() > 0) return;
        var state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        if (!state.temperanceRestore.isEmpty() || now < state.virtueNextUse
                || !SevenVirtues.active(player.getMainHandItem(), Perk.VIRTUE_TEMPERANCE)) return;
        state.temperanceRestore = event.getItemStack().copyWithCount(1);
        state.temperanceCountBefore = countMatching(player, state.temperanceRestore);
        state.temperanceConfirmed = false;
        state.temperanceHand = net.minecraft.world.InteractionHand.OFF_HAND;
        state.temperanceRestoreAt = now + 1L;
    }

    public static int countMatching(ServerPlayer player, ItemStack original) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (ItemStack.isSameItemSameTags(stack, original)) count += stack.getCount();
        }
        return count;
    }

    /** Totem save: schedule a refund after vanilla has run its death callback. */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onTotem(net.minecraftforge.event.entity.living.LivingUseTotemEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !SevenVirtues.active(player.getMainHandItem(), Perk.VIRTUE_TEMPERANCE)) return;
        var state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        if (!state.temperanceRestore.isEmpty() || now < state.virtueNextUse
                || player.getRandom().nextFloat() >= 0.67F) return;
        ItemStack refund = event.getTotem().copyWithCount(1);
        state.temperanceRestore = refund;
        state.temperanceConfirmed = true;
        state.temperanceHand = event.getHandHolding();
        state.temperanceRestoreAt = now + 1L;
        state.virtueNextUse = now + 140L;
    }

    private static boolean isConsumable(ItemStack stack) {
        if (stack.isEmpty()) return false;
        net.minecraft.world.item.Item item = stack.getItem();
        return stack.isEdible() || item instanceof net.minecraft.world.item.PotionItem
                || item instanceof net.minecraft.world.item.EnderpearlItem
                || item instanceof net.minecraft.world.item.SnowballItem
                || item instanceof net.minecraft.world.item.EggItem
                || item instanceof net.minecraft.world.item.FireworkRocketItem
                || item instanceof net.minecraft.world.item.MilkBucketItem
                || item instanceof net.minecraft.world.item.BucketItem
                || item instanceof net.minecraft.world.item.ExperienceBottleItem;
    }

    /** Chastity weapon cannot be moved to another player's inventory through the container swap event. */
    @SubscribeEvent
    public static void onStackedOnOther(ItemStackedOnOtherEvent event) {
        ItemStack weapon = event.getStackedOnItem();
        if (!SevenVirtues.active(weapon, Perk.VIRTUE_CHASTITY)
                || !(event.getPlayer() instanceof ServerPlayer player)) return;
        java.util.UUID owner = LifeHelper.owner(weapon);
        if (owner == null) {
            LifeHelper.setOwner(weapon, player.getUUID(), player.getName().getString());
            return;
        }
        if (player.getUUID().equals(owner)) return;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPickup(net.minecraftforge.event.entity.player.PlayerEvent.ItemPickupEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getOriginalEntity().getItem();
        if (!SevenVirtues.active(stack, Perk.VIRTUE_CHASTITY)) return;
        java.util.UUID owner = LifeHelper.owner(stack);
        if (owner == null) {
            LifeHelper.setOwner(stack, player.getUUID(), player.getName().getString());
            return;
        }
        if (!player.getUUID().equals(owner)) event.setCanceled(true);
    }
}
