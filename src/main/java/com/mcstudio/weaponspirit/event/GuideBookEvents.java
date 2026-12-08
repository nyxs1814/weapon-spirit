package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.compat.PatchouliCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 首次进服送一本帕秋莉手册。
 *
 * 用持久化 NBT（{@code PlayerPersisted}）记标记，每个玩家一辈子只发一次；
 * 帕秋莉没装时直接跳过，不影响任何玩法。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GuideBookEvents {

    private static final String TAG_ROOT = Player.PERSISTED_NBT_TAG;
    private static final String TAG_GIVEN = "weapon_spirit_guide_given";

    private GuideBookEvents() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
                || player.level().isClientSide) {
            return;
        }
        if (!PatchouliCompat.available()) {
            return;
        }
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(TAG_ROOT);
        if (persisted.getBoolean(TAG_GIVEN)) {
            return;
        }
        ItemStack book = PatchouliCompat.createBook();
        if (book.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
        persisted.putBoolean(TAG_GIVEN, true);
        root.put(TAG_ROOT, persisted);
        player.displayClientMessage(net.minecraft.network.chat.Component
                .literal(com.mcstudio.weaponspirit.util.WsText.get("ui.GuideBookEvents.51.0"))
                .withStyle(net.minecraft.ChatFormatting.AQUA), false);
    }
}
