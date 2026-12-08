package com.mcstudio.weaponspirit.item;

import com.mcstudio.weaponspirit.registry.ModEffects;
import com.mcstudio.weaponspirit.util.LifeEmpower;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 「人性」——查拉图斯特拉成就的奖励，隐藏物品（不发进创造物品栏，只能 `/give` 或隐藏线获得）。
 *
 * 三种用法：
 * 1. **吃**：回满饱食度与饱和度 + 300 秒「灵魂饱满」，不消耗；
 * 2. **铁砧**：与残片合成直接修满耐久，不消耗；
 * 3. **对着生物右键**：第一次只问一句「你确定要将这份决心与意志赋予眼前的存在吗？」（不消耗、不生效），
 *    在 5 秒内对**同一个生物**再右键一次才真正赋予强化并消耗 1 个。
 *    这样做是为了防止手滑把珍贵的唯一道具送给一只路过的鸡。
 */
public class HumanityItem extends Item {

    /** 强化数值：人性比灵魂精粹更慷慨（10 倍）。 */
    public static final double EMPOWER_STRENGTH = 10.0D;
    /** 二次确认的有效窗口（tick）。 */
    private static final long CONFIRM_TICKS = 100L;

    /** 玩家 → 待确认的目标（弱引用，防止把实体对象一直钉在内存里）。 */
    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    private record Pending(WeakReference<LivingEntity> target, long expireAt) {
    }

    public HumanityItem(Properties properties) {
        super(properties);
    }

    /** 与灵魂精粹相同的食物属性；真正生效在 {@link #finishUsingItem}。 */
    public static FoodProperties food() {
        return new FoodProperties.Builder()
                .nutrition(20)
                .saturationMod(20.0F)
                .alwaysEat()
                .build();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return stack;
        }
        FoodProperties food = stack.getFoodProperties(player);
        if (food != null) {
            player.getFoodData().eat(food.getNutrition(), food.getSaturationModifier());
        }
        if (!level.isClientSide) {
            player.addEffect(new MobEffectInstance(ModEffects.SOUL_FULL.get(), 6_000, 0));
            if (player instanceof ServerPlayer serverPlayer) {
                com.mcstudio.weaponspirit.util.AdvancementGrants.grant(serverPlayer, "soul_eaten");
            }
        }
        // 不消耗：返回同数量的副本
        return stack.copy();
    }

    /** 附魔光效：隐藏物品的身份标识。 */
    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.weapon_spirit.humanity");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        // 只留一句风味文案 + 指向图鉴（具体功能不写死在 tooltip 里）
        tooltip.add(Component.translatable("tooltip.weapon_spirit.humanity").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.weapon_spirit.see_book").withStyle(ChatFormatting.DARK_GRAY));
    }

    /**
     * 右键生物：**两次确认**。
     * 第一次只发提示（不消耗、不生效）；5 秒内对同一目标再右键才生效并消耗 1 个。
     */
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
            return InteractionResult.SUCCESS;
        }
        long now = player.level().getGameTime();
        Pending pending = PENDING.get(player.getUUID());
        boolean confirmed = pending != null
                && pending.expireAt() >= now
                && pending.target().get() == target;
        if (!confirmed) {
            PENDING.put(player.getUUID(), new Pending(new WeakReference<>(target), now + CONFIRM_TICKS));
            player.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.HumanityItem.121.0"))
                    .withStyle(ChatFormatting.DARK_PURPLE), true);
            return InteractionResult.CONSUME;
        }
        PENDING.remove(player.getUUID());
        if (!LifeEmpower.empower(target, EMPOWER_STRENGTH)) {
            return InteractionResult.FAIL;
        }
        LifeEmpower.feedback(player, target, EMPOWER_STRENGTH, stack.getHoverName().getString());
        // 确认后才消耗一个「人性」
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
