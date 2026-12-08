package com.mcstudio.weaponspirit.item;

import com.mcstudio.weaponspirit.registry.ModItems;
import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 破碎的残片：武器耐久掉光后留下的东西。保留原武器的全部 NBT。
 *
 * 两条还原路径：
 * 1. **铁砧**：残片放左、灵魂精粹（按数量修）或「人性」（修满且不消耗）放右；
 * 2. **不经过铁砧 GUI 的保险路径**：副手拿「人性」、潜行 + 右键**铁砧方块**，
 *    直接把残片还原成满耐久武器，**不消耗人性**。
 *    这条是给“铁砧 GUI 把人性吞了”准备的确定性方案 —— 全程由本模组结算，不依赖原版取物逻辑。
 */
public class LifeFragmentItem extends Item {

    public LifeFragmentItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String origin = LifeHelper.fragmentOriginName(stack);
        tooltip.add(Component.translatable("tooltip.weapon_spirit.fragment_origin", origin).withStyle(ChatFormatting.GRAY));
        int kills = LifeHelper.kills(stack);
        if (kills > 0) {
            tooltip.add(Component.translatable("tooltip.weapon_spirit.fragment_kills", kills).withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.translatable("tooltip.weapon_spirit.fragment_hint").withStyle(ChatFormatting.DARK_PURPLE));
        if (!stack.is(ModItems.LIFE_FRAGMENT.get())) {
            return;
        }
        tooltip.add(Component.translatable("tooltip.weapon_spirit.fragment_recipe").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.weapon_spirit.fragment_humanity").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    /** 潜行 + 右键铁砧，且副手是「人性」→ 直接还原成满耐久武器（人性不消耗）。 */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!context.getPlayer().isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        var state = level.getBlockState(context.getClickedPos());
        if (!state.is(Blocks.ANVIL) && !state.is(Blocks.CHIPPED_ANVIL) && !state.is(Blocks.DAMAGED_ANVIL)) {
            return InteractionResult.PASS;
        }
        ItemStack offhand = context.getPlayer().getOffhandItem();
        if (!offhand.is(ModItems.HUMANITY.get())) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack fragment = context.getItemInHand();
        ItemStack restored = LifeHelper.restoreFromFragment(fragment, 1, true);
        if (restored == null) {
            return InteractionResult.FAIL;
        }
        restored.getOrCreateTag().putBoolean("life_humanity_ack", true);
        fragment.shrink(1);
        if (!context.getPlayer().getInventory().add(restored)) {
            context.getPlayer().drop(restored, false);
        }
        level.playSound(null, context.getClickedPos(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
        if (context.getPlayer() instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifeFragmentItem.83.0"))
                    .withStyle(ChatFormatting.DARK_PURPLE), true);
        }
        context.getPlayer().swing(InteractionHand.MAIN_HAND, true);
        return InteractionResult.CONSUME;
    }
}
