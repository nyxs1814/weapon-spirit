package com.mcstudio.weaponspirit.command;

import com.mcstudio.weaponspirit.enchant.ModEnchantments;
import com.mcstudio.weaponspirit.evolution.EvolutionManager;
import com.mcstudio.weaponspirit.event.LifeEvents;
import com.mcstudio.weaponspirit.frenzy.FrenzyManager;
import com.mcstudio.weaponspirit.registry.ModItems;
import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeGrowth;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * /spirit —— 调参、查进度、发测试书，也方便管理员做展示。
 * 需要 2 级权限。
 */
public final class LifeCommands {

    private LifeCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("spirit")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("info").executes(ctx -> info(ctx.getSource())))
                .then(Commands.literal("kills")
                        .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                .executes(ctx -> setKills(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "value")))))
                .then(Commands.literal("points")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.0D))
                                .executes(ctx -> setPoints(ctx.getSource(), DoubleArgumentType.getDouble(ctx, "value")))))
                .then(Commands.literal("persona")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Stream.of("taunt", "sunny", "cold", "yandere"), builder))
                                .executes(ctx -> setPersona(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
                .then(Commands.literal("owner")
                        .then(Commands.literal("clear").executes(ctx -> clearOwner(ctx.getSource()))))
                .then(Commands.literal("book")
                        .executes(ctx -> giveBook(ctx.getSource(), 1))
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, 2))
                                .executes(ctx -> giveBook(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "level")))))
                .then(Commands.literal("loottest").executes(ctx -> lootTest(ctx.getSource())))
                .then(Commands.literal("tabletest").executes(ctx -> tableTest(ctx.getSource())))
                .then(Commands.literal("awaken")
                        .executes(ctx -> awaken(ctx.getSource(), null))
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Stream.of("taunt", "sunny", "cold", "yandere"), builder))
                                .executes(ctx -> awaken(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
                .then(Commands.literal("line")
                        .then(Commands.argument("cat", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Stream.of(LifeDialogues.Cat.values()).map(Enum::name), builder))
                                .executes(ctx -> forceLine(ctx.getSource(), StringArgumentType.getString(ctx, "cat")))))
                .then(Commands.literal("frenzy")
                        .then(Commands.literal("start").executes(ctx -> frenzy(ctx.getSource(), true)))
                        .then(Commands.literal("stop").executes(ctx -> frenzy(ctx.getSource(), false))))
                .then(Commands.literal("repair").executes(ctx -> repair(ctx.getSource())))
                .then(Commands.literal("shatter").executes(ctx -> shatter(ctx.getSource())))
                .then(Commands.literal("essence").executes(ctx -> giveItem(ctx.getSource(), ModItems.SOUL_ESSENCE.get(), "灵魂精粹")))
                .then(Commands.literal("loyalty").executes(ctx -> giveLoyaltyBook(ctx.getSource())))
                .then(Commands.literal("perk")
                        .then(Commands.literal("add")
                                .then(Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                        .then(Commands.argument("perk", StringArgumentType.word())
                                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                                        Stream.of(com.mcstudio.weaponspirit.evolution.Perk.values())
                                                                .map(com.mcstudio.weaponspirit.evolution.Perk::id), builder))
                                                .then(Commands.argument("value", DoubleArgumentType.doubleArg(-100000.0D, 100000.0D))
                                                        .executes(ctx -> perkEdit(ctx.getSource(),
                                                                net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets"),
                                                                StringArgumentType.getString(ctx, "perk"),
                                                                DoubleArgumentType.getDouble(ctx, "value"), "add"))))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                        .then(Commands.argument("perk", StringArgumentType.word())
                                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                                        Stream.of(com.mcstudio.weaponspirit.evolution.Perk.values())
                                                                .map(com.mcstudio.weaponspirit.evolution.Perk::id), builder))
                                                .then(Commands.argument("value", DoubleArgumentType.doubleArg(-100000.0D, 100000.0D))
                                                        .executes(ctx -> perkEdit(ctx.getSource(),
                                                                net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets"),
                                                                StringArgumentType.getString(ctx, "perk"),
                                                                DoubleArgumentType.getDouble(ctx, "value"), "set"))))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                        .then(Commands.argument("perk", StringArgumentType.word())
                                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                                        Stream.of(com.mcstudio.weaponspirit.evolution.Perk.values())
                                                                .map(com.mcstudio.weaponspirit.evolution.Perk::id), builder))
                                                .executes(ctx -> perkEdit(ctx.getSource(),
                                                        net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets"),
                                                        StringArgumentType.getString(ctx, "perk"), 0.0D, "remove")))))
                        .then(Commands.literal("clear")
                                .then(Commands.argument("targets", net.minecraft.commands.arguments.EntityArgument.players())
                                        .executes(ctx -> perkClear(ctx.getSource(),
                                                net.minecraft.commands.arguments.EntityArgument.getPlayers(ctx, "targets")))))));
    }

    /** 进化界面：不要求管理员权限，生存玩家也能点聊天里的按钮。 */
    public static void registerEvolution(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("spiritevo")
                .executes(ctx -> evolutionInfo(ctx.getSource()))
                .then(Commands.literal("pick")
                        .then(Commands.argument("index", IntegerArgumentType.integer(1, 5))
                                .executes(ctx -> evolutionPick(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "index")))))
                .then(Commands.literal("reroll").executes(ctx -> evolutionReroll(ctx.getSource())))
                .then(Commands.literal("reopen").executes(ctx -> evolutionReopen(ctx.getSource())))
                .then(Commands.literal("info").executes(ctx -> evolutionInfo(ctx.getSource()))));
    }

    /** 聊天被刷屏挤掉时，重新把当前选项贴出来（没有待选就按攒着的机会重新开）。 */
    private static int evolutionReopen(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        if (EvolutionManager.hasOffer(player)) {
            EvolutionManager.sendMenu(player, stack);
        } else {
            EvolutionManager.tryOffer(player, stack);
            if (!EvolutionManager.hasOffer(player)) {
                source.sendFailure(Component.literal("现在没有可用的进化机会（每 1000 杀 / 首杀凋零 / 首杀末影龙各给一次）"));
                return 0;
            }
        }
        return 1;
    }

    private static int evolutionPick(CommandSourceStack source, int index) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        EvolutionManager.pick(player, index);
        return 1;
    }

    private static int evolutionReroll(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        EvolutionManager.reroll(player);
        return 1;
    }

    private static int evolutionInfo(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        var perks = com.mcstudio.weaponspirit.evolution.PerkSet.list(stack);
        String summary = perks.isEmpty() ? "还没有词条"
                : perks.stream().map(p -> com.mcstudio.weaponspirit.evolution.EvolutionManager.PerkText.name(p)
                        + "(" + com.mcstudio.weaponspirit.evolution.EvolutionManager.PerkText.rarity(p) + ")")
                .collect(java.util.stream.Collectors.joining("、"));
        String text = String.format(Locale.ROOT, "词条：%s ｜ 待选机会=%d ｜ 重掷=%d",
                summary,
                com.mcstudio.weaponspirit.evolution.PerkSet.getInt(stack, com.mcstudio.weaponspirit.evolution.PerkSet.TAG_TOKENS),
                com.mcstudio.weaponspirit.evolution.PerkSet.getInt(stack, com.mcstudio.weaponspirit.evolution.PerkSet.TAG_REROLLS));
        source.sendSuccess(() -> Component.literal(text), false);
        // 探针：把附魔条目逐条打出来，方便确认“器灵 2 级”到底是 1 条 II 还是两条 I
        StringBuilder ench = new StringBuilder();
        for (var entry : net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(stack).entrySet()) {
            ench.append(net.minecraftforge.registries.ForgeRegistries.ENCHANTMENTS
                    .getKey(entry.getKey())).append('=').append(entry.getValue()).append(' ');
        }
        com.mcstudio.weaponspirit.dev.LifeProbe.log("INFO",
                "info item=%s 杀敌=%d 2级杀=%d 等级=%d 已觉醒=%s 可觉醒=%s 附魔=[%s]",
                stack.getItem(), LifeHelper.kills(stack), LifeHelper.killsLv2(stack),
                LifeHelper.level(stack), LifeHelper.isAwakened(stack),
                LifeHelper.canAwaken(stack), ench.toString().trim());
        return 1;
    }

    private static int frenzy(CommandSourceStack source, boolean start) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        if (start) {
            FrenzyManager.onKill(player, stack, player);
        } else {
            FrenzyManager.forceStop(player);
        }
        source.sendSuccess(() -> Component.literal(start ? "已强制进入狂热" : "已停止狂热"), false);
        return 1;
    }

    private static int repair(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ItemStack stack = held(source);
        if (!LifeHelper.isLifeWeapon(stack) || !stack.isDamageableItem()) {
            source.sendFailure(Component.literal("主手不是可修复的器灵武器"));
            return 0;
        }
        stack.setDamageValue(0);
        source.sendSuccess(() -> Component.literal("耐久已回满"), false);
        return 1;
    }

    private static int shatter(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        ItemStack fragment = LifeHelper.createFragment(stack);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, fragment);
        source.sendSuccess(() -> Component.literal("已变成破碎的残片（标签全部保留）"), false);
        return 1;
    }

    /** /spirit perk add|set|remove <targets> <perk> [value] —— 直接改主手武器的词条。 */
    private static int perkEdit(CommandSourceStack source, java.util.Collection<ServerPlayer> targets,
                                String perkId, double value, String mode)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        com.mcstudio.weaponspirit.evolution.Perk perk = com.mcstudio.weaponspirit.evolution.Perk.byId(perkId);
        if (perk == null) {
            source.sendFailure(Component.literal("没有这个词条：" + perkId));
            return 0;
        }
        int affected = 0;
        for (ServerPlayer target : targets) {
            ItemStack weapon = target.getMainHandItem();
            if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) {
                source.sendFailure(Component.literal(target.getName().getString() + " 主手不是已觉醒的器灵武器"));
                continue;
            }
            switch (mode) {
                case "add" -> com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon, perk, value);
                case "set" -> com.mcstudio.weaponspirit.evolution.PerkSet.set(weapon, perk, value);
                default -> com.mcstudio.weaponspirit.evolution.PerkSet.remove(weapon, perk);
            }
            affected++;
            if (target.level() instanceof net.minecraft.server.level.ServerLevel) {
                com.mcstudio.weaponspirit.event.LifePanel.send(target);
            }
        }
        int finalAffected = affected;
        String label = switch (mode) {
            case "add" -> "增加";
            case "set" -> "设为";
            default -> "删除";
        };
        source.sendSuccess(() -> Component.literal("已对 " + finalAffected + " 把武器" + label
                + "词条 «" + EvolutionManager.PerkText.name(
                new com.mcstudio.weaponspirit.evolution.PerkSet.Instance(perk, value)) + "»"
                + ("remove".equals(mode) ? "" : "，数值 " + value)), true);
        return affected;
    }

    private static int perkClear(CommandSourceStack source, java.util.Collection<ServerPlayer> targets) {
        int affected = 0;
        for (ServerPlayer target : targets) {
            ItemStack weapon = target.getMainHandItem();
            if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) {
                continue;
            }
            for (com.mcstudio.weaponspirit.evolution.Perk perk : com.mcstudio.weaponspirit.evolution.Perk.values()) {
                com.mcstudio.weaponspirit.evolution.PerkSet.remove(weapon, perk);
            }
            affected++;
        }
        int finalAffected = affected;
        source.sendSuccess(() -> Component.literal("已清空 " + finalAffected + " 把武器的全部词条"), true);
        return affected;
    }

    private static int giveLoyaltyBook(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        // 就是原版「忠诚」附魔书（不再是我们自己的同名附魔）
        ItemStack book = EnchantedBookItem.createForEnchantment(
                new EnchantmentInstance(net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 1));
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
        source.sendSuccess(() -> Component.literal("已发放原版「忠诚 I」附魔书（在铁砧上与器灵武器合成即可，规则见图鉴）"), false);
        return 1;
    }

    private static int giveItem(CommandSourceStack source, Item item, String name) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = new ItemStack(item);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        source.sendSuccess(() -> Component.literal("已发放 " + name), false);
        return 1;
    }

    private static ItemStack held(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        return player.getMainHandItem();
    }

    private static int awaken(CommandSourceStack source, String name) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ItemStack stack = held(source);
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        LifePersona persona = name == null ? null : LifePersona.byKey(name);
        if (name != null && persona == null) {
            source.sendFailure(Component.literal("性格只能是 taunt / sunny / cold / yandere"));
            return 0;
        }
        LifePersona chosen;
        if (persona == null) {
            chosen = LifePersona.random(source.getLevel().getRandom());
        } else {
            chosen = persona;
        }
        LifeHelper.awaken(stack, chosen);
        source.sendSuccess(() -> Component.literal("已觉醒：" + chosen.zhName()), false);
        return 1;
    }

    private static int info(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ItemStack stack = held(source);
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        LifePersona persona = LifeHelper.persona(stack);
        boolean yandere = persona != null && persona.isYandere();
        double points = LifeHelper.points(stack);
        double percent = LifeGrowth.bonusPercent(points, yandere) * (LifeHelper.level(stack) >= 2 ? 2.0D : 1.0D);
        ServerPlayer self = source.getPlayerOrException();
        String text = String.format(Locale.ROOT,
                "等级=%d 觉醒=%s 性格=%s 杀敌=%d 觉醒计数=%d/%d 耐久=%d/%d 有效进度=%.1f 加成=%.1f%% 主人=%s 强用=%d 挡刀=%d 狂热=%s 溢出=%.1f",
                LifeHelper.level(stack),
                LifeHelper.isAwakened(stack) ? "是" : "否",
                persona == null ? "未觉醒" : persona.zhName(),
                LifeHelper.kills(stack),
                LifeHelper.killsLv2(stack),
                LifeHelper.AWAKEN_KILLS,
                stack.getMaxDamage() - stack.getDamageValue(),
                stack.getMaxDamage(),
                points,
                percent,
                LifeHelper.owner(stack) == null ? "无" : LifeHelper.ownerName(stack),
                LifeHelper.forceCount(stack),
                LifeHelper.guardCount(stack),
                FrenzyManager.isFrenzy(self) ? "中" : "无",
                FrenzyManager.pendingOverflow(self));
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int setKills(CommandSourceStack source, int value) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ItemStack stack = held(source);
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        LifeHelper.setKills(stack, value);
        LifeHelper.setPoints(stack, value);
        // 觉醒只看「2 级状态下」的击杀数，所以这里一起写，否则调完杀敌数还是不会觉醒
        LifeHelper.setKillsLv2(stack, value);
        LifeHelper.setForceCount(stack, 0);
        source.sendSuccess(() -> Component.literal("杀敌数设为 " + value + "（含觉醒计数）"), false);
        return 1;
    }

    private static int setPoints(CommandSourceStack source, double value) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ItemStack stack = held(source);
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        LifeHelper.setPoints(stack, value);
        source.sendSuccess(() -> Component.literal(String.format(Locale.ROOT, "有效进度设为 %.1f", value)), false);
        return 1;
    }

    private static int setPersona(CommandSourceStack source, String name) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ItemStack stack = held(source);
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        LifePersona persona = LifePersona.byKey(name);
        if (persona == null) {
            source.sendFailure(Component.literal("性格只能是 taunt / sunny / cold / yandere"));
            return 0;
        }
        LifeHelper.setPersona(stack, persona);
        source.sendSuccess(() -> Component.literal("性格设为 " + persona.zhName()), false);
        return 1;
    }

    private static int clearOwner(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ItemStack stack = held(source);
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        LifeHelper.clearOwner(stack);
        source.sendSuccess(() -> Component.literal("已解除主人绑定"), false);
        return 1;
    }

    private static int giveBook(CommandSourceStack source, int level) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack book = EnchantedBookItem.createForEnchantment(
                new EnchantmentInstance(ModEnchantments.LIFE.get(), level));
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
        source.sendSuccess(() -> Component.literal("已发放「生命 " + level + "」附魔书"), false);
        return 1;
    }

    /** 复跑一次宝箱战利品函数，确认产出的书真的带 StoredEnchantments（而不是空书）。 */
    private static int lootTest(CommandSourceStack source) {
        ItemStack book = new ItemStack(Items.BOOK);
        LootItemFunction function = new EnchantRandomlyFunction.Builder()
                .withEnchantment(ModEnchantments.LIFE.get())
                .build();
        LootParams params = new LootParams.Builder(source.getLevel()).create(LootContextParamSets.EMPTY);
        LootContext context = new LootContext.Builder(params).create(null);
        ItemStack result = function.apply(book, context);
        String text = String.format(Locale.ROOT, "战利品函数产出: %s / 书内附魔数=%d / NBT=%s",
                result.getDisplayName().getString(),
                EnchantedBookItem.getEnchantments(result).size(),
                result.getTag() == null ? "无" : result.getTag().toString());
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    /** 反复跑附魔台的候选生成，证明「生命」永远不出现在附魔台里（M4）。 */
    private static int tableTest(CommandSourceStack source) {
        int rolls = 200;
        int hits = 0;
        int offers = 0;
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        for (int i = 0; i < rolls; i++) {
            for (EnchantmentInstance instance : net.minecraft.world.item.enchantment.EnchantmentHelper
                    .getAvailableEnchantmentResults(30, sword, false)) {
                offers++;
                if (instance.enchantment == ModEnchantments.LIFE.get()) {
                    hits++;
                }
            }
        }
        String text = String.format(Locale.ROOT, "附魔台 30 级 x %d 次：候选附魔 %d 条，其中生命 %d 条", rolls, offers, hits);
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int forceLine(CommandSourceStack source, String cat) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(stack)) {
            source.sendFailure(Component.literal("主手不是器灵武器"));
            return 0;
        }
        LifeDialogues.Cat category;
        try {
            category = LifeDialogues.Cat.valueOf(cat.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("未知场景: " + cat));
            return 0;
        }
        LifeEvents.say(player, stack, category);
        return 1;
    }
}
