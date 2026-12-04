package com.mcstudio.weaponspirit.item;

import com.mcstudio.weaponspirit.util.LifeEmpower;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 灵魂精粹：既是食物，也能**右键任意生物**把它喂成一头巨兽。
 *
 * 对生物使用：生命上限 +1000、攻击 +100、护甲 +100（基础值的 10 倍），
 * 目的就是让玩家**不作弊**也能凑出「最大生命 ≥ 666」的目标去完成「大卫与歌利亚」。
 * 对玩家无效（会给一句提示）。
 */
public class SoulEssenceItem extends Item {

    public SoulEssenceItem(Properties properties) {
        super(properties);
    }

    public static FoodProperties food() {
        return new FoodProperties.Builder()
                .nutrition(20)
                .saturationMod(20.0F)
                .alwaysEat()
                .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                        com.mcstudio.weaponspirit.registry.ModEffects.SOUL_FULL.get(), 6_000, 0), 1.0F)
                .build();
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                  InteractionHand hand) {
        if (target instanceof Player) {
            if (!player.level().isClientSide) {
                LifeEmpower.refusePlayer(player, stack.getHoverName().getString());
            }
            return InteractionResult.FAIL;
        }
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS; // 客户端只负责播手部动作
        }
        if (!LifeEmpower.empower(target, 1.0D)) {
            return InteractionResult.FAIL;
        }
        LifeEmpower.feedback(player, target, 1.0D, stack.getHoverName().getString());
        // 精粹是可再生资源：喂生物要消耗一个（「人性」才是无限次的）
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        // 吃：沿用原版食物逻辑（会消耗一个），与“喂生物”是两条独立路径
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<net.minecraft.network.chat.Component> tooltip,
                                net.minecraft.world.item.TooltipFlag flag) {
        // 风味文案 + 指向图鉴（功能细节放教程书里）
        tooltip.add(net.minecraft.network.chat.Component.translatable("tooltip.weapon_spirit.essence")
                .withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
        tooltip.add(net.minecraft.network.chat.Component.translatable("tooltip.weapon_spirit.see_book")
                .withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }
}
