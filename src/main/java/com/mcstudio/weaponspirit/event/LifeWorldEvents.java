package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.command.LifeCommands;
import com.mcstudio.weaponspirit.registry.ModItems;
import com.mcstudio.weaponspirit.enchant.ModEnchantments;
import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeGrowth;
import com.mcstudio.weaponspirit.util.LifeGuard;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

/**
 * 获取途径（M4）与展示层：宝箱、图书管理员、tooltip、指令。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeWorldEvents {

    private static final ResourceLocation END_CITY = new ResourceLocation("minecraft", "chests/end_city_treasure");
    private static final ResourceLocation BASTION_TREASURE = new ResourceLocation("minecraft", "chests/bastion_treasure");
    private static final ResourceLocation BASTION_OTHER = new ResourceLocation("minecraft", "chests/bastion_other");

    private LifeWorldEvents() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        float chance;
        if (END_CITY.equals(event.getName())) {
            chance = 0.35F;
        } else if (BASTION_TREASURE.equals(event.getName())) {
            chance = 0.30F;
        } else if (BASTION_OTHER.equals(event.getName())) {
            chance = 0.20F;
        } else {
            return;
        }
        event.getTable().addPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(LootItem.lootTableItem(Items.BOOK)
                        .apply(new EnchantRandomlyFunction.Builder().withEnchantment(ModEnchantments.LIFE.get())))
                .build());
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN) {
            return;
        }
        var master = event.getTrades().get(5);
        if (master == null) {
            return;
        }
        master.add((trader, random) -> {
            ItemStack book = EnchantedBookItem.createForEnchantment(
                    new EnchantmentInstance(ModEnchantments.LIFE.get(), 1));
            return new MerchantOffer(new ItemStack(Items.EMERALD, 21), new ItemStack(Items.BOOK, 1), book, 2, 15, 0.05F);
        });
    }

    /**
     * 觉醒前只留一句“还没醒”；觉醒后击杀数与晋升条件由武器用第一人称自己说。
     */
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        // 灵魂精粹 / 人性的 tooltip 由它们自己的 Item 类负责（风味文案 + 指向图鉴），这里不再重复
        if (!LifeHelper.isLifeWeapon(stack)) {
            return;
        }
        if (!LifeHelper.isAwakened(stack)) {
            // 百杀 = 鲜血已足；还差的是「魔力」（二级附魔）
            boolean bloodEnough = LifeHelper.kills(stack) >= LifeHelper.AWAKEN_KILLS;
            String key = bloodEnough
                    ? "tooltip.weapon_spirit.dormant_mana"
                    : "tooltip.weapon_spirit.dormant_both";
            event.getToolTip().add(Component.translatable(key)
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
            // 觉醒前只有“不显示的数值提升”：击杀数 / 成长 / 阶段一律不显示
            return;
        }

        LifePersona persona = LifeHelper.personaOrCold(stack);
        int kills = LifeHelper.kills(stack);
        double points = LifeHelper.points(stack);
        boolean yandere = persona.isYandere();
        double percent = LifeGrowth.bonusPercent(points, yandere) * (LifeHelper.level(stack) >= 2 ? 2.0D : 1.0D);
        String percentText = String.format(Locale.ROOT, "%.1f", percent);

        event.getToolTip().add(Component.literal(LifeDialogues.tipKills(persona, kills, kills)).withStyle(persona.color()));
        event.getToolTip().add(Component.translatable("tooltip.weapon_spirit.persona",
                Component.translatable("persona.weapon_spirit." + persona.key())).withStyle(ChatFormatting.DARK_PURPLE));

        // 晋升条件按新的阶段阶梯（0/1k/1w/2w/4w/8w/16w），不再用旧的成长曲线锚点
        int level = LifeHelper.level(stack);
        int stage = com.mcstudio.weaponspirit.util.LifeStage.of(kills, level);
        int nextKills = com.mcstudio.weaponspirit.util.LifeStage.nextAnchor(kills, level);
        event.getToolTip().add(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifeWorldEvents.120.0") + stage + " · "
                        + com.mcstudio.weaponspirit.util.LifeStage.label(persona, stage)
                        + (nextKills > 0 ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifeWorldEvents.122.0") + nextKills + com.mcstudio.weaponspirit.util.WsText.get("ui.LifeWorldEvents.122.1") : com.mcstudio.weaponspirit.util.WsText.get("ui.LifeWorldEvents.122.2")))
                .withStyle(ChatFormatting.DARK_GRAY));

        if (nextKills > 0) {
            // 提示里的数字是「**还差**多少」，不是下一档的绝对门槛（用户报的灰字错误）
            int remaining = Math.max(0, nextKills - kills);
            event.getToolTip().add(Component.literal(
                    LifeDialogues.tipNext(persona, remaining, percentText, kills))
                    .withStyle(ChatFormatting.GRAY));
        } else {
            event.getToolTip().add(Component.literal(
                    LifeDialogues.tipMax(persona, percentText, kills)).withStyle(ChatFormatting.GRAY));
        }

        if (LifeGuard.canGuard(kills, yandere, stack.getDamageValue(), Math.max(1, stack.getMaxDamage()))) {
            event.getToolTip().add(Component.translatable("tooltip.weapon_spirit.guard")
                    .withStyle(ChatFormatting.DARK_AQUA));
        }
        if (com.mcstudio.weaponspirit.evolution.UltimateManager.unlocked(stack)) {
            boolean bow = stack.getItem() instanceof net.minecraft.world.item.BowItem;
            // 按玩家**当前绑定**的大招键显示，不再写死 Shift+右键（用户报的文案不同步）
            String key = net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()
                    ? com.mcstudio.weaponspirit.client.LifeClientKeys.ultimateKeyName() : "R";
            event.getToolTip().add(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifeWorldEvents.145.0")
                            + com.mcstudio.weaponspirit.evolution.UltimateManager.name(persona, bow)
                            + com.mcstudio.weaponspirit.util.WsText.get("ui.LifeWorldEvents.147.0") + key + com.mcstudio.weaponspirit.util.WsText.get("ui.LifeWorldEvents.147.1"))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (LifeHelper.owner(stack) != null) {
            event.getToolTip().add(Component.translatable("tooltip.weapon_spirit.owner", LifeHelper.ownerName(stack))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        LifeCommands.register(event.getDispatcher());
        LifeCommands.registerEvolution(event.getDispatcher());
    }
}
