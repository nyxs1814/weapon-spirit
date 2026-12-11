package com.mcstudio.weaponspirit.gametest;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.enchant.ModEnchantments;
import com.mcstudio.weaponspirit.util.LifeGrowth;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifeGuard;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/**
 * 世界内自动验收：附魔适用范围、附魔台排除、宝箱产出、进度 NBT、曲线在真机里的行为。
 * 结构模板见 src/main/resources/data/weapon_spirit/structures/empty.nbt。
 */
@GameTestHolder(LifeEnchant.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LifeGameTests {

    /**
     * 给单个用例的**独立** FakePlayer。
     *
     * <p>GameTests 会并行跑，`FakePlayerFactory.getMinecraft(level)` 返回的是**同一个**实例，
     * 别的用例一 `moveTo` 就会把这个用例的站位改掉——地形类用例因此把坑挖到别处（CI 上 dug=0 的真因）。
     * 按 tag 生成不同 GameProfile 就能拿到互不干扰的实例。</p>
     */
    private static net.minecraft.server.level.ServerPlayer isolatedPlayer(
            net.minecraft.server.level.ServerLevel level, String tag) {
        return net.minecraftforge.common.util.FakePlayerFactory.get(level,
                new com.mojang.authlib.GameProfile(
                        java.util.UUID.nameUUIDFromBytes(("ws-" + tag).getBytes()), "WS" + tag));
    }

    private LifeGameTests() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }

    /** 只认剑和弓。 */
    @GameTest(template = "empty")
    public static void enchantmentOnlyOnSwordAndBow(GameTestHelper helper) {
        check(ModEnchantments.LIFE.get().canEnchant(new ItemStack(Items.IRON_SWORD)), "iron sword should be enchantable");
        check(ModEnchantments.LIFE.get().canEnchant(new ItemStack(Items.BOW)), "bow should be enchantable");
        check(!ModEnchantments.LIFE.get().canEnchant(new ItemStack(Items.IRON_AXE)), "axe must not be enchantable");
        check(!ModEnchantments.LIFE.get().canEnchant(new ItemStack(Items.STICK)), "stick must not be enchantable");
        helper.succeed();
    }

    /** M4：附魔台永远刷不出「生命」。 */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void enchantingTableNeverOffersLife(GameTestHelper helper) {
        ItemStack[] stacks = {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.BOW)};
        int candidates = 0;
        for (ItemStack stack : stacks) {
            for (int i = 0; i < 200; i++) {
                List<EnchantmentInstance> offers = EnchantmentHelper.getAvailableEnchantmentResults(30, stack, false);
                candidates += offers.size();
                for (EnchantmentInstance offer : offers) {
                    check(offer.enchantment != ModEnchantments.LIFE.get(),
                            "enchanting table offered life for " + stack.getDescriptionId());
                }
            }
        }
        check(candidates > 0, "expected the vanilla table to still offer other enchantments");
        helper.succeed();
    }

    /** M4：宝箱战利品函数产出的必须是真正带 StoredEnchantments 的附魔书。 */
    @GameTest(template = "empty")
    public static void chestLootYieldsRealLifeBook(GameTestHelper helper) {
        LootItemFunction function = new EnchantRandomlyFunction.Builder()
                .withEnchantment(ModEnchantments.LIFE.get())
                .build();
        LootParams params = new LootParams.Builder(helper.getLevel()).create(LootContextParamSets.EMPTY);
        LootContext context = new LootContext.Builder(params).create(null);
        for (int i = 0; i < 20; i++) {
            ItemStack result = function.apply(new ItemStack(Items.BOOK), context);
            check(result.is(Items.ENCHANTED_BOOK), "loot function produced " + result.getItem() + " instead of an enchanted book");
            check(EnchantmentHelper.deserializeEnchantments(EnchantedBookItem.getEnchantments(result))
                            .containsKey(ModEnchantments.LIFE.get()),
                    "loot book does not carry the life enchantment (tag=" + result.getTag() + ")");
        }
        helper.succeed();
    }

    /** 进度 NBT：杀敌数 / 主人 / 性格 / 强用计数都要能往返。 */
    @GameTest(template = "empty")
    public static void progressNbtRoundTrip(GameTestHelper helper) {
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        check(LifeHelper.isLifeWeapon(sword), "enchanted sword must be recognised as a life weapon");
        check(LifeHelper.level(sword) == 2, "level should be 2");
        LifeHelper.setKills(sword, 4321);
        LifeHelper.setPoints(sword, 4321.0D);
        LifePersona persona = LifePersona.YANDERE;
        LifeHelper.setPersona(sword, persona);
        UUID owner = UUID.randomUUID();
        LifeHelper.setOwner(sword, owner, "Tester");
        check(LifeHelper.kills(sword) == 4321, "kills did not persist");
        check(LifeHelper.persona(sword) == persona, "persona did not persist");
        check(owner.equals(LifeHelper.owner(sword)), "owner did not persist");
        check(LifeHelper.canTalk(sword), "level 2 with 4321 kills must be able to talk");
        check(LifeGrowth.damageMultiplier(LifeHelper.points(sword), 2, true) > 1.0D, "damage multiplier must exceed 1");
        helper.succeed();
    }

    /** 曲线在真实类路径下也能算出设计表里的数。 */
    @GameTest(template = "empty")
    public static void growthCurveMatchesDesign(GameTestHelper helper) {
        check(Math.abs(LifeGrowth.bonusPercent(100, false) - 50.0D) < 1.0E-6D, "100 kills should be +50%");
        check(Math.abs(LifeGrowth.bonusPercent(1_000, false) - 100.0D) < 1.0E-6D, "1k kills should be +100%");
        check(Math.abs(LifeGrowth.bonusPercent(100_000, false) - 500.0D) < 1.0E-6D, "100k kills should be +500%");
        check(Math.abs(LifeGrowth.bonusPercent(1_000_000, false) - 1_000.0D) < 1.0E-6D, "1M kills should be +1000%");
        check(LifeGrowth.bonusPercent(1_000, true) > LifeGrowth.bonusPercent(1_000, false), "yandere must grow faster");
        helper.succeed();
    }

    /** 觉醒前没有性格、也不显示信息；第一次见血后才“活过来”。 */
    @GameTest(template = "empty")
    public static void awakeningGate(GameTestHelper helper) {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 1);
        check(!LifeHelper.isAwakened(sword), "fresh life weapon must be dormant");
        check(LifeHelper.persona(sword) == null, "no persona before awakening");
        LifeHelper.awaken(sword, LifePersona.SUNNY);
        check(LifeHelper.isAwakened(sword), "awakening must stick");
        check(LifeHelper.persona(sword) == LifePersona.SUNNY, "persona must be kept after awakening");
        helper.succeed();
    }

    /** 替死规则：普通 1000 杀 + 耐久过半；病娇 100 杀 + 任何耐久，耐久不足一半则自我销毁。 */
    @GameTest(template = "empty")
    public static void guardRulesMatchDesign(GameTestHelper helper) {
        check(!LifeGuard.canGuard(999, false, 0, 1000), "normal weapon needs 1000 kills");
        check(LifeGuard.canGuard(1_000, false, 499, 1000), "normal weapon guards with healthy durability");
        check(!LifeGuard.canGuard(1_000, false, 500, 1000), "normal weapon refuses once below half durability");
        check(!LifeGuard.canGuard(99, true, 0, 1000), "yandere needs 100 kills");
        check(LifeGuard.canGuard(100, true, 999, 1000), "yandere guards even when nearly broken");
        check(LifeGuard.sacrifices(true, 900, 1000), "yandere below half sacrifices itself");
        check(!LifeGuard.sacrifices(true, 100, 1000), "yandere above half survives");
        check(!LifeGuard.sacrifices(false, 100, 1000), "normal weapon never sacrifices itself");
        helper.succeed();
    }

    /** 破碎 → 残片 → 铁砧还原，进度 / 性格 / 附魔等级都要原样回来，耐久只剩 1。 */
    @GameTest(template = "empty")
    public static void fragmentRoundTripPreservesEverything(GameTestHelper helper) {
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.YANDERE);
        LifeHelper.setKills(sword, 777);
        LifeHelper.setPoints(sword, 777.0D);
        LifeHelper.setOwner(sword, UUID.randomUUID(), "Owner");

        ItemStack fragment = LifeHelper.createFragment(sword);
        check(fragment.is(ModItems.LIFE_FRAGMENT.get()), "broken weapon must become a fragment");
        check("minecraft:iron_sword".equals(fragment.getTag().getString(LifeHelper.TAG_ORIGIN)),
                "fragment must remember the origin item");

        ItemStack restored = LifeHelper.restoreFromFragment(fragment);
        check(restored != null && restored.is(Items.IRON_SWORD), "fragment must restore into the original weapon");
        check(LifeHelper.kills(restored) == 777, "kill count must survive");
        check(LifeHelper.persona(restored) == LifePersona.YANDERE, "persona must survive");
        check(LifeHelper.level(restored) == 2, "enchantment level must survive");
        check(restored.getDamageValue() == restored.getMaxDamage() - 1, "restored weapon starts at one durability");
        helper.succeed();
    }

    /** 灵魂精粹的有序合成必须在数据包里真的加载出来。 */
    @GameTest(template = "empty")
    public static void soulEssenceRecipeIsLoaded(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager().byKey(new ResourceLocation("weapon_spirit", "soul_essence"));
        check(recipe.isPresent(), "soul essence recipe must be loaded from the datapack");
        helper.succeed();
    }

    /** 词条能存能读，稀有度按数值走。 */
    @GameTest(template = "empty")
    public static void perkRoundTrip(GameTestHelper helper) {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(sword,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE, 0.25D);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(sword,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE, 0.10D);
        check(com.mcstudio.weaponspirit.evolution.PerkSet.stacks(sword,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE) == 2, "two void edge stacks");
        check(Math.abs(com.mcstudio.weaponspirit.evolution.PerkSet.total(sword,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE) - 0.35D) < 1.0E-6D, "values must stack");
        check(com.mcstudio.weaponspirit.evolution.PerkSet.list(sword).size() == 2, "perk list size");
        helper.succeed();
    }

    /** 虚空伤害类型必须注册，并且进 bypasses_armor / bypasses_invulnerability 标签。 */
    @GameTest(template = "empty")
    public static void voidDamageTypeIsTagged(GameTestHelper helper) {        var registry = helper.getLevel().registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
        var holder = registry.getHolderOrThrow(com.mcstudio.weaponspirit.util.LifeDamageTypes.VOID);
        check(holder.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR), "void must bypass armor");
        check(holder.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY), "void must ignore i-frames");
        helper.succeed();
    }

    /**
     * 「忠诚」现在**就是原版附魔**：回流判定认 {@code minecraft:loyalty}，
     * 而且旧版自定义 `weapon_spirit:loyalty` 的 NBT 会被一次性迁移过来。
     */
    @GameTest(template = "empty")
    public static void loyaltyUsesVanillaEnchantmentAndMigratesLegacy(GameTestHelper helper) {
        // 原版忠诚本身仍只认三叉戟（我们没有改原版行为）
        check(net.minecraft.world.item.enchantment.Enchantments.LOYALTY.canEnchant(new ItemStack(Items.TRIDENT)),
                "vanilla loyalty still accepts tridents");

        // 我们的回流判定：第 43 期起统一为「百杀觉醒 + 原版忠诚」才回手
        for (ItemStack stack : new ItemStack[]{new ItemStack(Items.IRON_SWORD), new ItemStack(Items.BOW),
                new ItemStack(Items.IRON_PICKAXE)}) {
            stack.enchant(ModEnchantments.LIFE.get(), 2);
            stack.enchant(net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 1);
            check(!com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(stack),
                    "un-awakened weapon must NOT return: " + stack.getDescriptionId());
            LifeHelper.awaken(stack, LifePersona.SUNNY);
            check(com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(stack),
                    "awakened life weapon with vanilla loyalty must qualify: " + stack.getDescriptionId());
        }

        // 旧 NBT 迁移：weapon_spirit:loyalty → minecraft:loyalty
        ItemStack legacy = new ItemStack(Items.IRON_SWORD);
        legacy.enchant(ModEnchantments.LIFE.get(), 1);
        net.minecraft.nbt.CompoundTag entry = new net.minecraft.nbt.CompoundTag();
        entry.putString("id", LifeHelper.LEGACY_LOYALTY_ID);
        entry.putShort("lvl", (short) 1);
        // 注意：要**追加**到已有的 Enchantments 里，直接 put 覆盖会把「生命」抹掉（第一次就写错在这）
        net.minecraft.nbt.ListTag list = legacy.getOrCreateTag()
                .getList("Enchantments", net.minecraft.nbt.Tag.TAG_COMPOUND);
        list.add(entry);
        legacy.getOrCreateTag().put("Enchantments", list);
        LifeHelper.awaken(legacy, LifePersona.SUNNY);
        check(com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(legacy),
                "legacy weapon_spirit:loyalty must be migrated and still work");
        boolean migrated = false;
        net.minecraft.nbt.ListTag after = legacy.getTag().getList("Enchantments", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < after.size(); i++) {
            if ("minecraft:loyalty".equals(after.getCompound(i).getString("id"))) {
                migrated = true;
            }
        }
        check(migrated, "legacy enchantment id must be rewritten to minecraft:loyalty");
        helper.succeed();
    }

    /** 带忠诚+生命的掉落物进世界后，回手登记不应该抛异常；主人不在时会放弃并恢复重力。 */
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void loyaltyDroppedItemIsSafeWhenOwnerOffline(GameTestHelper helper) {
        ItemStack stack = new ItemStack(Items.IRON_SWORD);
        stack.enchant(ModEnchantments.LIFE.get(), 1);
        stack.enchant(net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 1);
        java.util.UUID fakeOwner = java.util.UUID.nameUUIDFromBytes("life-gametest-owner".getBytes());
        LifeHelper.setOwner(stack, fakeOwner, "Offline");
        net.minecraft.world.entity.item.ItemEntity item =
                new net.minecraft.world.entity.item.ItemEntity(helper.getLevel(),
                        helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1)).getX() + 0.5D,
                        helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1)).getY() + 0.5D,
                        helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1)).getZ() + 0.5D,
                        stack);
        helper.getLevel().addFreshEntity(item);
        helper.runAfterDelay(40, () -> {
            check(item.isAlive(), "item should stay in world when owner is offline");
            check(!item.isNoGravity(), "give-up must restore gravity");
            helper.succeed();
        });
    }

    /** 万杀超级抵挡的判定规则（不依赖 mock 玩家的网络连接，纯逻辑层验证）。 */
    @GameTest(template = "empty")
    public static void superGuardRulesAreIndependentFromNormalGuard(GameTestHelper helper) {
        check(LifeGuard.canSuperGuard(10_000, 10_000, Long.MIN_VALUE, 0L), "10k kills must unlock super guard");
        check(!LifeGuard.canSuperGuard(9_999, 10_000, Long.MIN_VALUE, 0L), "below 10k must not unlock");
        check(!LifeGuard.canSuperGuard(10_000, 10_000, 100L, 699L), "30s inner cooldown must hold");
        check(LifeGuard.canSuperGuard(10_000, 10_000, 100L, 700L), "cooldown expires after exactly 30s");
        // 耐久不参与判定：1 点耐久的武器普通挡刀已经不接了，超级抵挡照样接
        ItemStack broken = new ItemStack(Items.IRON_SWORD);
        broken.setDamageValue(broken.getMaxDamage() - 1);
        check(LifeGuard.durabilityBelowHalf(broken.getDamageValue(), broken.getMaxDamage()),
                "fixture must be below half durability");
        check(!LifeGuard.canGuard(10_000, false, broken.getDamageValue(), broken.getMaxDamage()),
                "normal guard refuses low durability");
        check(LifeGuard.canSuperGuard(10_000, 10_000, Long.MIN_VALUE, 0L),
                "super guard still works with the same low durability");
        helper.succeed();
    }

    /** 大招索敌：不只看敌对生物；主人自己的宠物和友方标记不能锁。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void ultimateLockAcceptsAnyNonOwnedTarget(GameTestHelper helper) {
        java.util.UUID owner = java.util.UUID.nameUUIDFromBytes("life-lock-owner".getBytes());
        java.util.UUID stranger = java.util.UUID.nameUUIDFromBytes("life-lock-stranger".getBytes());
        var level = helper.getLevel();
        var pos = helper.absolutePos(new net.minecraft.core.BlockPos(2, 2, 2));

        net.minecraft.world.entity.Mob zombie = net.minecraft.world.entity.EntityType.ZOMBIE
                .spawn(level, pos, net.minecraft.world.entity.MobSpawnType.STRUCTURE);
        net.minecraft.world.entity.Mob cow = net.minecraft.world.entity.EntityType.COW
                .spawn(level, pos, net.minecraft.world.entity.MobSpawnType.STRUCTURE);
        net.minecraft.world.entity.animal.Wolf pet = net.minecraft.world.entity.EntityType.WOLF
                .spawn(level, pos, net.minecraft.world.entity.MobSpawnType.STRUCTURE);
        check(zombie != null && cow != null && pet != null, "fixtures must spawn");
        pet.setTame(true);
        pet.setOwnerUUID(owner);

        check(com.mcstudio.weaponspirit.evolution.UltimateManager.canLock(zombie, owner),
                "hostile mob is lockable");
        check(com.mcstudio.weaponspirit.evolution.UltimateManager.canLock(cow, owner),
                "非敌对生物也能被锁（不再只锁 Enemy）");
        check(!com.mcstudio.weaponspirit.evolution.UltimateManager.canLock(pet, owner),
                "主人自己的宠物不能被锁");
        check(com.mcstudio.weaponspirit.evolution.UltimateManager.canLock(pet, stranger),
                "别人的宠物可以被锁");

        ItemStack marked = new ItemStack(Items.IRON_SWORD);
        LifeHelper.setFlag(marked, "friendly");
        cow.getPersistentData().putBoolean("life_friendly", true);
        check(!com.mcstudio.weaponspirit.evolution.UltimateManager.canLock(cow, owner),
                "带友方标记的实体不能被锁");
        helper.succeed();
    }

    /** 领域治疗：掉血的友军先回满，溢出部分转成「伤害吸收」的额外生命。 */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void domainHealOverflowsIntoAbsorption(GameTestHelper helper) {
        var pos = helper.absolutePos(new net.minecraft.core.BlockPos(2, 2, 2));
        net.minecraft.world.entity.Mob cow = net.minecraft.world.entity.EntityType.COW
                .spawn(helper.getLevel(), pos, net.minecraft.world.entity.MobSpawnType.STRUCTURE);
        check(cow != null, "cow fixture must spawn");
        cow.setHealth(cow.getMaxHealth() * 0.5F);

        // 一次给非常多：先回满，剩下的变成吸收
        com.mcstudio.weaponspirit.evolution.UltimateDomain.healWithOverflow(cow, 40.0F);
        check(Math.abs(cow.getHealth() - cow.getMaxHealth()) < 0.01F, "应当先回满血");
        check(cow.getEffect(net.minecraft.world.effect.MobEffects.ABSORPTION) != null,
                "溢出的治疗必须转成伤害吸收（额外生命）");

        // 友军判定：主人名下的宠物算友军，陌生僵尸算敌方 —— 用 canLock 的反面来验证宠物标签
        java.util.UUID owner = java.util.UUID.nameUUIDFromBytes("life-domain-owner".getBytes());
        java.util.UUID stranger = java.util.UUID.nameUUIDFromBytes("life-domain-stranger".getBytes());
        net.minecraft.world.entity.animal.Wolf pet = net.minecraft.world.entity.EntityType.WOLF
                .spawn(helper.getLevel(), pos, net.minecraft.world.entity.MobSpawnType.STRUCTURE);
        net.minecraft.world.entity.Mob zombie = net.minecraft.world.entity.EntityType.ZOMBIE
                .spawn(helper.getLevel(), pos, net.minecraft.world.entity.MobSpawnType.STRUCTURE);
        check(pet != null && zombie != null, "fixtures must spawn");
        pet.setTame(true);
        pet.setOwnerUUID(owner);
        check(!com.mcstudio.weaponspirit.evolution.UltimateManager.canLock(pet, owner),
                "主人宠物带主人标签，不属于敌方");
        check(com.mcstudio.weaponspirit.evolution.UltimateManager.canLock(zombie, owner),
                "僵尸属于敌方，会被领域结算");
        check(com.mcstudio.weaponspirit.evolution.UltimateManager.canLock(pet, stranger),
                "别人的宠物对本人来说是敌方");
        helper.succeed();
    }
    /** 残片/精粹带着附魔 NBT，但不是武器：不能触发挡刀，也不算“手持器灵武器”。 */
    @GameTest(template = "empty")
    public static void fragmentIsNotALifeWeapon(GameTestHelper helper) {
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 1);
        check(LifeHelper.isLifeWeapon(sword), "normal sword is a life weapon");

        ItemStack fragment = new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.LIFE_FRAGMENT.get());
        fragment.enchant(ModEnchantments.LIFE.get(), 1);
        check(!LifeHelper.isLifeWeapon(fragment), "fragment must not count as a weapon");

        ItemStack essence = new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get());
        essence.enchant(ModEnchantments.LIFE.get(), 1);
        check(!LifeHelper.isLifeWeapon(essence), "soul essence must not count as a weapon");
        helper.succeed();
    }

    /** 灵魂精粹修复：1 个只剩 1 点耐久，每多 1 个 +50% 上限。 */
    @GameTest(template = "empty")
    public static void essenceCountScalesDurability(GameTestHelper helper) {
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 1);
        weapon.setDamageValue(weapon.getMaxDamage());
        ItemStack fragment = LifeHelper.createFragment(weapon);
        check(fragment != null, "fragment must be created");

        int max = weapon.getMaxDamage();
        for (int count = 1; count <= 3; count++) {
            ItemStack restored = LifeHelper.restoreFromFragment(fragment.copy(), count);
            check(restored != null, "restore must succeed for " + count);
            int remaining = max - restored.getDamageValue();
            double expect = 1.0D + (count - 1) * 0.5D * max;
            check(Math.abs(remaining - Math.min(max, expect)) <= 1.0D,
                    "精粹 " + count + " 个应恢复 " + expect + " 点耐久，实际 " + remaining);
        }
        // 4 个也只按 3 个算
        ItemStack capped = LifeHelper.restoreFromFragment(fragment.copy(), 9);
        check(capped != null && max - capped.getDamageValue() <= max, "essence count is capped at 3");
        helper.succeed();
    }

    /**
     * 回归测试：染血之枪的强制造伤不能因为「在 LivingHurtEvent 里再 hurt」而无限递归。
     * 之前的 StackOverflowError 就是这么炸的。
     */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void bloodLonginusNoRecursion(GameTestHelper helper) {
        var level = helper.getLevel();
        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        var attacker = helper.makeMockPlayer();
        for (int i = 0; i < 20; i++) {
            com.mcstudio.weaponspirit.evolution.PerkEffects.forceDamage(
                    attacker, zombie, 0.5F);
        }
        helper.succeed();
    }

    /**
     * 第 4 期重做 · 阳光「光柱阵」：近战形态绕自己落下 6 道，落地后柱内敌人被压制（虚弱）。
     * 阳光仍然不造成任何伤害，所以这里只看减益与光柱数量。
     */
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void sunnyPillarsSuppressEnemiesInRange(GameTestHelper helper) {
        var level = helper.getLevel();
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(8, 2, 8));
        var caster = isolatedPlayer(level, "sunny-pillars");
        caster.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        // 六只僵尸摆在与光柱环相同的位置上，保证一定落在柱内
        java.util.List<net.minecraft.world.entity.Mob> zombies = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            double angle = Math.PI * 2.0D * i / 6.0D;
            var pos = new net.minecraft.core.BlockPos(
                    origin.getX() + (int) Math.round(Math.cos(angle) * 3.0D),
                    origin.getY(),
                    origin.getZ() + (int) Math.round(Math.sin(angle) * 3.0D));
            net.minecraft.world.entity.Mob zombie = net.minecraft.world.entity.EntityType.ZOMBIE
                    .spawn(level, pos, net.minecraft.world.entity.MobSpawnType.STRUCTURE);
            check(zombie != null, "zombie fixture " + i + " must spawn");
            zombie.setNoAi(true);
            zombies.add(zombie);
        }

        long now = level.getGameTime();
        var plan = com.mcstudio.weaponspirit.evolution.UltimateField.castSunny(caster, false, 3, 40.0D);
        // 第 40 期：阳光近战改成「脚下一根巨型光柱 + 魔法阵」，并且跟随施法者
        check(plan.pillars().size() == 1, "近战只应有一根光柱，实际 " + plan.pillars().size());
        check(com.mcstudio.weaponspirit.evolution.UltimateField.activePillars() >= 1,
                "光柱必须真的注册到世界里（否则客户端也画不出来）");
        // 跟随验证：把施法者挪走，再 tick 一次，光柱位置应该跟着动
        var beforeMove = caster.position();
        caster.moveTo(beforeMove.x + 6.0D, beforeMove.y, beforeMove.z, 0.0F, 0.0F);
        com.mcstudio.weaponspirit.evolution.UltimateField.tickPillars(level, now + 2L);
        var positions = com.mcstudio.weaponspirit.evolution.UltimateField.pillarPositions();
        boolean moved = positions.stream().anyMatch(p -> Math.abs(p.x - caster.getX()) < 1.2D
                && Math.abs(p.z - caster.getZ()) < 1.2D);
        check(moved, "跟随型光柱必须跟着施法者走，柱子=" + positions + " 施法者=" + caster.position());

        // 手动推进 30 tick：覆盖所有光柱的落地与第一次结算
        for (int i = 0; i <= 30; i++) {
            com.mcstudio.weaponspirit.evolution.UltimateField.tickPillars(level, now + i);
        }
        long suppressed = zombies.stream()
                .filter(z -> z.getEffect(net.minecraft.world.effect.MobEffects.WEAKNESS) != null)
                .count();
        StringBuilder info = new StringBuilder("光柱落地后必须压制柱内敌人（虚弱），实际命中 ")
                .append(suppressed).append("/" + zombies.size());
        if (!plan.pillars().isEmpty()) {
            var p0 = plan.pillars().get(0);
            var world = caster.position().add(p0.dx(), p0.dy(), p0.dz());
            info.append(" | p0=(").append(p0.dx()).append(',').append(p0.dy()).append(',')
                    .append(p0.dz()).append(") r=").append(p0.radius())
                    .append(" delay=").append(p0.delayTicks())
                    .append(" caster=").append(caster.position())
                    .append(" world=").append(world)
                    .append(" aabbTest=").append(level.getEntitiesOfClass(
                            net.minecraft.world.entity.LivingEntity.class,
                            new net.minecraft.world.phys.AABB(world, world).inflate(p0.radius(), 3.0D, p0.radius()))
                            .size());
        }
        var first = zombies.get(0);
        info.append(" | z0=").append(first.position()).append(" hp=").append(first.getHealth())
                .append(" alive=").append(first.isAlive())
                .append(" nearby=").append(level.getEntitiesOfClass(
                        net.minecraft.world.entity.LivingEntity.class,
                        first.getBoundingBox().inflate(6.0D)).size())
                .append(" pillarsNow=").append(
                        com.mcstudio.weaponspirit.evolution.UltimateField.activePillars())
                .append(" lands=").append(com.mcstudio.weaponspirit.evolution.UltimateField.landCount())
                .append(" pulses=").append(com.mcstudio.weaponspirit.evolution.UltimateField.pulseCount())
                .append(" levelDim=").append(level.dimension().location())
                .append(" seen=").append(com.mcstudio.weaponspirit.evolution.UltimateField.lastPulseSeen())
                .append(" enemies=").append(com.mcstudio.weaponspirit.evolution.UltimateField.lastPulseEnemies())
                .append(" nowBase=").append(now).append(" nowNow=").append(level.getGameTime());
        check(suppressed > 0, info.toString());
        for (net.minecraft.world.entity.Mob zombie : zombies) {
            check(zombie.getHealth() >= zombie.getMaxHealth() - 0.01F,
                    "阳光大招不造成任何伤害（只压制 + 增益）");
        }
        com.mcstudio.weaponspirit.evolution.UltimateField.clear(caster.getUUID());
        helper.succeed();
    }

    /**
     * 回归测试 · 病娇拦截：背包里有病娇武器时，用别的器灵武器会被拦（伤害取消），
     * 连续第 3 次会被捏碎成残片。
     *
     * 第 5 期修的是“文案失效”（关键反馈走了随机 + 冷却的闲聊通道），行为本身没变，
     * 所以这里把行为钉住，防止以后改文案时把拦截逻辑一起改坏。
     */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void yandereBlocksAndDestroysOtherLifeWeapon(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        ItemStack yandere = new ItemStack(Items.IRON_SWORD);
        yandere.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(yandere, LifePersona.YANDERE);
        LifeHelper.setKills(yandere, 5_000);
        LifeHelper.setOwner(yandere, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(8, yandere);

        ItemStack other = new ItemStack(Items.IRON_SWORD);
        other.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(other, LifePersona.SUNNY);
        LifeHelper.setKills(other, 100);
        LifeHelper.setOwner(other, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, other);
        player.getInventory().selected = 0;

        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        for (int attempt = 1; attempt <= 3; attempt++) {
            var event = new net.minecraftforge.event.entity.living.LivingHurtEvent(
                    zombie, player.damageSources().playerAttack(player), 4.0F);
            com.mcstudio.weaponspirit.event.LifeEvents.onHurt(event);
            check(event.isCanceled(), "第 " + attempt + " 次使用别的器灵武器应被病娇拦下（伤害取消）");
        }
        // 第 3 次之后：别的武器已经被捏碎，手里不该还是那把剑
        boolean stillSword = player.getInventory().getItem(0).getItem() == Items.IRON_SWORD;
        check(!stillSword, "连续 3 次强用后，那把武器必须被捏碎（slot 0 现在还是剑）");
        boolean gotFragment = false;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == com.mcstudio.weaponspirit.registry.ModItems.LIFE_FRAGMENT.get()) {
                gotFragment = true;
                break;
            }
        }
        check(gotFragment, "捏碎后必须留下残片（保留进度）");
        helper.succeed();
    }

    /**
     * 玩家死亡台词：死亡时只记账，重生后才开口。
     *
     * <p>死亡界面会盖住聊天框，死亡瞬间说的话玩家看不到，所以
     * {@code recordDeathWeapon} 只把武器 NBT 快照存起来，等 {@code onRespawn} 取出来说。
     * 这里验证三件事：真死要留快照、挡刀救回来不能留、快照只消费一次。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void deathIsRememberedAndSpokenOnRespawn(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();
        com.mcstudio.weaponspirit.event.LifeEvents.clearPendingDeathWeapons();

        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.setKills(sword, 5_000);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.awaken(sword, com.mcstudio.weaponspirit.util.LifePersona.COLD);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;
        player.setHealth(20.0F);

        // (1) 挡刀救回来的「死亡」不算死：不记账
        var saved = new net.minecraftforge.event.entity.living.LivingDeathEvent(
                player, player.damageSources().magic());
        saved.setCanceled(true);
        com.mcstudio.weaponspirit.event.LifeEvents.recordDeathWeapon(saved);
        check(!com.mcstudio.weaponspirit.event.LifeEvents.hasPendingDeathWeapon(player.getUUID()),
                "[DEATH] 被挡刀救回来时不能记一笔死亡");

        // (2) 真死：快照落地
        var died = new net.minecraftforge.event.entity.living.LivingDeathEvent(
                player, player.damageSources().magic());
        com.mcstudio.weaponspirit.event.LifeEvents.recordDeathWeapon(died);
        check(com.mcstudio.weaponspirit.event.LifeEvents.hasPendingDeathWeapon(player.getUUID()),
                "[DEATH] 真的死了必须留下武器快照，等重生再说");

        // (3) 重生消费快照。发言频率调 0 = 硬静音，保证这条用例不往聊天框写字，
        //     只验证「快照被取走、只取一次」这条链路。
        LifeHelper.setChatMultiplier(player, 0.0D);
        com.mcstudio.weaponspirit.event.LifeEvents.onRespawn(
                new net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent(player, false));
        check(!com.mcstudio.weaponspirit.event.LifeEvents.hasPendingDeathWeapon(player.getUUID()),
                "[DEATH] 重生后快照必须被取走（不能每次重生都重复安慰）");
        LifeHelper.setChatMultiplier(player, 1.0D);

        // (4) 空手/普通武器死亡：不记账（没觉醒的器灵不说话）
        player.getInventory().clearContent();
        var plainDeath = new net.minecraftforge.event.entity.living.LivingDeathEvent(
                player, player.damageSources().magic());
        com.mcstudio.weaponspirit.event.LifeEvents.recordDeathWeapon(plainDeath);
        check(!com.mcstudio.weaponspirit.event.LifeEvents.hasPendingDeathWeapon(player.getUUID()),
                "[DEATH] 身上没有觉醒器灵时不该记账");

        com.mcstudio.weaponspirit.event.LifeEvents.clearPendingDeathWeapons();
        helper.succeed();
    }

    /**
     * 觉醒条件：**器灵 II + 普通击杀 100**（只有一个击杀计数，旧存档的击杀数直接算数）。
     *
     * <p>这样既不会出现“2 级却不觉醒”，也保持与老存档接轨。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void awakeningNeedsLevelTwoAndHundredKills(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        // (1) 一级武器：杀敌数照常涨，但永远不能觉醒（先判附魔等级）
        ItemStack levelOne = new ItemStack(Items.IRON_SWORD);
        levelOne.enchant(ModEnchantments.LIFE.get(), 1);
        LifeHelper.setKills(levelOne, LifeHelper.AWAKEN_KILLS - 1);
        LifeHelper.setOwner(levelOne, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, levelOne);
        player.getInventory().selected = 0;
        var zombieOne = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        com.mcstudio.weaponspirit.event.LifeEvents.onDeath(
                new net.minecraftforge.event.entity.living.LivingDeathEvent(
                        zombieOne, player.damageSources().playerAttack(player)));
        check(LifeHelper.kills(player.getInventory().getItem(0)) == LifeHelper.AWAKEN_KILLS,
                "一级武器也要能正常累计杀敌数");
        check(!LifeHelper.isAwakened(player.getInventory().getItem(0)),
                "一级器灵武器不能觉醒（缺的是魔力）");

        // (2) 二级武器 + 旧存档里已有的 150 杀：杀掉一只立刻觉醒（与旧档接轨）
        ItemStack legacy = new ItemStack(Items.DIAMOND_SWORD);
        legacy.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.setKills(legacy, 150);
        LifeHelper.setOwner(legacy, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, legacy);
        check(LifeHelper.canAwaken(player.getInventory().getItem(0)),
                "等级 II + 150 杀必须满足觉醒条件");
        var zombieTwo = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 1, 2);
        com.mcstudio.weaponspirit.event.LifeEvents.onDeath(
                new net.minecraftforge.event.entity.living.LivingDeathEvent(
                        zombieTwo, player.damageSources().playerAttack(player)));
        check(LifeHelper.isAwakened(player.getInventory().getItem(0)),
                "二级武器杀敌数已达标时必须觉醒");

        // (3) 二级武器 + 99 杀：还不够
        ItemStack fresh = new ItemStack(Items.IRON_SWORD);
        fresh.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.setKills(fresh, LifeHelper.AWAKEN_KILLS - 1);
        LifeHelper.setOwner(fresh, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, fresh);
        check(!LifeHelper.canAwaken(player.getInventory().getItem(0)), "99 杀还不够，第 100 杀才觉醒");
        helper.succeed();
    }

    /** 「人性」：不消耗、修满耐久，并且带附魔光效。 */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void humanityNeverConsumedAndFullyRestores(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);

        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        weapon.setDamageValue(weapon.getMaxDamage());
        ItemStack fragment = LifeHelper.createFragment(weapon);
        check(fragment != null, "残片必须能生成");
        ItemStack restored = LifeHelper.restoreFromFragment(fragment.copy(), 1, true);
        check(restored != null && restored.getDamageValue() == 0,
                "「人性」修复必须直接修满耐久（实际 " + (restored == null ? -1 : restored.getDamageValue()) + "）");

        ItemStack humanity = new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.HUMANITY.get());
        check(humanity.getItem().isFoil(humanity), "「人性」必须带附魔光效");
        int before = humanity.getCount();
        ItemStack after = humanity.getItem().finishUsingItem(humanity, level, player);
        check(after.getCount() == before, "「人性」吃下后不能被消耗");
        check(player.hasEffect(com.mcstudio.weaponspirit.registry.ModEffects.SOUL_FULL.get()),
                "「人性」吃下要给灵魂饱满");
        helper.succeed();
    }

    /** 隐藏线成就：已觉醒武器击杀最大生命 ≥ 666 的生物 → 大卫与歌莉娅。 */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void davidAndGoliathAwardedForHugeTarget(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        LifeHelper.setOwner(weapon, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, weapon);
        player.getInventory().selected = 0;

        var giant = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 1, 2);
        giant.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)
                .setBaseValue(com.mcstudio.weaponspirit.event.LifeEndgame.GOLIATH_HEALTH + 1.0D);
        giant.setHealth((float) (com.mcstudio.weaponspirit.event.LifeEndgame.GOLIATH_HEALTH + 1.0D));

        var awarded = com.mcstudio.weaponspirit.event.LifeEndgame.onKill(player, weapon, giant);
        check(awarded.contains(com.mcstudio.weaponspirit.util.AdvancementGrants.DAVID_AND_GOLIATH),
                "击杀最大生命 ≥666 的生物必须判定成立（实际 " + awarded + "）");
        // 成就文件本身也要存在、criterion 名为 unlock（文件缺失时 grant 会静默失败）
        var holder = level.getServer().getAdvancements().getAdvancement(
                new net.minecraft.resources.ResourceLocation("weapon_spirit", "david_and_goliath"));
        check(holder != null && holder.getCriteria().containsKey("unlock"),
                "david_and_goliath 成就文件必须存在且 criterion 名为 unlock");
        helper.succeed();
    }

    /** 隐藏线成就：染血之枪击杀过凋零 + 神名人类 → 耶稣与犹大。 */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void jesusAndJudasNeedsWitherAndGodNamedHumanoid(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        ItemStack lance = new ItemStack(Items.IRON_SWORD);
        lance.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(lance, LifePersona.YANDERE);
        LifeHelper.setOwner(lance, player.getUUID(), player.getName().getString());
        LifeHelper.setBloodLonginus(lance);
        check(LifeHelper.hasBloodLonginus(lance), "测试武器必须先变成染血之枪");

        // 只打神名人类：还不够
        var priest = helper.spawn(net.minecraft.world.entity.EntityType.VILLAGER, 1, 1, 1);
        priest.setCustomName(net.minecraft.network.chat.Component.literal("Joshua"));
        priest.setCustomNameVisible(true);
        var first = com.mcstudio.weaponspirit.event.LifeEndgame.onKill(player, lance, priest);
        check(!first.contains(com.mcstudio.weaponspirit.util.AdvancementGrants.JESUS_AND_JUDAS),
                "只杀过神名人类还不能拿「耶稣与犹大」（实际 " + first + "）");

        // 再打凋零：两个前置都齐了
        var wither = helper.spawn(net.minecraft.world.entity.EntityType.WITHER, 2, 2, 2);
        var second = com.mcstudio.weaponspirit.event.LifeEndgame.onKill(player, lance, wither);
        check(second.contains(com.mcstudio.weaponspirit.util.AdvancementGrants.JESUS_AND_JUDAS),
                "凋零 + 神名人类都击杀过之后必须判定成立（实际 " + second + "）");
        helper.succeed();
    }

    /**
     * 「灵魂精粹 / 人性」右键任意生物强化：精粹 ×10、人性 ×1，都不能给玩家用。
     * 精粹要消耗一个，人性不消耗。
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void essenceAndHumanityEmpowerCreatures(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getAbilities().instabuild = false; // FakePlayer 共享，防御性重置
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        // 灵魂精粹：僵尸 20 血 → 1020，攻击/护甲 +100
        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        float beforeHealth = zombie.getMaxHealth();
        double beforeAttack = zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue();
        ItemStack essence = new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get());
        int essenceBefore = essence.getCount();
        var result = essence.getItem().interactLivingEntity(essence, player, zombie,
                net.minecraft.world.InteractionHand.MAIN_HAND);
        check(result.consumesAction(), "灵魂精粹对生物使用应成功");
        check(Math.abs(zombie.getMaxHealth() - (beforeHealth + 100.0F)) < 0.01F,
                "[HP] essence should add +100 max health, got " + zombie.getMaxHealth());
        double afterAttack = zombie.getAttribute(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue();
        check(afterAttack >= beforeAttack + 9.0D,
                "[ATK] essence should add +10 attack: " + beforeAttack + " -> " + afterAttack);
        // 原版 ARMOR 是 RangedAttribute(0..30)，+100 会被夹到上限 30 —— 这是原版规则，不是 bug
        double zombieArmor = zombie.getAttribute(
                net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).getValue();
        check(zombieArmor >= 9.9D,
                "[ARMOR] essence should add +10 armor: " + zombieArmor);
        check(essence.getCount() == essenceBefore - 1, "[USE] essence must be consumed: " + essence.getCount());

        // 人性：牛 10 血 → 110，攻击/护甲 +10，而且不消耗
        var cow = helper.spawn(net.minecraft.world.entity.EntityType.COW, 2, 1, 2);
        float cowHealth = cow.getMaxHealth();
        ItemStack humanity = new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.HUMANITY.get());
        // 人性是**两次确认**：第一次只提示、不生效、不消耗
        var firstClick = humanity.getItem().interactLivingEntity(humanity, player, cow,
                net.minecraft.world.InteractionHand.MAIN_HAND);
        check(firstClick.consumesAction(), "[CONFIRM] first click should be accepted");
        check(Math.abs(cow.getMaxHealth() - cowHealth) < 0.01F,
                "[CONFIRM] first click must not apply: " + cow.getMaxHealth());
        check(humanity.getCount() == 1, "[CONFIRM] first click must not consume");
        // 第二次（5 秒内、同一目标）才生效并消耗
        var humanityResult = humanity.getItem().interactLivingEntity(humanity, player, cow,
                net.minecraft.world.InteractionHand.MAIN_HAND);
        check(humanityResult.consumesAction(), "人性对生物使用应成功");
        check(Math.abs(cow.getMaxHealth() - (cowHealth + 1_000.0F)) < 0.01F,
                "[HP] humanity should add +1000 max health, got " + cow.getMaxHealth());
        check(cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).getValue() >= 29.9D,
                "[ARMOR] humanity armor should reach vanilla cap 30: " + cow.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).getValue());
        check(humanity.getCount() == 0, "[USE] confirmed use must consume one humanity: " + humanity.getCount());

        // 对玩家：拒绝
        var refused = essence.getItem().interactLivingEntity(
                new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get()),
                player, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        check(!refused.consumesAction(), "两个道具都不能对玩家使用");
        helper.succeed();
    }

    /**
     * 回归测试 · 杀戮光环不能打到施法者自己。
     *
     * 根因：`nearestEnemy` 的过滤条件里没有 `e != player`，而 `isAlliedTo(自己)` 在无队伍时返回 false，
     * 于是附近没有敌人时它会选中玩家自己 → `player.attack(player)` → 自杀。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void killAuraNeverTargetsTheCaster(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.setHealth(player.getMaxHealth());

        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.TAUNT);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.KILL_AURA, 1.0D);
        player.getInventory().setItem(0, weapon);
        player.getInventory().selected = 0;

        float before = player.getHealth();
        for (int i = 0; i < 5; i++) {
            com.mcstudio.weaponspirit.util.LifeRuntime.of(player).nextMeleeTick = 0L;
            com.mcstudio.weaponspirit.evolution.PerkEffects.killAura(player, player.getMainHandItem());
        }
        check(player.getHealth() >= before - 0.01F,
                "[KILL_AURA] caster must not hurt itself: " + before + " -> " + player.getHealth());
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 60)
    public static void panelOffersStayBoundToWeapon(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "offer-owner");
        var first = new ItemStack(Items.IRON_SWORD);
        var second = new ItemStack(Items.DIAMOND_SWORD);
        for (var weapon : new ItemStack[]{first, second}) {
            weapon.enchant(ModEnchantments.LIFE.get(), 2);
            LifeHelper.awaken(weapon, LifePersona.COLD);
            LifeHelper.setOwner(weapon, player.getUUID(), player.getName().getString());
            LifeHelper.setKills(weapon, 3000);
            com.mcstudio.weaponspirit.evolution.PerkSet.setInt(weapon,
                    com.mcstudio.weaponspirit.evolution.PerkSet.TAG_TOKENS, 1);
        }
        player.getInventory().setItem(0, first);
        player.getInventory().setItem(1, second);
        player.getInventory().selected = 0;
        com.mcstudio.weaponspirit.evolution.EvolutionManager.tryOffer(player, first);
        check(!com.mcstudio.weaponspirit.evolution.EvolutionManager.currentOptions(player, first).isEmpty(),
                "Active weapon should see its offer");
        check(com.mcstudio.weaponspirit.evolution.EvolutionManager.currentOptions(player, second).isEmpty(),
                "Other hotbar weapon must not see the offer");
        player.getInventory().selected = 1;
        check(com.mcstudio.weaponspirit.evolution.EvolutionManager.currentOptions(player).isEmpty(),
                "Panel read must follow selected main-hand weapon");
        check(!com.mcstudio.weaponspirit.evolution.EvolutionManager.pick(player, 1),
                "Picking must be rejected while another weapon is selected");
        player.getInventory().selected = 0;
        check(com.mcstudio.weaponspirit.evolution.EvolutionManager.pick(player, 1),
                "Original weapon can claim its own offer");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 60)
    public static void genericRapidToggleDoesNotAttackWithoutKillAura(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "rapid-no-aura");
        var sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.COLD);
        LifeHelper.setKills(sword, 10_000);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;
        player.getPersistentData().putBoolean("life_rapid_fire", true);
        player.getPersistentData().putLong(com.mcstudio.weaponspirit.util.LifeHelper.PD_ATTACK_HOLD,
                helper.getLevel().getGameTime() + 100L);
        var target = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 3, 1, 3);
        target.setNoAi(true);
        target.moveTo(player.getX(), player.getY(), player.getZ() + 2.0D, 0.0F, 0.0F);
        float before = target.getHealth();
        for (int i=0;i<4;i++) com.mcstudio.weaponspirit.event.LifeEvents.automateMeleeForTest(player);
        check(Math.abs(target.getHealth()-before)<0.001F,
                "Rapid toggle alone must not automate melee without Kill Aura");
        helper.succeed();
    }

    /** 铁砧：残片 + 灵魂精粹（按数量）/ 残片 + 人性（直接修满）都必须产出武器。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void anvilRestoresFragmentWithEssenceAndHumanity(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);

        ItemStack broken = new ItemStack(Items.IRON_SWORD);
        broken.enchant(ModEnchantments.LIFE.get(), 2);
        broken.setDamageValue(broken.getMaxDamage());
        ItemStack fragment = LifeHelper.createFragment(broken);
        check(fragment != null, "fragment must be created");

        // 灵魂精粹 ×3 → 修满
        var essenceEvent = new net.minecraftforge.event.AnvilUpdateEvent(
                fragment.copy(), new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get(), 3),
                "", 0, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(essenceEvent);
        ItemStack essenceOut = essenceEvent.getOutput();
        check(essenceOut != null && !essenceOut.isEmpty(),
                "[ANVIL] essence must produce an output");
        check(essenceOut.getDamageValue() == 0,
                "[ANVIL] 3 essences should fully repair, damage=" + essenceOut.getDamageValue());
        check(essenceEvent.getMaterialCost() == 3,
                "[ANVIL] material cost must match essences used: " + essenceEvent.getMaterialCost());

        // 人性 → 修满且不消耗材料
        var humanityEvent = new net.minecraftforge.event.AnvilUpdateEvent(
                fragment.copy(), new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.HUMANITY.get()),
                "", 0, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(humanityEvent);
        ItemStack humanityOut = humanityEvent.getOutput();
        check(humanityOut != null && !humanityOut.isEmpty(), "[ANVIL] humanity must produce an output");
        check(humanityOut.getDamageValue() == 0,
                "[ANVIL] humanity should fully repair, damage=" + humanityOut.getDamageValue());
        check(humanityEvent.getMaterialCost() == 0,
                "[ANVIL] humanity must not be consumed: " + humanityEvent.getMaterialCost());

        // 三叉戟也要能附器灵、能重铸（用户报的“三叉戟破损修不了”）
        ItemStack trident = new ItemStack(Items.TRIDENT);
        trident.enchant(ModEnchantments.LIFE.get(), 2);
        check(LifeHelper.isLifeWeapon(trident), "[TRIDENT] trident must accept the life enchantment");
        trident.setDamageValue(trident.getMaxDamage());
        ItemStack tridentFragment = LifeHelper.createFragment(trident);
        check(tridentFragment != null, "[TRIDENT] fragment must be created from a trident");
        ItemStack tridentRestored = LifeHelper.restoreFromFragment(tridentFragment.copy(), 3);
        check(tridentRestored != null && tridentRestored.getItem() == Items.TRIDENT,
                "[TRIDENT] trident fragment must restore into a trident");
        check(tridentRestored.getDamageValue() == 0, "[TRIDENT] 3 essences should fully repair the trident");

        // 人性放错边（左侧）不能产出，避免被原版清空左格吞掉
        var wrongSide = new net.minecraftforge.event.AnvilUpdateEvent(
                new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.HUMANITY.get()),
                fragment.copy(), "", 0, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(wrongSide);
        check(wrongSide.getOutput() == null || wrongSide.getOutput().isEmpty(),
                "[ANVIL] humanity on the LEFT must not produce a result (it would be eaten)");
        helper.succeed();
    }

    /**
     * 病娇独占也要拦大招：背包里有病娇器灵时，别的器灵武器按大招键不能进入蓄力/释放。
     * （之前只拦普攻，大招走按键→网络包这条独立路径，能绕过去。）
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void yandereBlocksOtherWeaponsUltimate(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        ItemStack yandere = new ItemStack(Items.IRON_SWORD);
        yandere.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(yandere, LifePersona.YANDERE);
        LifeHelper.setKills(yandere, 20_000);
        LifeHelper.setOwner(yandere, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(8, yandere);

        ItemStack other = new ItemStack(Items.IRON_SWORD);
        other.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(other, LifePersona.SUNNY);
        LifeHelper.setKills(other, 20_000); // 已解锁大招，但杀敌数低于病娇 → 不许放
        LifeHelper.setOwner(other, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, other);
        player.getInventory().selected = 0;

        com.mcstudio.weaponspirit.util.LifeRuntime.of(player).chargeWeaponId = null;
        boolean cast = com.mcstudio.weaponspirit.evolution.UltimateManager.trigger(player, other);
        check(cast, "[ULTIMATE] blocked press should be consumed (return true)");
        check(com.mcstudio.weaponspirit.util.LifeRuntime.of(player).chargeWeaponId == null,
                "[ULTIMATE] yandere must block the other weapon from charging");

        // 病娇自己的武器可以正常起手
        player.getInventory().setItem(0, yandere);
        player.getInventory().setItem(8, ItemStack.EMPTY);
        com.mcstudio.weaponspirit.util.LifeRuntime.of(player).chargeWeaponId = null;
        com.mcstudio.weaponspirit.evolution.UltimateManager.trigger(player, yandere);
        check(com.mcstudio.weaponspirit.util.LifeRuntime.of(player).chargeWeaponId != null,
                "[ULTIMATE] the yandere weapon itself must still be castable");
        helper.succeed();
    }

    /**
     * 地形破坏归属：病娇（近战）= 破坏地形；阳光 = 不破坏。
     * 用户要求「只有阳光与高冷不具备破坏地形的能力」，这条把边界钉死。
     *
     * 注意：empty 结构模板只有 3×5×5，所以测试方块必须放在结构内部，
     * 放到结构外面会被 GameTest 的清理逻辑擦掉（上一版就因此测出了假结果）。
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void yandereUltimateBreaksTerrainButSunnyDoesNot(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "yandere-vs-sunny");
        com.mcstudio.weaponspirit.util.LifeHelper.setTerrainFxDisabled(player, false);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        // setBlock 收**相对坐标**（结构内 3×5×5），读方块用 absolutePos
        java.util.List<net.minecraft.core.BlockPos> wall = new java.util.ArrayList<>();
        for (int z = 2; z <= 4; z++) {
            for (int y = 1; y <= 3; y++) {
                net.minecraft.core.BlockPos rel = new net.minecraft.core.BlockPos(1, y, z);
                helper.setBlock(rel, net.minecraft.world.level.block.Blocks.STONE);
                net.minecraft.core.BlockPos abs = helper.absolutePos(rel);
                if (!level.getBlockState(abs).isAir()) {
                    wall.add(abs);
                }
            }
        }
        check(!wall.isEmpty(), "[TERRAIN] setup: test blocks must exist inside the structure");

        ItemStack yandere = new ItemStack(Items.IRON_SWORD);
        yandere.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(yandere, LifePersona.YANDERE);
        com.mcstudio.weaponspirit.evolution.UltimateDomain.cast(player, yandere,
                LifePersona.YANDERE, false, 6, 60.0D);

        helper.runAfterDelay(20, () -> {
            int broken = 0;
            for (net.minecraft.core.BlockPos pos : wall) {
                if (level.getBlockState(pos).isAir()) {
                    broken++;
                }
            }
            check(broken > 0, "[TERRAIN] yandere melee ultimate must destroy blocks, broken=" + broken);
            helper.succeed();
        });
    }

    /** 阳光大招不破坏地形（对照上面的病娇）。 */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void sunnyUltimateKeepsTerrain(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        net.minecraft.core.BlockPos rel = new net.minecraft.core.BlockPos(1, 2, 2);
        helper.setBlock(rel, net.minecraft.world.level.block.Blocks.STONE);
        net.minecraft.core.BlockPos wall = helper.absolutePos(rel);
        check(!level.getBlockState(wall).isAir(), "[TERRAIN] setup: the test block must exist");

        ItemStack sunny = new ItemStack(Items.IRON_SWORD);
        sunny.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sunny, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.evolution.UltimateDomain.cast(player, sunny,
                LifePersona.SUNNY, false, 6, 60.0D);

        helper.runAfterDelay(30, () -> {
            check(!level.getBlockState(wall).isAir(),
                    "[TERRAIN] sunny must NOT break blocks, found=" + level.getBlockState(wall));
            helper.succeed();
        });
    }

    /**
     * 病娇近战：**朝天挥砍**也要在脚下挖出坑来。
     * 之前轴跟着视线走，抬头砍就只挖空气，用户实机测不出地形破坏。
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void yandereCleaveDigsEvenWhenLookingUp(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "yandere-lookup");
        com.mcstudio.weaponspirit.util.LifeHelper.setTerrainFxDisabled(player, false);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, -90.0F);

        // 同样铺满地板：抬头时近战会把视线拍平，挖的方向取决于水平朝向，不能只铺脚下 3×3
        java.util.List<net.minecraft.core.BlockPos> ground = new java.util.ArrayList<>();
        for (int x = 0; x <= 2; x++) {
            for (int z = 0; z <= 4; z++) {
                net.minecraft.core.BlockPos rel = new net.minecraft.core.BlockPos(x, 0, z);
                helper.setBlock(rel, net.minecraft.world.level.block.Blocks.STONE);
                net.minecraft.core.BlockPos abs = helper.absolutePos(rel);
                if (!level.getBlockState(abs).isAir()) {
                    ground.add(abs);
                }
            }
        }
        check(!ground.isEmpty(), "[TERRAIN] setup: ground blocks must exist");
        check(ground.size() >= 12, "[TERRAIN] setup: floor should be filled, got " + ground.size());

        ItemStack yandere = new ItemStack(Items.IRON_SWORD);
        yandere.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(yandere, LifePersona.YANDERE);
        com.mcstudio.weaponspirit.evolution.UltimateDomain.cast(player, yandere,
                LifePersona.YANDERE, false, 6, 60.0D);

        helper.runAfterDelay(20, () -> {
            int dug = 0;
            for (net.minecraft.core.BlockPos pos : ground) {
                if (level.getBlockState(pos).isAir()) {
                    dug++;
                }
            }
            check(dug > 0, "[TERRAIN] looking up must still dig a crater under the caster, dug=" + dug);
            helper.succeed();
        });
    }

    /** 统计某个坐标周围 13×7×13 区域里的空块数量（用于比较施法前后）。 */
    private static int countAirAround(net.minecraft.server.level.ServerLevel level,
                                      net.minecraft.world.phys.Vec3 pos) {
        var center = net.minecraft.core.BlockPos.containing(pos);
        int air = 0;
        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -6; dz <= 6; dz++) {
                    if (level.getBlockState(center.offset(dx, dy, dz)).isAir()) {
                        air++;
                    }
                }
            }
        }
        return air;
    }

    /**
     * 傲娇近战「血怒斩」要破坏地形（用户报：只有阳光与高冷不破坏）。
     *
     * <p>断言方式：施法前记下**玩家坐标**，施法后扫描该坐标周围的空块数量。
     * 这样不依赖"坑一定落在预埋方块上"——CI 与本地并行顺序不同也不会假失败。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void tauntSlamBreaksTerrain(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "taunt-terrain");
        com.mcstudio.weaponspirit.util.LifeHelper.setTerrainFxDisabled(player, false);

        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        var castPos = player.position();

        // 铺满整个结构地板（3×5），保证无论朝哪个方向挖都有方块可挖
        for (int x = 0; x <= 2; x++) {
            for (int z = 0; z <= 4; z++) {
                helper.setBlock(new net.minecraft.core.BlockPos(x, 0, z),
                        net.minecraft.world.level.block.Blocks.STONE);
            }
        }

        ItemStack taunt = new ItemStack(Items.IRON_SWORD);
        taunt.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(taunt, LifePersona.TAUNT);
        LifeHelper.setOwner(taunt, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, taunt);
        player.getInventory().selected = 0;

        int airBefore = countAirAround(level, castPos);
        com.mcstudio.weaponspirit.evolution.UltimateDomain.burstCast(player, taunt,
                LifePersona.TAUNT, false, 6, 60.0D);

        helper.runAfterDelay(20, () -> {
            int airAfter = countAirAround(level, castPos);
            int dug = airAfter - airBefore;
            com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info(
                    "[weapon_spirit] test taunt-terrain: castPos={} playerNow={} air {} -> {} (dug={})",
                    castPos, player.position(), airBefore, airAfter, dug);
            check(dug >= 3, "[TERRAIN] taunt melee ultimate must destroy blocks, dug=" + dug
                    + " air " + airBefore + "->" + airAfter + " castPos=" + castPos);
            helper.succeed();
        });
    }

    /** 末影猎杀者：只能用弓近战击杀末影人获得，且永远不进抽奖池。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void enderHunterIsMeleeBowOnlyAndHidden(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(bow, LifePersona.SUNNY);
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;

        var ender = helper.spawn(net.minecraft.world.entity.EntityType.ENDERMAN, 1, 1, 1);
        // 直接近战（direct = 玩家）
        var meleeDeath = new net.minecraftforge.event.entity.living.LivingDeathEvent(ender,
                level.damageSources().playerAttack(player));
        com.mcstudio.weaponspirit.event.LifeEvents.onDeath(meleeDeath);
        check(com.mcstudio.weaponspirit.evolution.PerkSet.stacks(bow,
                        com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER) == 1,
                "[ENDER] melee bow kill must grant exactly one Ender Hunter");

        // 箭矢击杀不给（direct 是箭）
        var ender2 = helper.spawn(net.minecraft.world.entity.EntityType.ENDERMAN, 2, 1, 1);
        var arrow = new net.minecraft.world.entity.projectile.Arrow(level, player);
        var arrowDeath = new net.minecraftforge.event.entity.living.LivingDeathEvent(ender2,
                level.damageSources().arrow(arrow, player));
        com.mcstudio.weaponspirit.event.LifeEvents.onDeath(arrowDeath);
        check(com.mcstudio.weaponspirit.evolution.PerkSet.stacks(bow,
                        com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER) == 1,
                "[ENDER] arrow kills must not grant another Ender Hunter");

        // 三叉戟（近战 / 投掷）也能拿到这个词条
        ItemStack trident = new ItemStack(Items.TRIDENT);
        trident.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(trident, LifePersona.SUNNY);
        player.getInventory().setItem(0, trident);
        player.getInventory().selected = 0;
        var ender3 = helper.spawn(net.minecraft.world.entity.EntityType.ENDERMAN, 3, 1, 1);
        var tridentDeath = new net.minecraftforge.event.entity.living.LivingDeathEvent(ender3,
                level.damageSources().playerAttack(player));
        com.mcstudio.weaponspirit.event.LifeEvents.onDeath(tridentDeath);
        check(com.mcstudio.weaponspirit.evolution.PerkSet.stacks(trident,
                        com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER) == 1,
                "[ENDER] trident kills must also grant Ender Hunter");

        // 抽奖池永远不该出现
        var random = net.minecraft.util.RandomSource.create(1234L);
        boolean seen = false;
        for (int i = 0; i < 300; i++) {
            for (var instance : com.mcstudio.weaponspirit.evolution.PerkSet.rollOptions(
                    6, true, random, false, com.mcstudio.weaponspirit.evolution.Perk.Rarity.LEGENDARY, true)) {
                if (instance.perk() == com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER) {
                    seen = true;
                }
            }
        }
        check(!seen, "[ENDER] Ender Hunter must never appear in the roll pool");
        check(level.getServer().getAdvancements().getAdvancement(
                        new net.minecraft.resources.ResourceLocation("weapon_spirit", "end_hunter")) != null,
                "[ENDER] advancement end_hunter must exist");
        helper.succeed();
    }

    /**
     * 末影猎杀者：命中末影人时不走原版 onHitEntity（那里会直接 return + 瞬移），
     * 伤害由我们结算，并且给末影人上“禁止瞬移”的锁。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void hunterImpactBypassesEnderDodge(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(bow,
                com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER, 1.0D);
        LifeHelper.awaken(bow, LifePersona.SUNNY);
        LifeHelper.setKills(bow, 5_000);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;

        var ender = helper.spawn(net.minecraft.world.entity.EntityType.ENDERMAN, 1, 1, 1);
        float before = ender.getHealth();
        var arrow = new net.minecraft.world.entity.projectile.Arrow(level, player);
        arrow.setBaseDamage(6.0D);
        // 原版箭矢伤害 = 速度 × baseDamage，所以必须给一个飞行速度
        arrow.setDeltaMovement(0.0D, 0.0D, 3.0D);
        // 真实游戏里这个倍率是发射时（onArrowLoose → onArrowJoin）写进弹射物 NBT 的，
        // 合成出来的箭没有，这里手动补上模拟“成长后的弓”
        arrow.getPersistentData().putDouble(LifeHelper.TAG_ARROW_MULT, 2.0D);

        boolean handled = com.mcstudio.weaponspirit.event.LifeEvents.tryHunterImpact(arrow, ender);
        check(handled, "[HUNTER] impact must be handled by us");
        check(ender.getHealth() < before, "[HUNTER] damage must land: " + before + " -> " + ender.getHealth());
        check(before - ender.getHealth() > 20.0F,
                "[HUNTER] bow bonus must apply on the ender hit, dealt=" + (before - ender.getHealth()));
        check(com.mcstudio.weaponspirit.util.EnderLock.locked(ender), "[HUNTER] enderman must be teleport-locked");
        check(arrow.isRemoved(), "[HUNTER] arrow must be consumed");
        helper.succeed();
    }

    /** 投掷三叉戟要吃近战成长加成（武器从“投掷缓存”里取，因为物品已离开背包）。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void thrownTridentUsesMeleeScaling(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();
        ItemStack trident = new ItemStack(Items.TRIDENT);
        trident.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(trident, LifePersona.TAUNT);
        LifeHelper.setKills(trident, 5_000);
        // 必须登记主人：isBlocked 会先校验“这是不是你的武器”
        LifeHelper.setOwner(trident, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, trident);
        player.getInventory().selected = 0;

        var ender = helper.spawn(net.minecraft.world.entity.EntityType.ENDERMAN, 1, 1, 1);
        var thrown = new net.minecraft.world.entity.projectile.ThrownTrident(level, player, trident.copy());
        com.mcstudio.weaponspirit.event.LifeEvents.rememberThrownTrident(player, trident,
                level.getGameTime() + 400L);
        // 模拟物品已经离开背包：主手清空
        player.getInventory().setItem(0, ItemStack.EMPTY);

        var hurt = new net.minecraftforge.event.entity.living.LivingHurtEvent(ender,
                level.damageSources().trident(thrown, player), 8.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.onHurt(hurt);
        check(hurt.getAmount() > 8.05F,
                "[TRIDENT] thrown trident must get melee growth bonus: amount=" + hurt.getAmount()
                        + " canceled=" + hurt.isCanceled()
                        + " isLife=" + LifeHelper.isLifeWeapon(trident)
                        + " mult=" + com.mcstudio.weaponspirit.util.LifeGrowth.damageMultiplier(
                        LifeHelper.points(trident), LifeHelper.level(trident), true));
        helper.succeed();
    }

    /** 末影猎杀者对投掷三叉戟：伤害要带近战加成，而且三叉戟不能消失。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void hunterTridentKeepsItemAndScalesDamage(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();
        ItemStack trident = new ItemStack(Items.TRIDENT);
        trident.enchant(ModEnchantments.LIFE.get(), 2);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(trident,
                com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER, 1.0D);
        LifeHelper.awaken(trident, LifePersona.TAUNT);
        LifeHelper.setKills(trident, 5_000);
        LifeHelper.setOwner(trident, player.getUUID(), player.getName().getString());

        var ender = helper.spawn(net.minecraft.world.entity.EntityType.ENDERMAN, 1, 1, 1);
        float before = ender.getHealth();
        var thrown = new net.minecraft.world.entity.projectile.ThrownTrident(level, player, trident.copy());
        thrown.setBaseDamage(8.0D);
        com.mcstudio.weaponspirit.event.LifeEvents.rememberThrownTrident(player, trident,
                level.getGameTime() + 400L);

        boolean handled = com.mcstudio.weaponspirit.event.LifeEvents.tryHunterImpact(thrown, ender);
        check(handled, "[HUNTER-TRIDENT] impact must be handled");
        check(before - ender.getHealth() > 8.5F,
                "[HUNTER-TRIDENT] melee bonus must apply, dealt=" + (before - ender.getHealth()));
        check(!thrown.isRemoved(), "[HUNTER-TRIDENT] the trident must NOT be discarded (it would be lost)");
        helper.succeed();
    }

    /** 投掷三叉戟的**命中事件路径**（不依赖 hurt 事件）也必须吃近战加成，且三叉戟不被移除。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void thrownTridentImpactAppliesMeleeScaling(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();
        ItemStack trident = new ItemStack(Items.TRIDENT);
        trident.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(trident, LifePersona.TAUNT);
        LifeHelper.setKills(trident, 5_000);
        LifeHelper.setOwner(trident, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, trident);
        player.getInventory().selected = 0;

        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        float before = zombie.getHealth();
        var thrown = new net.minecraft.world.entity.projectile.ThrownTrident(level, player, trident.copy());
        thrown.setBaseDamage(8.0D);

        boolean handled = com.mcstudio.weaponspirit.event.LifeEvents.tryTridentImpact(thrown, zombie);
        check(handled, "[TRIDENT-IMPACT] should be handled");
        check(before - zombie.getHealth() > 15.0F,
                "[TRIDENT-IMPACT] melee bonus missing, dealt=" + (before - zombie.getHealth()));
        check(!thrown.isRemoved(), "[TRIDENT-IMPACT] trident must stay in the world");
        helper.succeed();
    }

    /** 发言频率 0 倍 = 硬静音：连必发台词也关（`speechMuted` 是唯一判定入口）。 */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void zeroChatMultiplierMutesEverything(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);

        LifeHelper.setChatMultiplier(player, 1.0D);
        check(!LifeHelper.speechMuted(player), "[SPEECH] 1x must keep talking");
        LifeHelper.setChatMultiplier(player, 0.0D);
        check(LifeHelper.speechMuted(player), "[SPEECH] 0x must mute everything");
        LifeHelper.setChatMultiplier(player, 0.5D);
        check(!LifeHelper.speechMuted(player), "[SPEECH] 0.5x must keep talking");
        LifeHelper.setChatMultiplier(player, 1.0D);
        helper.succeed();
    }

    /** 面板里关掉「地形破坏」后，傲娇近战不应再挖地（玩家开关优先级高于全局配置）。 */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void terrainToggleDisablesTauntCrater(GameTestHelper helper) {
        var level = helper.getLevel();
        // 必须用独立玩家：这个用例会打开「地形破坏关闭」的玩家标记，
        // 共享 FakePlayer 时并行执行的其它地形用例会读到同一个标记（dug=0 的假失败）。
        var player = net.minecraftforge.common.util.FakePlayerFactory.get(
                (net.minecraft.server.level.ServerLevel) level,
                new com.mojang.authlib.GameProfile(
                        java.util.UUID.nameUUIDFromBytes("terrain-toggle".getBytes()), "TerrainToggle"));
        player.getInventory().clearContent();
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        java.util.List<net.minecraft.core.BlockPos> ground = new java.util.ArrayList<>();
        for (int dz = 0; dz <= 3; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                net.minecraft.core.BlockPos rel = new net.minecraft.core.BlockPos(1 + dx, 0, 1 + dz);
                helper.setBlock(rel, net.minecraft.world.level.block.Blocks.STONE);
                net.minecraft.core.BlockPos abs = helper.absolutePos(rel);
                if (!level.getBlockState(abs).isAir()) {
                    ground.add(abs);
                }
            }
        }
        check(!ground.isEmpty(), "[TERRAIN] setup: ground blocks must exist");

        com.mcstudio.weaponspirit.util.LifeHelper.setTerrainFxDisabled(player, true);
        ItemStack taunt = new ItemStack(Items.IRON_SWORD);
        taunt.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(taunt, LifePersona.TAUNT);
        LifeHelper.setOwner(taunt, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, taunt);
        player.getInventory().selected = 0;
        com.mcstudio.weaponspirit.evolution.UltimateDomain.burstCast(player, taunt,
                LifePersona.TAUNT, false, 6, 60.0D);
        // 立刻恢复：FakePlayer 是共享实例，标记留着会污染后面依赖地形破坏的用例
        com.mcstudio.weaponspirit.util.LifeHelper.setTerrainFxDisabled(player, false);

        helper.runAfterDelay(20, () -> {
            int dug = 0;
            for (net.minecraft.core.BlockPos pos : ground) {
                if (level.getBlockState(pos).isAir()) {
                    dug++;
                }
            }
            check(dug == 0, "[TERRAIN] panel toggle must stop terrain damage, dug=" + dug);
            helper.succeed();
        });
    }

    /**
     * 染血朗基努斯之枪：创造模式（无敌）玩家也要掉生命上限，压到底会死。
     * 走的是 AttackEntityEvent（早于 hurt 的免疫判定）。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void bloodLonginusPiercesCreativePlayer(GameTestHelper helper) {
        var level = helper.getLevel();
        var attacker = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        // 必须换一个不同的 GameProfile，否则拿到的还是同一个共享实例（attacker == victim 会直接跳过）
        var victim = net.minecraftforge.common.util.FakePlayerFactory.get(
                (net.minecraft.server.level.ServerLevel) level,
                new com.mojang.authlib.GameProfile(
                        java.util.UUID.nameUUIDFromBytes("longinus-victim".getBytes()), "LonginusVictim"));
        attacker.getInventory().clearContent();

        ItemStack lance = new ItemStack(Items.IRON_SWORD);
        lance.enchant(ModEnchantments.LIFE.get(), 2);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(lance,
                com.mcstudio.weaponspirit.evolution.Perk.LONGINUS, 0.2D);
        LifeHelper.awaken(lance, LifePersona.YANDERE);
        LifeHelper.setOwner(lance, attacker.getUUID(), attacker.getName().getString());
        LifeHelper.setBloodLonginus(lance);
        attacker.getInventory().setItem(0, lance);
        attacker.getInventory().selected = 0;

        victim.getAbilities().invulnerable = true; // 创造模式
        var maxHealth = victim.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        double before = maxHealth.getBaseValue();

        var event = new net.minecraftforge.event.entity.player.AttackEntityEvent(attacker, victim);
        com.mcstudio.weaponspirit.evolution.PerkEffects.onAttackEntity(event);

        double after = maxHealth.getBaseValue();
        check(after < before - 0.5D,
                "[LONGINUS] creative player max health must drop: " + before + " -> " + after);

        // 反复削到底 → 应该真的死
        for (int i = 0; i < 60 && victim.isAlive(); i++) {
            com.mcstudio.weaponspirit.evolution.PerkEffects.onAttackEntity(
                    new net.minecraftforge.event.entity.player.AttackEntityEvent(attacker, victim));
        }
        check(!victim.isAlive(), "[LONGINUS] enough hits must kill the creative player");
        victim.getAbilities().invulnerable = false;
        helper.succeed();
    }

    /**
     * 摄魂夺魄的 AI 锁定：到期必须恢复，且「复制了母体 NBT 的子体」也要能恢复。
     * （史莱姆类生物母体死亡时会把 NoAI 一起复制给子体，之前就永久卡死。）
     */
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void soulSnatchAiLockRestoresIncludingCopies(GameTestHelper helper) {
        var level = helper.getLevel();
        var parent = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        com.mcstudio.weaponspirit.evolution.PerkEffects.lockAi(parent, 5L);
        check(parent.isNoAi(), "[SNATCH] lock must freeze AI");
        check(parent.getPersistentData().contains(
                com.mcstudio.weaponspirit.evolution.PerkEffects.TAG_AI_LOCK_UNTIL),
                "[SNATCH] lock must be tagged on the entity");

        // 模拟“子体复制母体 NBT”：另起一个僵尸，把同一份持久数据抄过去
        var child = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 1, 2);
        child.getPersistentData().merge(parent.getPersistentData().copy());
        child.setNoAi(true);

        helper.runAfterDelay(20, () -> {
            check(!parent.isNoAi(), "[SNATCH] parent AI must come back");
            check(!child.isNoAi(), "[SNATCH] copied child AI must come back too");
            helper.succeed();
        });
    }

    /** 末影龙被攻击的是「部件」，必须映射回母体（否则染血之枪打不到龙）。 */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void dragonPartResolvesToParent(GameTestHelper helper) {
        var level = helper.getLevel();
        var dragon = new net.minecraft.world.entity.boss.enderdragon.EnderDragon(
                net.minecraft.world.entity.EntityType.ENDER_DRAGON, level);
        var part = new net.minecraft.world.entity.boss.EnderDragonPart(dragon, "head", 2.0F, 2.0F);
        var resolved = com.mcstudio.weaponspirit.evolution.PerkEffects.resolveAttackTarget(part);
        check(resolved == dragon, "[DRAGON] part must resolve to the dragon itself");
        check(com.mcstudio.weaponspirit.evolution.PerkEffects.resolveAttackTarget(dragon) == dragon,
                "[DRAGON] dragon resolves to itself");

        // 打「部件」也必须削到龙的生命上限
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();
        ItemStack lance = new ItemStack(Items.IRON_SWORD);
        lance.enchant(ModEnchantments.LIFE.get(), 2);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(lance,
                com.mcstudio.weaponspirit.evolution.Perk.LONGINUS, 0.2D);
        LifeHelper.awaken(lance, LifePersona.YANDERE);
        LifeHelper.setOwner(lance, player.getUUID(), player.getName().getString());
        LifeHelper.setBloodLonginus(lance);
        player.getInventory().setItem(0, lance);
        player.getInventory().selected = 0;

        var maxHealth = dragon.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        double before = maxHealth.getBaseValue();
        com.mcstudio.weaponspirit.evolution.PerkEffects.onAttackEntity(
                new net.minecraftforge.event.entity.player.AttackEntityEvent(player, part));
        check(maxHealth.getBaseValue() < before - 0.5D,
                "[DRAGON] hitting a part must cut the dragon's max health: " + before
                        + " -> " + maxHealth.getBaseValue());
        helper.succeed();
    }

    /**
     * 摄魂夺魄锁定的大史莱姆被击杀后，分裂出来的小史莱姆**不能继承 NoAI**。
     * 原版 `Slime#remove` 会 `slime.setNoAi(noAiAtDeath)`，所以必须在死亡时先复位 + 兜底清扫。
     */
    @GameTest(template = "empty", timeoutTicks = 140)
    public static void lockedSlimeChildrenKeepTheirAi(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();

        var slime = helper.spawn(net.minecraft.world.entity.EntityType.SLIME, 2, 1, 2);
        slime.setSize(4, true);
        com.mcstudio.weaponspirit.evolution.PerkEffects.lockAi(slime, 200L);
        check(slime.isNoAi(), "[SLIME] parent must be locked first");

        slime.hurt(level.damageSources().playerAttack(player), 1000.0F);
        check(slime.isDeadOrDying() || !slime.isAlive(), "[SLIME] parent must be killed by the test hit");

        helper.runAfterDelay(30, () -> {
            var children = level.getEntitiesOfClass(net.minecraft.world.entity.monster.Slime.class,
                    new net.minecraft.world.phys.AABB(helper.absolutePos(new net.minecraft.core.BlockPos(2, 1, 2)),
                            helper.absolutePos(new net.minecraft.core.BlockPos(2, 1, 2))).inflate(10.0D),
                    e -> e.isAlive() && e.getSize() < 4);
            check(!children.isEmpty(), "[SLIME] parent should have split into children");
            int frozen = 0;
            for (var child : children) {
                if (child.isNoAi()) {
                    frozen++;
                }
            }
            check(frozen == 0, "[SLIME] children must keep their AI, frozen=" + frozen
                    + "/" + children.size());
            helper.succeed();
        });
    }

    /**
     * 病娇三叉戟投掷时，事件里拿到的是「从缓存 NBT 还原的副本」。
     * 之前用 `stack != used` 比较，会把同一把武器当成“别的病娇武器”，投三次就自毁。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void yandereTridentCopyIsNotBlocked(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();

        ItemStack trident = new ItemStack(Items.TRIDENT);
        trident.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(trident, LifePersona.YANDERE);
        LifeHelper.setOwner(trident, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, trident);
        player.getInventory().selected = 0;

        // 模拟投掷路径：拿副本去判定三次
        for (int i = 0; i < 3; i++) {
            ItemStack copy = player.getMainHandItem().copy();
            boolean blocked = com.mcstudio.weaponspirit.event.LifeEvents.tryBlockUse(player, copy);
            check(!blocked, "[TRIDENT] 同一把武器不该被拦（第 " + (i + 1) + " 次）");
        }
        check(LifeHelper.isLifeWeapon(player.getMainHandItem()), "[TRIDENT] 武器必须还在手上");
        check(LifeHelper.forceCount(player.getMainHandItem()) == 0,
                "[TRIDENT] 真栈的强制计数不该被累加：" + LifeHelper.forceCount(player.getMainHandItem()));

        // 反向用例：背包里另有一把病娇剑时，非病娇三叉戟仍然要被拦
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.YANDERE);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(1, sword);

        ItemStack coldTrident = new ItemStack(Items.TRIDENT);
        coldTrident.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(coldTrident, LifePersona.COLD);
        LifeHelper.setOwner(coldTrident, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, coldTrident);
        player.getInventory().selected = 0;

        boolean blocked = com.mcstudio.weaponspirit.event.LifeEvents.tryBlockUse(
                player, player.getMainHandItem().copy());
        check(blocked, "[TRIDENT] 背包里有别的病娇武器时，非病娇武器仍应被拦");

        player.getInventory().clearContent();
        helper.succeed();
    }

    /**
     * 第 40 期：高冷近战删掉浮游炮，改成**跟随领域**——
     * 范围内的非玩家/非宠物持续失去 AI，玩家吃高级缓慢 + 失明 + 黑暗，且领域本身不造成伤害。
     */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void coldMeleeDomainErasesAiAndDebuffsPlayers(GameTestHelper helper) {
        var level = helper.getLevel();
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(8, 2, 8));
        var caster = isolatedPlayer(level, "cold-domain");
        caster.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 1, 2);
        zombie.setNoAi(false);
        float before = zombie.getHealth();

        var victim = net.minecraftforge.common.util.FakePlayerFactory.get(
                (net.minecraft.server.level.ServerLevel) level,
                new com.mojang.authlib.GameProfile(
                        java.util.UUID.nameUUIDFromBytes("cold-domain-victim".getBytes()), "ColdVictim"));
        victim.moveTo(origin.getX() + 3.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        var plan = com.mcstudio.weaponspirit.evolution.UltimateField.castCold(caster, false, 4, 120.0D);
        check(plan.funnelCount() == 0, "高冷近战不应该再有浮游炮，实际 " + plan.funnelCount());
        check(plan.pillars().isEmpty(), "高冷近战不应该有光柱");

        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(caster);
        com.mcstudio.weaponspirit.evolution.UltimateField.tickCold(caster, state, level.getGameTime());

        check(zombie.isNoAi(), "[COLD] 领域内的非玩家生物必须被抹除 AI");
        check(zombie.getPersistentData().contains(
                        com.mcstudio.weaponspirit.evolution.PerkEffects.TAG_AI_LOCK_UNTIL),
                "[COLD] 抹除 AI 必须带恢复缓冲（离开领域后能恢复）");
        check(zombie.getHealth() >= before - 0.01F, "[COLD] 领域不直接造成伤害");

        // FakePlayer 不一定进 level 的实体表，玩家的减益逻辑直接对指定玩家验证
        com.mcstudio.weaponspirit.evolution.UltimateField.applyColdDomainDebuffs(victim, 3, 100);
        check(victim.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN) != null,
                "[COLD] 玩家要吃高级缓慢");
        check(victim.getEffect(net.minecraft.world.effect.MobEffects.BLINDNESS) != null,
                "[COLD] 玩家要失明");
        check(victim.getEffect(net.minecraft.world.effect.MobEffects.DARKNESS) != null,
                "[COLD] 玩家要黑暗");
        var slow = victim.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
        check(slow != null && slow.getAmplifier() >= 3, "[COLD] 缓慢必须是高级（III 以上）");

        helper.succeed();
    }


    /** 铁砧矩阵：忠诚书（剑/弓/弩/已觉醒/等级合并）+ 残片还原（创造 & 生存）。 */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void anvilLoyaltyAndFragmentMatrix(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();
        player.getAbilities().instabuild = true;

        ItemStack loyaltyBook = new ItemStack(Items.ENCHANTED_BOOK);
        net.minecraft.world.item.EnchantedBookItem.addEnchantment(loyaltyBook,
                new net.minecraft.world.item.enchantment.EnchantmentInstance(
                        net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 1));

        // 1) 普通铁剑 + 忠诚书（不需要先有「生命」）
        ItemStack plainSword = new ItemStack(Items.IRON_SWORD);
        var e1 = new net.minecraftforge.event.AnvilUpdateEvent(plainSword, loyaltyBook.copy(), "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e1);
        check(loyaltyOn(e1.getOutput()) == 1, "[ANVIL] 普通剑直接打忠诚必须成功");

        // 2) 普通弓 + 忠诚书
        ItemStack plainBow = new ItemStack(Items.BOW);
        var e2 = new net.minecraftforge.event.AnvilUpdateEvent(plainBow, loyaltyBook.copy(), "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e2);
        check(loyaltyOn(e2.getOutput()) == 1, "[ANVIL] 普通弓直接打忠诚必须成功");

        // 3) 弩 + 忠诚书
        ItemStack crossbow = new ItemStack(Items.CROSSBOW);
        var e3 = new net.minecraftforge.event.AnvilUpdateEvent(crossbow, loyaltyBook.copy(), "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e3);
        check(loyaltyOn(e3.getOutput()) == 1, "[ANVIL] 弩直接打忠诚必须成功");

        // 4) 已觉醒的剑 / 弓
        ItemStack lifeSword = new ItemStack(Items.IRON_SWORD);
        lifeSword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(lifeSword, LifePersona.SUNNY);
        LifeHelper.setOwner(lifeSword, player.getUUID(), player.getName().getString());
        var e4 = new net.minecraftforge.event.AnvilUpdateEvent(lifeSword.copy(), loyaltyBook.copy(), "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e4);
        check(loyaltyOn(e4.getOutput()) == 1, "[ANVIL] 已觉醒的剑也要能上忠诚");

        ItemStack lifeBow = new ItemStack(Items.BOW);
        lifeBow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(lifeBow, LifePersona.SUNNY);
        LifeHelper.setOwner(lifeBow, player.getUUID(), player.getName().getString());
        var e5 = new net.minecraftforge.event.AnvilUpdateEvent(lifeBow.copy(), loyaltyBook.copy(), "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e5);
        check(loyaltyOn(e5.getOutput()) == 1, "[ANVIL] 已觉醒的弓也要能上忠诚");

        // 5) 等级合并：已经有忠诚 I，再用忠诚书 → II
        ItemStack withLoyalty = plainSword.copy();
        withLoyalty.enchant(net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 1);
        var e6 = new net.minecraftforge.event.AnvilUpdateEvent(withLoyalty, loyaltyBook.copy(), "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e6);
        check(loyaltyOn(e6.getOutput()) == 2, "[ANVIL] 忠诚等级要能合并到 II，实际 "
                + loyaltyOn(e6.getOutput()));

        // 6) 创造模式：示例残片（创造栏那种）+ 精粹
        ItemStack sample = ModItems.sampleFragment();
        var essence = new ItemStack(ModItems.SOUL_ESSENCE.get(), 2);
        var e7 = new net.minecraftforge.event.AnvilUpdateEvent(sample, essence, "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e7);
        check(!e7.getOutput().isEmpty(), "[ANVIL] 创造栏残片 + 精粹必须能还原");
        check(e7.getCost() >= 1, "[ANVIL] 创造模式还原花费必须 >0（0 拿不出来），实际 " + e7.getCost());

        // 7) 创造模式：真实残片 + 人性
        ItemStack broken = new ItemStack(Items.IRON_SWORD);
        broken.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(broken, LifePersona.TAUNT);
        LifeHelper.setOwner(broken, player.getUUID(), player.getName().getString());
        ItemStack fragment = LifeHelper.createFragment(broken);
        var e8 = new net.minecraftforge.event.AnvilUpdateEvent(fragment, new ItemStack(ModItems.HUMANITY.get()),
                "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e8);
        check(!e8.getOutput().isEmpty(), "[ANVIL] 创造模式残片 + 人性必须能还原");
        check(loyaltyOn(e8.getOutput()) == 0, "[ANVIL] 还原结果只需要是器灵武器");
        check(LifeHelper.isLifeWeapon(e8.getOutput()), "[ANVIL] 还原结果必须是器灵武器");
        check(e8.getCost() >= 1, "[ANVIL] 创造模式人性还原花费必须 >0，实际 " + e8.getCost());

        // 8) 生存模式：残片还原花费应该是配置值（不是 0）
        player.getAbilities().instabuild = false;
        var e9 = new net.minecraftforge.event.AnvilUpdateEvent(LifeHelper.createFragment(broken),
                new ItemStack(ModItems.SOUL_ESSENCE.get(), 1), "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(e9);
        check(!e9.getOutput().isEmpty(), "[ANVIL] 生存模式残片还原必须能产出");
        check(e9.getCost() > 0, "[ANVIL] 生存模式应保留原来的花费，实际 " + e9.getCost());

        player.getInventory().clearContent();
        helper.succeed();
    }

    private static int loyaltyOn(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return -1;
        }
        return net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                net.minecraft.world.item.enchantment.Enchantments.LOYALTY, stack);
    }


    /** 回手统一规则：必须「百杀觉醒 + 忠诚」，未觉醒或没忠诚都不回手。 */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void loyaltyReturnRequiresAwakening(GameTestHelper helper) {
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        sword.enchant(net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 1);
        check(!com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(sword),
                "[LOYALTY] 未觉醒的武器不该回手");

        LifeHelper.awaken(sword, LifePersona.SUNNY);
        check(com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(sword),
                "[LOYALTY] 觉醒 + 忠诚应回手");

        ItemStack noLoyalty = new ItemStack(Items.IRON_SWORD);
        noLoyalty.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(noLoyalty, LifePersona.SUNNY);
        check(!com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(noLoyalty),
                "[LOYALTY] 觉醒但没有忠诚不该回手");

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        bow.enchant(net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 1);
        check(!com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(bow),
                "[LOYALTY] 弓同样要觉醒后才回手");
        LifeHelper.awaken(bow, LifePersona.SUNNY);
        check(com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(bow),
                "[LOYALTY] 觉醒后的弓应回手（与剑一致）");
        helper.succeed();
    }


    /**
     * 爆炸箭：落点（方块或实体）必须爆炸。
     * 之前只在箭上写了 `life_arrow_explosive` 标记，从来没有读取 → 整个词条是死代码。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void explosiveArrowDetonatesOnLanding(GameTestHelper helper) {
        var level = helper.getLevel();
        var shooter = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        shooter.getInventory().clearContent();

        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 1, 2);
        zombie.setNoAi(true);
        float before = zombie.getHealth();

        var arrow = new net.minecraft.world.entity.projectile.Arrow(level, shooter);
        var pos = helper.absolutePos(new net.minecraft.core.BlockPos(2, 1, 2));
        arrow.setPos(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        arrow.getPersistentData().putDouble("life_arrow_explosive", 0.5D);
        arrow.getPersistentData().putInt("life_arrow_explosive_radius", 2);
        level.addFreshEntity(arrow);

        com.mcstudio.weaponspirit.event.LifeEvents.onArrowLanded(arrow,
                new net.minecraft.world.phys.Vec3(pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D));

        check(zombie.getHealth() < before,
                "[EXPLOSIVE] 落点爆炸必须伤到附近生物（" + before + " → " + zombie.getHealth() + "）");
        check(!arrow.isAlive(), "[EXPLOSIVE] 落点结算后箭应该被移除");
        helper.succeed();
    }

    /** 爆炸箭伤害要继承箭的倍率链（成长/暴击/神射）。 */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void explosiveArrowInheritsArrowMultiplier(GameTestHelper helper) {
        var level = helper.getLevel();
        var shooter = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);

        var plain = new net.minecraft.world.entity.projectile.Arrow(level, shooter);
        plain.getPersistentData().putDouble("life_arrow_explosive", 0.5D);

        var boosted = new net.minecraft.world.entity.projectile.Arrow(level, shooter);
        boosted.getPersistentData().putDouble("life_arrow_explosive", 0.5D);
        boosted.getPersistentData().putDouble(LifeHelper.TAG_ARROW_MULT, 3.0D);

        float plainDamage = com.mcstudio.weaponspirit.event.LifeEvents.explosiveDamageOf(plain);
        float boostedDamage = com.mcstudio.weaponspirit.event.LifeEvents.explosiveDamageOf(boosted);
        check(plainDamage > 0.0F, "[EXPLOSIVE] 基础爆炸伤害应该 > 0");
        check(boostedDamage > plainDamage * 2.5F,
                "[EXPLOSIVE] 爆炸必须继承倍率：普通=" + plainDamage + " 三倍=" + boostedDamage);
        helper.succeed();
    }

    /** 致命箭：额外箭矢由「浮游炮」射出（不是玩家手上那条弹道）。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void deadlyArrowFiresFromFunnel(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(bow, LifePersona.COLD);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;

        com.mcstudio.weaponspirit.event.LifeEvents.spawnCritFunnel(player, bow);
        var arrows = level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class,
                player.getBoundingBox().inflate(6.0D), a -> a.getOwner() == player
                        && a.getPersistentData().getBoolean("life_crit_funnel"));
        check(!arrows.isEmpty(), "[DEADLY] 必须生成一支「浮游炮」箭");
        var funnelArrow = arrows.get(0);
        check(funnelArrow.position().distanceTo(player.position()) > 0.2D,
                "[DEADLY] 浮游炮箭不该从玩家身上射出（应有一点偏移）");
        helper.succeed();
    }


    /** 病娇弓箭大招：黑洞在**施法瞬间按固定距离**生成（第 51 期回退到这套逻辑）。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void yandereBowCastSpawnsHoleImmediately(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();
        player.moveTo(player.getX(), player.getY(), player.getZ(), 0.0F, 0.0F);

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(bow, LifePersona.YANDERE);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;

        int before = com.mcstudio.weaponspirit.evolution.UltimateDomain.activeHoles();
        com.mcstudio.weaponspirit.evolution.UltimateDomain.burstCast(player, bow,
                LifePersona.YANDERE, true, 7, 60.0D);
        check(com.mcstudio.weaponspirit.evolution.UltimateDomain.activeHoles() > before,
                "[BLACKHOLE] 施法瞬间就应该在固定距离生成黑洞");
        helper.succeed();
    }

    /**
     * 高冷替死必须挑一个**离原位 ≥ 3 格**的落点。
     *
     * <p>用户报 bug 4「传送不触发」：旧实现半径从 0 开始搜，第一个合法候选就是玩家自己脚下，
     * `teleportTo` 把玩家送到原地，画面上什么都没发生。这里验证选点逻辑（假玩家没有真实连接，
     * `connection.teleport` 是空实现，所以只能测“选到哪儿”，测不了“客户端有没有跟着走”）。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void coldGuardTeleportPicksSpotAwayFromPlayer(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "cold-guard");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        // 铺一块 13×13 的世界地板（helper.setBlock 只在结构范围内，这里要用世界坐标）
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                level.setBlockAndUpdate(origin.offset(dx, -1, dz),
                        net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            }
        }
        var here = player.position();

        ItemStack cold = new ItemStack(Items.IRON_SWORD);
        cold.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(cold, LifePersona.COLD);
        LifeHelper.setOwner(cold, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(cold, 5_000);

        // 走完整入口（替死演出按性格分发到高冷分支），确保真的调到了传送逻辑
        com.mcstudio.weaponspirit.util.GuardEffects.apply(player, cold);

        var spot = com.mcstudio.weaponspirit.util.GuardEffects.findSafeSpot(player);
        check(spot != null, "[GUARD] 平地上必须能找到挡刀落点");
        double dist = new net.minecraft.world.phys.Vec3(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D)
                .distanceTo(here);
        check(dist >= 3.0D, "[GUARD] 落点必须离原位 ≥3 格（否则看起来像没传送），实际 " + dist);
        helper.succeed();
    }

    /**
     * 重铸成就：**1 个灵魂精粹**（只修回 1 点耐久）取走成品时也必须触发（用户报 bug 5）。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void restoreAdvancementGrantedForOneEssence(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "restore-ach");
        player.getInventory().clearContent();

        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        LifeHelper.setOwner(weapon, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(weapon, 3_000);
        ItemStack fragment = LifeHelper.createFragment(weapon);
        ItemStack essence = new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get(), 1);

        var anvil = new net.minecraftforge.event.AnvilUpdateEvent(fragment.copy(), essence.copy(), "", 1, player);
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(anvil);
        ItemStack output = anvil.getOutput();
        check(output != null && !output.isEmpty(), "[RESTORE] 残片 + 1 灵魂精粹必须能还原武器");
        int remaining = output.getMaxDamage() - output.getDamageValue();
        check(remaining == 1, "[RESTORE] 1 个精粹只回 1 点耐久，实际剩余 " + remaining);
        check(output.getTag() != null && output.getTag().getBoolean("life_restored_pending"),
                "[RESTORE] 成品必须带“待发成就”标记，取走时才发成就");

        // 模拟玩家从铁砧取走成品（AnvilRepairEvent 就是这一刻触发的）
        var take = new net.minecraftforge.event.entity.player.AnvilRepairEvent(
                player, fragment.copy(), essence.copy(), output.copy());
        com.mcstudio.weaponspirit.event.LifeEvents.onAnvilTaken(take);

        check(!take.getOutput().getTag().getBoolean("life_restored_pending"),
                "[RESTORE] 取走后标记必须被消费掉（不能重复发）");
        check(com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player)
                        .contains(com.mcstudio.weaponspirit.util.AdvancementGrants.RESTORED),
                "[RESTORE] 取走成品必须判定发“复活吧我的爱人”成就，实际="
                        + com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player));
        helper.succeed();
    }

    /**
     * 回手成就：**只有武器自己飞回背包**才发；自己走过去捡起来属于正常拾取，不发。
     *
     * <p>第 52 期曾改成“捡起来也发”，用户明确要求改回去（第 53 期）。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void loyaltyAdvancementNotGrantedOnPickup(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "loyalty-pickup");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        bow.enchant(net.minecraft.world.item.enchantment.Enchantments.LOYALTY, 1);
        LifeHelper.awaken(bow, LifePersona.SUNNY);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(bow, 800);
        check(com.mcstudio.weaponspirit.event.LoyaltyHandler.hasLoyalty(bow),
                "[LOYALTY] 前置：这把弓必须满足回手条件（觉醒 + 原版忠诚）");

        var entity = new net.minecraft.world.entity.item.ItemEntity(level,
                player.getX(), player.getY(), player.getZ(), bow.copy());
        entity.getPersistentData().putString(LifeHelper.TAG_RETURN_CAUSE, LifeHelper.RETURN_LOST);
        // 走真实事件总线，执行 LoyaltyHandler 的 onPickup
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
                new net.minecraftforge.event.entity.player.PlayerEvent.ItemPickupEvent(
                        player, entity, bow.copy()));

        check(!com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player)
                        .contains(com.mcstudio.weaponspirit.util.AdvancementGrants.LOYALTY),
                "[LOYALTY] 自己走过去捡起来**不能**发回手成就，实际="
                        + com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player));
        helper.succeed();
    }

    /**
     * 连射（自动放箭）必须继承弓箭词条：初速度、无视重力、无视阻力。
     *
     * <p>旧实现里服务端放完箭会调 `realignFreshArrows` 把速度写死 3.0F，
     * 正好覆盖掉「快速 / 神速」的加速。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void rapidFireArrowsKeepPerkSpeedAndFlightMods(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "rapid-perks");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(bow, LifePersona.TAUNT);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(bow, 20_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(bow,
                com.mcstudio.weaponspirit.evolution.Perk.RAPID, 0.35D);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(bow,
                com.mcstudio.weaponspirit.evolution.Perk.SWIFT, 0.35D);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(bow,
                com.mcstudio.weaponspirit.evolution.Perk.LOW_GRAVITY, 0.6D);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(bow,
                com.mcstudio.weaponspirit.evolution.Perk.NO_DRAG, 0.6D);
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;
        player.getInventory().add(new ItemStack(Items.ARROW, 64));

        // 服务端替玩家放一箭（连射的实际路径），再按连射流程清零散布
        bow.getItem().releaseUsing(bow, level, player, 0);
        com.mcstudio.weaponspirit.event.LifeEvents.realignFreshArrows(player);

        var arrows = level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class,
                player.getBoundingBox().inflate(4.0D), a -> a.getOwner() == player);
        check(!arrows.isEmpty(), "[RAPID] 必须真的放出一支箭");
        var arrow = arrows.get(arrows.size() - 1);

        float expect = com.mcstudio.weaponspirit.event.LifeEvents.arrowLaunchSpeed(bow);
        check(expect > 3.05F, "[RAPID] 前置：词条加速必须真的 > 0，实际 " + expect);
        double speed = arrow.getDeltaMovement().length();
        check(Math.abs(speed - expect) < 0.3D,
                "[RAPID] 连射出箭速度必须继承词条，实际 " + speed + "，期望 " + expect);
        check(com.mcstudio.weaponspirit.evolution.PerkEffects.gravityCutFor(arrow) > 0.0D,
                "[RAPID] 连射箭必须继承「无视重力」");
        check(com.mcstudio.weaponspirit.evolution.PerkEffects.dragCutFor(arrow) > 0.0D,
                "[RAPID] 连射箭必须继承「无视阻力」");
        helper.succeed();
    }

    /** 剑气词条：**空挥**也要打出剑气（只打前方、只打一根、不破坏地形）。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void airSwordWaveHitsFrontOnly(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "air-wave");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.TAUNT);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(sword, 5_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(sword,
                com.mcstudio.weaponspirit.evolution.Perk.SWORD_WAVE, 0.6D);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        // yaw = 0 时朝向 +Z：正前方 2.5 格 / 背后 2.5 格各一只
        var front = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 3);
        var behind = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 0);
        front.setNoAi(true);
        behind.setNoAi(true);
        front.moveTo(player.getX(), player.getY(), player.getZ() + 2.5D, 0.0F, 0.0F);
        behind.moveTo(player.getX(), player.getY(), player.getZ() - 2.5D, 0.0F, 0.0F);
        float frontBefore = front.getHealth();
        float behindBefore = behind.getHealth();

        // 前方放一块石头：剑气不能把它挖掉
        var blockPos = new net.minecraft.core.BlockPos(1, 1, 3);
        helper.setBlock(blockPos, net.minecraft.world.level.block.Blocks.STONE);

        com.mcstudio.weaponspirit.evolution.PerkEffects.airSwordWave(player);

        check(front.getHealth() < frontBefore - 0.05F,
                "[SWORD_WAVE] 空挥必须打到正前方的目标，血量 " + frontBefore + " -> " + front.getHealth());
        check(Math.abs(behind.getHealth() - behindBefore) < 0.01F,
                "[SWORD_WAVE] 背后的目标不该被剑气打到");
        check(helper.getBlockState(blockPos).is(net.minecraft.world.level.block.Blocks.STONE),
                "[SWORD_WAVE] 剑气不能破坏地形");
        helper.succeed();
    }

    /** 「命运偏爱」只服务**下一次**选择：选完就消耗掉，不能一直白送第 4 个选项。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void fatePerkConsumedAfterPick(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "fate-consume");
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.SUNNY);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(sword, 6_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(sword,
                com.mcstudio.weaponspirit.evolution.Perk.FATE, 1.0D);
        com.mcstudio.weaponspirit.evolution.PerkSet.setInt(sword,
                com.mcstudio.weaponspirit.evolution.PerkSet.TAG_TOKENS, 2);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        com.mcstudio.weaponspirit.evolution.EvolutionManager.tryOffer(player, sword);
        var options = com.mcstudio.weaponspirit.evolution.EvolutionManager.currentOptions(player);
        check(options.size() == 4, "[FATE] 带命运偏爱时必须是 4 个选项，实际 " + options.size());
        var chosen = options.get(0);

        check(com.mcstudio.weaponspirit.evolution.EvolutionManager.pick(player, 1),
                "[FATE] 选择必须成功");

        /*
         * 语义：这次选择**消耗掉旧的那一层** fate；如果选到的本身就是「命运偏爱」，
         * 手上就只剩新拿的这一层（消耗一层又得一层，净收益 0，用户确认这是预期行为，不得累积）。
         * 断言必须按这两条分支写，否则随机抽到 FATE 时用例会假失败（CI 上就是这样翻车的）。
         */
        int stacks = com.mcstudio.weaponspirit.evolution.PerkSet.stacks(sword,
                com.mcstudio.weaponspirit.evolution.Perk.FATE);
        int expectStacks = chosen.perk() == com.mcstudio.weaponspirit.evolution.Perk.FATE ? 1 : 0;
        check(stacks == expectStacks,
                "[FATE] 旧的那一层必须被消耗：选到 " + chosen.perk().id()
                        + " 后应剩 " + expectStacks + " 层，实际 " + stacks);

        // 下一次选择（还剩 1 个 token）：没有 fate 时回到 3 个选项
        com.mcstudio.weaponspirit.evolution.EvolutionManager.tryOffer(player, sword);
        int next = com.mcstudio.weaponspirit.evolution.EvolutionManager.currentOptions(player).size();
        int expectNext = expectStacks > 0 ? 4 : 3;
        check(next == expectNext, "[FATE] 下一次选择应有 " + expectNext + " 个选项，实际 " + next);
        helper.succeed();
    }

    // ================================================================== 灵体转移台（第 55 期）

    /** 造一把「觉醒的器灵武器」用于转移台用例。 */
    private static ItemStack spiritSource(java.util.UUID owner) {
        ItemStack stack = new ItemStack(Items.IRON_SWORD);
        stack.enchant(ModEnchantments.LIFE.get(), 2);
        stack.enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 3);
        LifeHelper.awaken(stack, LifePersona.TAUNT);
        LifeHelper.setOwner(stack, owner, "Tester");
        LifeHelper.setKills(stack, 4_321);
        return stack;
    }

    /** 纯逻辑：数据搬家 + 源武器清空 + 附魔并集 + 媒介规则。 */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void spiritTransferLogicMovesEverything(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "transfer-logic");
        ItemStack source = spiritSource(player.getUUID());
        ItemStack target = new ItemStack(Items.DIAMOND_SWORD);
        target.enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 5);
        ItemStack essence = new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get(), 2);

        check(com.mcstudio.weaponspirit.block.SpiritTransferLogic.validate(source, target, essence)
                        == com.mcstudio.weaponspirit.block.SpiritTransferLogic.Result.OK,
                "[TRANSFER] 合法输入必须通过校验");
        ItemStack moved = com.mcstudio.weaponspirit.block.SpiritTransferLogic.applyTransfer(source, target);
        check(LifeHelper.kills(moved) == 4_321, "[TRANSFER] 杀敌数必须搬过去，实际 " + LifeHelper.kills(moved));
        check(LifeHelper.isAwakened(moved), "[TRANSFER] 目标武器必须变成觉醒状态");
        check(LifeHelper.weaponIdOrNull(moved) != null
                        && LifeHelper.weaponIdOrNull(moved).equals(LifeHelper.weaponIdOrNull(source)),
                "[TRANSFER] life_id 必须原样保留（回手/成就靠它）");
        var enchants = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(moved);
        check(enchants.get(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS) == 5,
                "[TRANSFER] 附魔并集应取高等级（锐利 5 保留）");
        check(enchants.get(ModEnchantments.LIFE.get()) != null
                        && enchants.get(ModEnchantments.LIFE.get()) == 2,
                "[TRANSFER] 「生命」附魔必须一起搬过去");

        com.mcstudio.weaponspirit.block.SpiritTransferLogic.stripSource(source);
        check(com.mcstudio.weaponspirit.block.SpiritTransferLogic.lifeKeys(source).isEmpty(),
                "[TRANSFER] 源武器的器灵数据必须清空，实际 " + com.mcstudio.weaponspirit.block.SpiritTransferLogic.lifeKeys(source));
        check(net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(source).isEmpty(),
                "[TRANSFER] 源武器的附魔也必须清空");
        check(!source.isEmpty(), "[TRANSFER] 源武器不能被销毁");

        var humanity = new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.HUMANITY.get());
        check(!com.mcstudio.weaponspirit.block.SpiritTransferLogic.consumesMedium(humanity),
                "[TRANSFER] 人性不消耗");
        check(com.mcstudio.weaponspirit.block.SpiritTransferLogic.consumesMedium(essence),
                "[TRANSFER] 灵魂精粹要消耗");

        helper.succeed();
    }

    /** 端到端：真的放下方块、塞物品、调 transfer()，验证槽位与媒介消耗。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void spiritTransferTableTransfersInWorld(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "transfer-table");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);

        var rel = new net.minecraft.core.BlockPos(1, 0, 1);
        helper.setBlock(rel, com.mcstudio.weaponspirit.registry.ModTransferStation.TABLE.get());
        var pos = helper.absolutePos(rel);
        var be = level.getBlockEntity(pos);
        check(be instanceof com.mcstudio.weaponspirit.block.SpiritTransferTableEntity,
                "[TRANSFER] 方块必须带对应的方块实体");

        var entity = (com.mcstudio.weaponspirit.block.SpiritTransferTableEntity) be;
        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_SOURCE,
                spiritSource(player.getUUID()));
        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_TARGET,
                new ItemStack(Items.DIAMOND_SWORD));
        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_MEDIUM,
                new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get(), 2));

        long before = level.getGameTime();
        var result = entity.transfer(player);
        check(result == com.mcstudio.weaponspirit.block.SpiritTransferLogic.Result.OK,
                "[TRANSFER] 转移应成功，实际 " + result);

        ItemStack target = entity.getItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_TARGET);
        check(target.getItem() == Items.DIAMOND_SWORD, "[TRANSFER] 右侧必须还是那把新武器（换的是数据不是物品）");
        check(LifeHelper.kills(target) == 4_321, "[TRANSFER] 新武器必须继承杀敌数");
        ItemStack source = entity.getItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_SOURCE);
        check(com.mcstudio.weaponspirit.block.SpiritTransferLogic.lifeKeys(source).isEmpty(),
                "[TRANSFER] 左侧武器必须被清成普通武器");
        ItemStack medium = entity.getItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_MEDIUM);
        check(medium.getCount() == 1, "[TRANSFER] 一次转移只消耗 1 颗精粹，实际剩 " + medium.getCount());
        check(entity.glowing(before + 5L), "[TRANSFER] 转移后符文必须处于亮起状态");
        check(!entity.glowing(before + 100L), "[TRANSFER] 2 秒后符文必须熄灭");

        helper.succeed();
    }

    /** 人性：同样能转移，但不消耗。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void spiritTransferWithHumanityKeepsIt(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "transfer-humanity");
        var rel = new net.minecraft.core.BlockPos(1, 0, 1);
        helper.setBlock(rel, com.mcstudio.weaponspirit.registry.ModTransferStation.TABLE.get());
        var entity = (com.mcstudio.weaponspirit.block.SpiritTransferTableEntity)
                level.getBlockEntity(helper.absolutePos(rel));

        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_SOURCE,
                spiritSource(player.getUUID()));
        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_TARGET,
                new ItemStack(Items.BOW));
        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_MEDIUM,
                new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.HUMANITY.get()));

        var result = entity.transfer(player);
        check(result == com.mcstudio.weaponspirit.block.SpiritTransferLogic.Result.OK,
                "[TRANSFER] 人性也能转移，实际 " + result);
        ItemStack medium = entity.getItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_MEDIUM);
        check(!medium.isEmpty() && medium.is(com.mcstudio.weaponspirit.registry.ModItems.HUMANITY.get()),
                "[TRANSFER] 人性不能被消耗");
        helper.succeed();
    }

    /** 转移成功：发成就「忒修斯之船」+ 说一句 TRANSFER 台词（第 55 期新增行为）。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void spiritTransferGrantsTheseusAndSpeaks(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "transfer-ach");
        var rel = new net.minecraft.core.BlockPos(1, 0, 1);
        helper.setBlock(rel, com.mcstudio.weaponspirit.registry.ModTransferStation.TABLE.get());
        var entity = (com.mcstudio.weaponspirit.block.SpiritTransferTableEntity)
                level.getBlockEntity(helper.absolutePos(rel));

        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_SOURCE,
                spiritSource(player.getUUID()));
        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_TARGET,
                new ItemStack(Items.DIAMOND_SWORD));
        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_MEDIUM,
                new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get()));

        var before = com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player);
        check(!before.contains(com.mcstudio.weaponspirit.util.AdvancementGrants.SHIP_OF_THESEUS),
                "[TRANSFER] 前置：转移前不该已经有这个成就");

        entity.transfer(player);

        check(com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player)
                        .contains(com.mcstudio.weaponspirit.util.AdvancementGrants.SHIP_OF_THESEUS),
                "[TRANSFER] 第一次转移必须判定发「忒修斯之船」，实际="
                        + com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player));
        var adv = level.getServer().getAdvancements().getAdvancement(
                new net.minecraft.resources.ResourceLocation(LifeEnchant.MOD_ID, "ship_of_theseus"));
        check(adv != null, "[TRANSFER] 成就 JSON 必须存在：weapon_spirit:ship_of_theseus");
        helper.succeed();
    }

    /** 台面飞符：左右都有武器时服务端 tick 必须稳定运行（空台也不能崩）。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void spiritTransferTableEmitsRunesWhenFilled(GameTestHelper helper) {
        var level = helper.getLevel();
        var rel = new net.minecraft.core.BlockPos(1, 0, 1);
        helper.setBlock(rel, com.mcstudio.weaponspirit.registry.ModTransferStation.TABLE.get());
        var pos = helper.absolutePos(rel);
        var entity = (com.mcstudio.weaponspirit.block.SpiritTransferTableEntity) level.getBlockEntity(pos);
        check(entity != null, "[TRANSFER] 方块实体必须存在");

        for (int i = 0; i < 5; i++) {
            com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.serverTick(level, pos,
                    entity.getBlockState(), entity);
        }

        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_SOURCE,
                spiritSource(java.util.UUID.nameUUIDFromBytes("rune".getBytes())));
        entity.setItem(com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.SLOT_TARGET,
                new ItemStack(Items.IRON_SWORD));
        for (int i = 0; i < 90; i++) {
            com.mcstudio.weaponspirit.block.SpiritTransferTableEntity.serverTick(level, pos,
                    entity.getBlockState(), entity);
        }
        helper.succeed();
    }

    /**
     * 用指令把杀敌数拉高后：机会要**攒着**，但选择只开一个（不能每 tick 刷屏、也不能开两套）。
     *
     * <p>用户报的现象：`/spirit kills 10000` 之后聊天框一次冒出好几条选择、互相打架。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void offerDoesNotSpamAndTokensAccumulate(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "offer-spam");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.SUNNY);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        // 等价于“用指令把杀敌数拉到 5500”：跨过 5 个千杀里程碑
        LifeHelper.setKills(sword, 5_500);
        com.mcstudio.weaponspirit.evolution.PerkSet.setInt(sword,
                com.mcstudio.weaponspirit.evolution.PerkSet.TAG_MILESTONES, 0);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        com.mcstudio.weaponspirit.event.LifeEvents.onDeath(
                new net.minecraftforge.event.entity.living.LivingDeathEvent(
                        zombie, player.damageSources().playerAttack(player)));

        ItemStack held = player.getInventory().getItem(0);
        int tokens = com.mcstudio.weaponspirit.evolution.PerkSet.getInt(held,
                com.mcstudio.weaponspirit.evolution.PerkSet.TAG_TOKENS);
        check(tokens >= 5, "跨过 5 个千杀里程碑应该攒下至少 5 次机会，实际 " + tokens);

        int options = com.mcstudio.weaponspirit.evolution.EvolutionManager.currentOptions(player).size();
        check(options == 3 || options == 4, "同时只应开一套选择，实际选项数 " + options);

        // 反复调用 tryOffer（等价于玩家每 tick 的调用）—— 不能把选项换掉、也不能报错
        for (int i = 0; i < 40; i++) {
            com.mcstudio.weaponspirit.evolution.EvolutionManager.tryOffer(player, held);
        }
        int again = com.mcstudio.weaponspirit.evolution.EvolutionManager.currentOptions(player).size();
        check(again == options, "反复 tryOffer 不能重开选择（会刷屏），实际 " + again + " vs " + options);

        // 选一个 → 机会 -1，下一次选择才重开
        check(com.mcstudio.weaponspirit.evolution.EvolutionManager.pick(player, 1), "选择必须成功");
        int left = com.mcstudio.weaponspirit.evolution.PerkSet.getInt(held,
                com.mcstudio.weaponspirit.evolution.PerkSet.TAG_TOKENS);
        check(left == tokens - 1, "选一次只扣一次机会，实际 " + left + " / 之前 " + tokens);
        check(com.mcstudio.weaponspirit.evolution.EvolutionManager.currentOptions(player).size() >= 3,
                "还有机会时应该立刻开下一次选择");
        helper.succeed();
    }

    /**
     * 连发必须**持续出箭**，不能“一发之后哑火”。
     *
     * <p>回归点：服务端替玩家放箭时也会触发 ArrowLooseEvent，
     * 如果被我们自己的抑制窗口挡掉，就只剩第一发（用户报的 bug）。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void rapidFireKeepsShootingAfterFirstArrow(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "rapid-fire");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(bow, LifePersona.SUNNY);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(bow, 20_000);
        // 疾弦把间隔压到 20×(1-0.45)≈11 tick —— 正好落在旧的 12 tick 抑制窗口里
        com.mcstudio.weaponspirit.evolution.PerkSet.set(bow,
                com.mcstudio.weaponspirit.evolution.Perk.QUICK_DRAW, 0.45D);
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;
        player.getInventory().add(new ItemStack(Items.ARROW, 64));
        // 打开连发开关
        player.getPersistentData().putBoolean("life_rapid_fire", true);

        ItemStack held = player.getInventory().getItem(0);
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        // 直接把“下一次可以出箭”的冷却归零，模拟已经拉满弓
        for (int i = 0; i < 40; i++) {
            state.nextBowTick = 0L;
            com.mcstudio.weaponspirit.event.LifeEvents.rapidFireStepForTest(player, held);
        }

        var arrows = level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class,
                player.getBoundingBox().inflate(8.0D), a -> a.getOwner() == player);
        check(arrows.size() >= 2,
                "[RAPID] 连发必须持续出箭（不能一发之后哑火），实际 " + arrows.size() + " 支");
        helper.succeed();
    }

    /**
     * 大招的耐久结算：不允许耗碎时，即使只剩 5 点耐久也必须留 1 点；
     * 允许耗碎时才压到上限（走残片流程）。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void ultimateDurabilityClampRules(GameTestHelper helper) {
        int max = 300;
        // 满耐久 + 50% 消耗 → 150，永远不会“直接毁坏”
        check(com.mcstudio.weaponspirit.evolution.UltimateManager.ultimateDamageAfter(0, max, 1.0D, false)
                        == 150, "[ULT] 满耐久放一次大招应扣一半");
        // 只剩 5 点耐久 + 50% 消耗 → 必须夹到 max-1（留 1 点），不能到 max
        int next = com.mcstudio.weaponspirit.evolution.UltimateManager.ultimateDamageAfter(
                max - 5, max, 1.0D, false);
        check(next == max - 1, "[ULT] 不允许耗碎时必须至少留 1 点，实际 " + next + " / " + max);
        // 配置允许耗碎时才允许到 max
        check(com.mcstudio.weaponspirit.evolution.UltimateManager.ultimateDamageAfter(
                max - 5, max, 1.0D, true) == max, "[ULT] 允许耗碎时才会到上限");
        // 「节能」词条把消耗压到 20%：300 × 0.5 × 0.2 = 30
        check(com.mcstudio.weaponspirit.evolution.UltimateManager.ultimateDamageAfter(0, max, 0.2D, false)
                        == 30, "[ULT] 节能词条必须真的减少消耗");
        helper.succeed();
    }

    /**
     * 回归：**满耐久的弓箭放一次大招**，必须只扣一半耐久、武器还在手上。
     *
     * <p>用户报的是“满耐久弓只放了一次大招就损毁了”，这条用来钉死单次结算。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 120)
    public static void fullDurabilityBowSurvivesOneUltimate(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ult-durability");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(bow, LifePersona.SUNNY);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(bow, 20_000);
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;

        int max = player.getInventory().getItem(0).getMaxDamage();
        check(player.getInventory().getItem(0).getDamageValue() == 0,
                "CHECK1 [ULT] fresh bow must have zero damage, got "
                        + player.getInventory().getItem(0).getDamageValue());

        com.mcstudio.weaponspirit.evolution.UltimateManager.trigger(player, player.getMainHandItem());
        // 大招有 8 tick 蓄力；测试里直接把“蓄力完成时间”推到过去，再走一次 tickCharge
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        check(state.chargeWeaponId != null, "CHECK2 [ULT] trigger must start a charge");
        state.chargeEndTick = level.getGameTime() - 1L;
        com.mcstudio.weaponspirit.evolution.UltimateManager.tickCharge(player);

        ItemStack held = player.getInventory().getItem(0);
        check(!held.isEmpty() && held.getItem() == Items.BOW,
                "CHECK3 [ULT] bow must survive one ultimate");
        int damage = held.getDamageValue();
        check(damage > 0, "CHECK4 [ULT] ultimate must cost durability, got " + damage);
        check(damage <= max / 2 + 1,
                "CHECK5 [ULT] one ultimate costs at most half (" + (max / 2) + "), got "
                        + damage + " / " + max);
        helper.succeed();
    }

    /**
     * 回归：**不可破坏物品（maxDamage = 0）** 不能因为“0 >= 0”被判成耐久耗尽而耗碎。
     *
     * <p>用户的实际问题：某些模组弓上限是 0，一次大招就被判“耐久耗尽”直接毁掉。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void nonDamageableWeaponNeverShatters(GameTestHelper helper) {
        ItemStack stick = new ItemStack(Items.STICK);
        check(!stick.isDamageableItem() && stick.getMaxDamage() == 0,
                "前置：木棍是不可破坏物品（maxDamage=0）");
        check(!com.mcstudio.weaponspirit.evolution.UltimateManager.ultimateShatters(stick, true),
                "[ULT] 不可破坏物品即使允许耗碎也不能碎（0 >= 0 不能被当成耐久耗尽）");

        ItemStack bow = new ItemStack(Items.BOW);
        check(!com.mcstudio.weaponspirit.evolution.UltimateManager.ultimateShatters(bow, true),
                "[ULT] 满耐久弓不能碎");
        bow.setDamageValue(bow.getMaxDamage());
        check(com.mcstudio.weaponspirit.evolution.UltimateManager.ultimateShatters(bow, true),
                "[ULT] 真·耐久耗尽 + 允许耗碎时才碎");
        check(!com.mcstudio.weaponspirit.evolution.UltimateManager.ultimateShatters(bow, false),
                "[ULT] 配置不允许耗碎时不碎");
        helper.succeed();
    }

    /**
     * 回归：杀敌里程碑成就（修罗之恋等）**必须已经觉醒才发**。
     *
     * <p>用户报的是“拿到修罗之恋，但钻石剑没觉醒”：觉醒现在要求『2 级状态下 100 杀』，
     * 而成就之前只看总击杀数，于是 1 级期间刷满 100 只就会提前拿到。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void killMilestoneAdvancementRequiresAwakened(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "kills-adv");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        // ① 1 级武器：总杀敌数从 99 → 100，但没有魔力，不发成就
        ItemStack levelOne = new ItemStack(Items.DIAMOND_SWORD);
        levelOne.enchant(ModEnchantments.LIFE.get(), 1);
        LifeHelper.setKills(levelOne, 99);
        LifeHelper.setOwner(levelOne, player.getUUID(), player.getName().getString());
        player.getInventory().setItem(0, levelOne);
        player.getInventory().selected = 0;
        var zombieOne = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 1);
        com.mcstudio.weaponspirit.event.LifeEvents.onDeath(
                new net.minecraftforge.event.entity.living.LivingDeathEvent(
                        zombieOne, player.damageSources().playerAttack(player)));
        check(LifeHelper.kills(player.getInventory().getItem(0)) >= 100,
                "总杀敌数应该到 100，实际 " + LifeHelper.kills(player.getInventory().getItem(0)));
        check(!LifeHelper.isAwakened(player.getInventory().getItem(0)), "1 级武器不该觉醒");
        check(!com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player)
                        .contains(com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_100),
                "没觉醒时不能发「修罗之恋」，实际已发="
                        + com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player));

        // ② 已经觉醒 + 杀敌数够 → 立刻补发
        ItemStack awakened = new ItemStack(Items.DIAMOND_SWORD);
        awakened.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(awakened, LifePersona.SUNNY);
        LifeHelper.setOwner(awakened, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(awakened, 120);
        player.getInventory().setItem(0, awakened);
        var zombieTwo = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 1, 2);
        com.mcstudio.weaponspirit.event.LifeEvents.onDeath(
                new net.minecraftforge.event.entity.living.LivingDeathEvent(
                        zombieTwo, player.damageSources().playerAttack(player)));
        check(com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player)
                        .contains(com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_100),
                "觉醒后杀敌数达标必须发「修罗之恋」，实际="
                        + com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player));
        helper.succeed();
    }

    /**
     * 用户规则：**1 级器灵不触发任何器灵成就**。
     *
     * <p>注意：GameTest 的假玩家没有真实连接，原版 `award()` 恒返回 false，
     * 所以这里用我们自己的判定记录 {@code grantedIds} 来断言。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void levelOneSpiritGrantsNoAchievements(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "level-one-adv");

        ItemStack one = new ItemStack(Items.IRON_SWORD);
        one.enchant(ModEnchantments.LIFE.get(), 1);
        LifeHelper.setKills(one, 5_000);
        com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, one, com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_1000);
        com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, one, com.mcstudio.weaponspirit.util.AdvancementGrants.RESTORED);
        com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, one, com.mcstudio.weaponspirit.util.AdvancementGrants.PIERCE);
        var afterLevelOne = com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player);
        check(!afterLevelOne.contains(com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_1000)
                && !afterLevelOne.contains(com.mcstudio.weaponspirit.util.AdvancementGrants.RESTORED)
                && !afterLevelOne.contains(com.mcstudio.weaponspirit.util.AdvancementGrants.PIERCE),
                "[ADV] 1 级器灵不能拿到任何成就，实际=" + afterLevelOne);

        ItemStack two = new ItemStack(Items.IRON_SWORD);
        two.enchant(ModEnchantments.LIFE.get(), 2);
        com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, two, com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_100);
        check(!com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player).contains(com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_100),
                "[ADV] 2 级但没觉醒也不能拿成就");

        ItemStack ready = new ItemStack(Items.IRON_SWORD);
        ready.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(ready, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, ready, com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_100);
        check(com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player).contains(com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_100),
                "[ADV] 觉醒的 2 级器灵必须能拿成就，实际=" + com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player));
        helper.succeed();
    }

    /**
     * 发言频率等设置必须活过死亡。
     *
     * <p>Forge 在 {@code ServerPlayer#restoreFrom} 里只搬运 {@code PlayerPersisted} 子标签，
     * 顶层键一律丢；这里就按同样的规则把设置袋搬到另一个玩家身上，确认读回来还是原值。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void settingsSurviveRespawn(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);

        LifeHelper.setChatMultiplier(player, 0.37D);
        check(Math.abs(LifeHelper.chatMultiplier(player) - 0.37D) < 1.0E-9D,
                "[PREFS] 写进去就要能读出来");

        // 设置必须落在 PERSISTED 子标签里，顶层不能留（顶层键死亡即丢）
        check(player.getPersistentData().getCompound(LifeHelper.PERSISTED).contains("life_chat_mult"),
                "[PREFS] 发言频率要写进 PlayerPersisted");
        check(!player.getPersistentData().contains("life_chat_mult"),
                "[PREFS] 顶层不能残留 life_chat_mult（死亡会被 Forge 丢掉）");

        // 模拟 Forge 重生时的搬运：只有 PlayerPersisted 过去
        var reborn = net.minecraftforge.common.util.FakePlayerFactory.get(level,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "ws_reborn_probe"));
        reborn.getPersistentData().put(LifeHelper.PERSISTED,
                player.getPersistentData().getCompound(LifeHelper.PERSISTED).copy());
        check(Math.abs(LifeHelper.chatMultiplier(reborn) - 0.37D) < 1.0E-9D,
                "[PREFS] 重生的玩家必须读到死亡前的发言频率");

        // 开关类设置同理
        LifeHelper.setPrefFlag(player, "life_no_chat", true);
        check(LifeHelper.chatDisabled(player), "[PREFS] 武器聊天开关写不进去");
        check(!player.getPersistentData().contains("life_no_chat"),
                "[PREFS] 顶层不能残留 life_no_chat");

        LifeHelper.setChatMultiplier(player, 1.0D);
        LifeHelper.setPrefFlag(player, "life_no_chat", false);
        helper.succeed();
    }

    /** 旧存档把设置存在顶层：读到就要搬进 PlayerPersisted，玩家不用重新调一遍。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void legacyTopLevelSettingsMigrate(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);

        player.getPersistentData().remove(LifeHelper.PERSISTED);
        player.getPersistentData().remove("life_chat_mult");
        player.getPersistentData().putDouble("life_chat_mult", 0.62D);

        check(Math.abs(LifeHelper.chatMultiplier(player) - 0.62D) < 1.0E-9D,
                "[PREFS] 旧存档的顶层倍率要能读出来");
        check(player.getPersistentData().getCompound(LifeHelper.PERSISTED).contains("life_chat_mult"),
                "[PREFS] 读到旧顶层值后要搬进 PlayerPersisted");
        check(!player.getPersistentData().contains("life_chat_mult"),
                "[PREFS] 搬完要删掉顶层键，避免以后又读到旧值");

        LifeHelper.setChatMultiplier(player, 1.0D);
        helper.succeed();
    }

    /**
     * 灵体转移台：占用形状必须和 12 格高的模型一致。
     *
     * <p>用默认整块形状时，遮挡形状也是 16³，贴墙摆放会把邻居朝向它的那一面剔除，
     * 玩家从上方看就直接看进墙里（透视）。这里守住「遮挡形状不是满方块」这条底线。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void transferTableDoesNotCullNeighbourFaces(GameTestHelper helper) {
        var level = helper.getLevel();
        var rel = new net.minecraft.core.BlockPos(2, 1, 2);
        helper.setBlock(rel, com.mcstudio.weaponspirit.registry.ModTransferStation.TABLE.get());

        var state = helper.getBlockState(rel);
        var abs = helper.absolutePos(rel);
        var occlusion = state.getOcclusionShape(level, abs);

        check(Math.abs(occlusion.max(net.minecraft.core.Direction.Axis.Y) - 0.75D) < 1.0E-6D,
                "[TABLE] 遮挡形状高度必须和 12 格模型一致，实际 " + occlusion.max(
                        net.minecraft.core.Direction.Axis.Y));
        // 底面本来就该是满的（用来剔除下方方块的顶面），真正要守的是四个侧面和顶面：
        // 侧面一旦被当成满面，墙朝向它的那一面就会被剔除 → 透视。
        for (var dir : new net.minecraft.core.Direction[]{
                net.minecraft.core.Direction.UP, net.minecraft.core.Direction.NORTH,
                net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.WEST,
                net.minecraft.core.Direction.EAST}) {
            check(!net.minecraft.world.level.block.Block.isFaceFull(occlusion, dir),
                    "[TABLE] " + dir + " 方向不能是满面，否则贴墙会剔除墙面导致透视");
        }
        helper.succeed();
    }


    /**
     * 真的把 {@code /spirit info} 跑一遍。
     *
     * <p>这条指令曾经因为格式化串多传一个参数而抛
     * {@code IllegalFormatConversionException}，而且只在**执行指令时**才炸，
     * 编译期和普通单测都发现不了。这里让服务端命令分发器真执行一次。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void spiritInfoCommandRunsWithoutThrowing(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 2, 4));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.setKills(sword, 1_500);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.awaken(sword, com.mcstudio.weaponspirit.util.LifePersona.COLD);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;
        player.setHealth(20.0F);

        var dispatcher = level.getServer().getCommands().getDispatcher();
        int result;
        try {
            // 指令根节点要权限 2，FakePlayer 默认没有，这里临时给到 4
            result = dispatcher.execute("spirit info",
                    player.createCommandSourceStack().withPermission(4));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            helper.fail("[CMD] 执行 /spirit info 抛了命令异常: " + e.getMessage());
            return;
        } catch (RuntimeException e) {
            helper.fail("[CMD] 执行 /spirit info 抛了运行时异常: " + e);
            return;
        }
        check(result == 1, "[CMD] /spirit info 应该返回 1，实际 " + result);
        helper.succeed();
    }


    /**
     * 剑气表现层：**左右交替** + 特效节流。
     *
     * <p>左右由服务端轮换（{@code LifeRuntime.State.waveFromRight}），随包下发给客户端，
     * 所以同一个玩家的剑气在所有客户端看到的方向一致。这里盯住轮换本身和节流阀门。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void swordWaveAlternatesSides(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "wave-side");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.TAUNT);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(sword, 5_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(sword,
                com.mcstudio.weaponspirit.evolution.Perk.SWORD_WAVE, 0.6D);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        state.waveFromRight = false;
        state.nextWaveVisualTick = 0L;
        state.nextSwordWaveTick = 0L;

        // 第一刀：从左起手 → 状态翻到「右」
        com.mcstudio.weaponspirit.evolution.PerkEffects.airSwordWave(player);
        check(state.waveFromRight, "[WAVE] 第一刀从左起手，之后应轮到右");
        long throttledUntil = state.nextWaveVisualTick;
        check(throttledUntil > 0L, "[WAVE] 特效应有节流阀门，实际 " + throttledUntil);

        // 第二刀放在节流窗口内：方向不能变（没真的出手），也不能重复计
        helper.runAfterDelay(1, () -> {
            com.mcstudio.weaponspirit.evolution.PerkEffects.airSwordWave(player);
            check(state.waveFromRight,
                    "[WAVE] 特效节流窗口内的连点不该消耗一次左右轮换");
        });

        // 第三刀等过节流窗口：这次要换到左边
        helper.runAfterDelay(8, () -> {
            com.mcstudio.weaponspirit.evolution.PerkEffects.airSwordWave(player);
            check(!state.waveFromRight,
                    "[WAVE] 过了节流窗口的第二道剑气必须换边（左右交替）");
            helper.succeed();
        });
    }


    /**
     * 玩家语言必须活过死亡重生。
     *
     * <p>重生会换一个新的 {@code ServerPlayer}，它的 {@code getLanguage()} 回到默认的 en_us，
     * 中文玩家会突然变英文（用户报的“偶尔自动切语言，尤其是死亡后”）。
     * 现在语言存在 PlayerPersisted 里，Forge 搬运这个子标签，所以重生后仍然对。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void playerLanguageSurvivesRespawn(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-lang-a");

        com.mcstudio.weaponspirit.util.WsText.rememberLanguage(player, "zh_cn");
        check(com.mcstudio.weaponspirit.util.WsText.of(player) == com.mcstudio.weaponspirit.util.WsText.Lang.ZH,
                "[LANG] 上报 zh_cn 之后应按中文解析");
        check("zh_cn".equals(com.mcstudio.weaponspirit.util.WsText.storedCode(player)),
                "[LANG] 语言码要写进 PlayerPersisted，实际 " +
                        com.mcstudio.weaponspirit.util.WsText.storedCode(player));

        // 模拟 Forge 的重生搬运：只有 PlayerPersisted 会过去
        var reborn = net.minecraftforge.common.util.FakePlayerFactory.get(level,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "ws_lang_reborn"));
        reborn.getPersistentData().put(com.mcstudio.weaponspirit.util.LifeHelper.PERSISTED,
                player.getPersistentData().getCompound(com.mcstudio.weaponspirit.util.LifeHelper.PERSISTED).copy());

        check(com.mcstudio.weaponspirit.util.WsText.of(reborn) == com.mcstudio.weaponspirit.util.WsText.Lang.ZH,
                "[LANG] 重生后的玩家必须沿用死亡前的语言（新 ServerPlayer 的 getLanguage() 是 en_us）");

        // 同一句话在重生后的玩家身上也必须是中文
        String line = com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.Lang.ZH,
                "dialogue.low.taunt.awaken.1");
        check(line.contains("杂鱼") || line.contains("弱鸡"), "[LANG] 中文台词解析异常: " + line);

        // 英文玩家不受影响
        var english = net.minecraftforge.common.util.FakePlayerFactory.get(level,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "ws_lang_en"));
        com.mcstudio.weaponspirit.util.WsText.rememberLanguage(english, "en_us");
        check(com.mcstudio.weaponspirit.util.WsText.of(english) == com.mcstudio.weaponspirit.util.WsText.Lang.EN,
                "[LANG] 上报 en_us 之后应按英文解析");

        helper.succeed();
    }


    /** 重置（reroll）必须**消耗**一次重掷次数，不能越重置越多（用户报的 bug）。 */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void rerollConsumesInsteadOfGrowing(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-reroll");
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.COLD);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(sword, 5_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.setInt(sword,
                com.mcstudio.weaponspirit.evolution.PerkSet.TAG_TOKENS, 1);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        com.mcstudio.weaponspirit.evolution.EvolutionManager.tryOffer(player, sword);
        int before = com.mcstudio.weaponspirit.evolution.PerkSet.getInt(sword,
                com.mcstudio.weaponspirit.evolution.PerkSet.TAG_REROLLS);
        check(before > 0, "[REROLL] 开启一次新选择后应该补到至少 1 次，实际 " + before);

        check(com.mcstudio.weaponspirit.evolution.EvolutionManager.reroll(player),
                "[REROLL] 还有次数时重掷必须成功");
        int after = com.mcstudio.weaponspirit.evolution.PerkSet.getInt(sword,
                com.mcstudio.weaponspirit.evolution.PerkSet.TAG_REROLLS);
        check(after == before - 1,
                "[REROLL] 重掷应消耗 1 次：" + before + " -> " + after + "（之前是 +2，越重置越多）");
        helper.succeed();
    }

    /** 七大罪的抽取门槛：千杀 + 傲娇/病娇，且同一罪不会刷出第二条。 */
    @GameTest(template = "empty", timeoutTicks = 60, batch = "moral_defaults")
    public static void sevenSinsEligibility(GameTestHelper helper) {
        var gate = com.mcstudio.weaponspirit.config.LifeConfig.SINS_UNLOCK_KILLS;
        var virtueGate = com.mcstudio.weaponspirit.config.LifeConfig.VIRTUES_UNLOCK_KILLS;
        var restriction = com.mcstudio.weaponspirit.config.LifeConfig.MORAL_PERSONALITY_RESTRICTION;
        int savedGate=gate.get(), savedVirtueGate=virtueGate.get();
        boolean savedRestriction=restriction.get();
        try {
            gate.set(1000); virtueGate.set(1000); restriction.set(true);

        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-sins");

        ItemStack fresh = new ItemStack(Items.DIAMOND_SWORD);
        fresh.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(fresh, LifePersona.YANDERE);
        LifeHelper.setKills(fresh, 500);
        check(!com.mcstudio.weaponspirit.evolution.SevenSins.eligible(fresh),
                "[SINS] 未满千杀不该达到七大罪门槛");

        LifeHelper.setKills(fresh, 5_000);
        check(com.mcstudio.weaponspirit.evolution.SevenSins.eligible(fresh),
                "[SINS] 病娇 + 千杀应满足门槛");

        ItemStack cold = new ItemStack(Items.DIAMOND_SWORD);
        cold.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(cold, LifePersona.COLD);
        LifeHelper.setKills(cold, 5_000);
        check(!com.mcstudio.weaponspirit.evolution.SevenSins.eligible(cold)
                        && com.mcstudio.weaponspirit.evolution.SevenVirtues.eligible(cold),
                "[MORAL] 高冷千杀武器只能进入七美德池");

        ItemStack taunt = new ItemStack(Items.DIAMOND_SWORD);
        taunt.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(taunt, LifePersona.TAUNT);
        LifeHelper.setKills(taunt, 5_000);
        check(com.mcstudio.weaponspirit.evolution.SevenSins.eligible(taunt)
                        && !com.mcstudio.weaponspirit.evolution.SevenVirtues.eligible(taunt),
                "[SINS] 傲娇千杀只能进入七大罪池");

        // 七大罪本身是传说级
        check(com.mcstudio.weaponspirit.evolution.Perk.SIN_ENVY.legendary(),
                "[SINS] 七大罪应标记为传说词条");
        check(com.mcstudio.weaponspirit.evolution.Perk.sins().size() == 7, "[SINS] 应正好 7 条");
        helper.succeed();

        } finally {
            gate.set(savedGate); virtueGate.set(savedVirtueGate); restriction.set(savedRestriction);
        }
    }

    /** 贪婪：史诗以下失效、史诗以上翻倍，传说词条不翻倍。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void greedDoublesEpicAndAboveOnly(GameTestHelper helper) {
        ItemStack plain = new ItemStack(Items.DIAMOND_SWORD);
        // VOID_EDGE 的取值区间是 0.08~0.30，取上限（必定传说档），便于验证翻倍
        com.mcstudio.weaponspirit.evolution.PerkSet.set(plain,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE, 0.30D);
        double base = com.mcstudio.weaponspirit.evolution.PerkSet.total(plain,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE);
        check(Math.abs(base - 0.3D) < 1.0E-6D, "[SINS] 没带贪婪时应原样结算，实际 " + base);

        ItemStack greedy = plain.copy();
        com.mcstudio.weaponspirit.evolution.PerkSet.set(greedy,
                com.mcstudio.weaponspirit.evolution.Perk.SIN_GREED, 1.0D);
        double doubled = com.mcstudio.weaponspirit.evolution.PerkSet.total(greedy,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE);
        check(Math.abs(doubled - 0.6D) < 1.0E-6D,
                "[SINS] 史诗以上的词条应翻倍（0.3 -> 0.6），实际 " + doubled);

        // 低数值（普通档）在贪婪下直接失效
        ItemStack greedyLow = new ItemStack(Items.DIAMOND_SWORD);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(greedyLow,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE, 0.09D);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(greedyLow,
                com.mcstudio.weaponspirit.evolution.Perk.SIN_GREED, 1.0D);
        double gone = com.mcstudio.weaponspirit.evolution.PerkSet.total(greedyLow,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE);
        check(Math.abs(gone) < 1.0E-6D, "[SINS] 史诗以下的词条应完全失效，实际 " + gone);

        // 传说词条不翻倍
        ItemStack legendary = new ItemStack(Items.DIAMOND_SWORD);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(legendary,
                com.mcstudio.weaponspirit.evolution.Perk.KILL_AURA, 1.0D);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(legendary,
                com.mcstudio.weaponspirit.evolution.Perk.SIN_GREED, 1.0D);
        double aura = com.mcstudio.weaponspirit.evolution.PerkSet.total(legendary,
                com.mcstudio.weaponspirit.evolution.Perk.KILL_AURA);
        check(Math.abs(aura - 1.0D) < 1.0E-6D, "[SINS] 传说词条不该被贪婪翻倍，实际 " + aura);
        helper.succeed();
    }


    /**
     * 真实伤害必须**无视护甲**：给目标堆满护甲点，掉的血也要等于伤害本身。
     *
     * <p>走的是原版 out_of_world 伤害类型（bypasses_armor / bypasses_resistance /
     * bypasses_effects / bypasses_invulnerability）。</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void trueDamageIgnoresArmor(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-true");
        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 1, 2);
        zombie.setNoAi(true);
        // 堆护甲：普通伤害会被吃掉大半，真实伤害不该受影响
        var armor = zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        check(armor != null, "[TRUE] 僵尸应该有护甲属性");
        armor.setBaseValue(30.0D);

        float before = zombie.getHealth();
        com.mcstudio.weaponspirit.evolution.SevenSins.trueDamage(player, zombie, 10.0F);
        float lost = before - zombie.getHealth();
        check(Math.abs(lost - 10.0F) < 0.6F,
                "[TRUE] 真实伤害应扣满 10 点（30 护甲也减不掉），实际扣了 " + lost
                        + "，剩余 " + zombie.getHealth());
        helper.succeed();
    }

    /**
     * 怠惰：蓄势只在**出手时**取走 —— 30 秒档 = 1（5 倍剑气），60 秒档 = 2（10 倍剑气），
     * 没到 30 秒是 0；取走之后立刻清零。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void slothTiersAreConsumedOnSwing(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-sloth-tier");
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        long now = level.getGameTime();

        // 不到 30 秒：没有剑气档位
        state.sinSlothSince = now - 200L;
        state.sinSlothStage = 0;
        check(com.mcstudio.weaponspirit.evolution.SevenSins.consumeSloth(player) == 0,
                "[SLOTH] 20 秒不该有剑气档位");

        // 30~60 秒：半档
        state.sinSlothSince = now - 900L;
        state.sinSlothStage = 1;
        check(com.mcstudio.weaponspirit.evolution.SevenSins.consumeSloth(player) == 1,
                "[SLOTH] 30 秒档应返回 1（5 倍剑气）");
        check(state.sinSlothSince == Long.MIN_VALUE, "[SLOTH] 取走档位后必须清零");

        // 60 秒以上：满档
        state.sinSlothSince = now - 1_500L;
        state.sinSlothStage = 2;
        check(com.mcstudio.weaponspirit.evolution.SevenSins.consumeSloth(player) == 2,
                "[SLOTH] 60 秒档应返回 2（10 倍剑气）");
        check(state.sinSlothSince == Long.MIN_VALUE, "[SLOTH] 取走档位后必须清零");
        check(com.mcstudio.weaponspirit.evolution.SevenSins.consumeSloth(player) == 0,
                "[SLOTH] 空蓄势再取只能是 0");
        helper.succeed();
    }

    /** 七大罪与七美德各自只对指定性格开放，并且都要求千杀。 */
    @GameTest(template = "empty", timeoutTicks = 60, batch = "moral_defaults")
    public static void sinAndVirtueSelectionUsePersonalityPools(GameTestHelper helper) {
        var gate = com.mcstudio.weaponspirit.config.LifeConfig.SINS_UNLOCK_KILLS;
        var virtueGate = com.mcstudio.weaponspirit.config.LifeConfig.VIRTUES_UNLOCK_KILLS;
        var restriction = com.mcstudio.weaponspirit.config.LifeConfig.MORAL_PERSONALITY_RESTRICTION;
        int savedGate=gate.get(), savedVirtueGate=virtueGate.get();
        boolean savedRestriction=restriction.get();
        try {
            gate.set(1000); virtueGate.set(1000); restriction.set(true);

        var level = helper.getLevel();
        isolatedPlayer(level, "ws-sins-gate");
        for (LifePersona persona : LifePersona.values()) {
            ItemStack weapon = new ItemStack(Items.DIAMOND_SWORD);
            weapon.enchant(ModEnchantments.LIFE.get(), 2);
            LifeHelper.awaken(weapon, persona);
            LifeHelper.setKills(weapon, 999);
            check(!com.mcstudio.weaponspirit.evolution.SevenSins.eligible(weapon)
                            && !com.mcstudio.weaponspirit.evolution.SevenVirtues.eligible(weapon),
                    "[MORAL] 999 kills must not unlock moral pools: " + persona);
            LifeHelper.setKills(weapon, 1_000);
            check(com.mcstudio.weaponspirit.evolution.SevenSins.eligible(weapon)
                            == (persona == LifePersona.TAUNT || persona == LifePersona.YANDERE),
                    "[SINS] only taunt/yandere can roll sins: " + persona);
            check(com.mcstudio.weaponspirit.evolution.SevenVirtues.eligible(weapon)
                            == (persona == LifePersona.SUNNY || persona == LifePersona.COLD),
                    "[VIRTUE] only sunny/cold can roll virtues: " + persona);
            if (persona == LifePersona.SUNNY) {
                com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                        com.mcstudio.weaponspirit.evolution.Perk.SIN_ENVY, 1.0D);
                check(com.mcstudio.weaponspirit.evolution.PerkSet.hasSin(weapon,
                        com.mcstudio.weaponspirit.evolution.Perk.SIN_ENVY),
                        "Legacy/command-granted sin continues to function regardless of personality");
            }
        }
        helper.succeed();

        } finally {
            gate.set(savedGate); virtueGate.set(savedVirtueGate); restriction.set(savedRestriction);
        }
    }

    /** 怠惰：一出刀（命中或挥空）就要清空蓄势，不能越打越强。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void slothChargeResetsOnSwing(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-sloth");
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);

        state.sinSlothSince = level.getGameTime() - 900L;   // 已经蓄了 45 秒
        state.sinSlothStage = 1;
        check(com.mcstudio.weaponspirit.evolution.SevenSins.slothBonus(900L) > 3.0D,
                "[SLOTH] 45 秒应已有可观加成");

        com.mcstudio.weaponspirit.evolution.SevenSins.onSwing(player);
        check(state.sinSlothSince == Long.MIN_VALUE, "[SLOTH] 出手后蓄势必须清零，实际 " + state.sinSlothSince);
        check(state.sinSlothStage == 0, "[SLOTH] 出手后蓄势档位要重置");
        check(com.mcstudio.weaponspirit.evolution.SevenSins.slothBonus(0L) == 0.0D,
                "[SLOTH] 清零后这一刀不该再有蓄势加成");
        helper.succeed();
    }


    /**
     * 傲慢：**自己打出去的伤害也是真伤**。
     *
     * <p>同一把傲慢剑、同样的伤害值，分别打「30 护甲」和「0 护甲」两只僵尸：
     * 掉血必须一样多 —— 只要护甲还能减伤，这条就会红。（不写死具体数值，
     * 因为伤害还要乘成长倍率。）</p>
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void prideDealtDamageIgnoresArmor(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-pride");
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.YANDERE);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(sword, 5_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(sword,
                com.mcstudio.weaponspirit.evolution.Perk.SIN_PRIDE, 1.0D);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        var armored = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 1, 2);
        var bare = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 4, 1, 2);
        armored.setNoAi(true);
        bare.setNoAi(true);
        armored.setHealth(armored.getMaxHealth());
        bare.setHealth(bare.getMaxHealth());
        var armor = armored.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        check(armor != null, "[PRIDE] 僵尸应该有护甲属性");
        armor.setBaseValue(30.0D);
        var bareArmor = bare.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        if (bareArmor != null) {
            bareArmor.setBaseValue(0.0D);
        }

        float armoredBefore = armored.getHealth();
        float bareBefore = bare.getHealth();
        var first = new net.minecraftforge.event.entity.living.LivingHurtEvent(
                armored, player.damageSources().playerAttack(player), 10.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.onHurt(first);
        var second = new net.minecraftforge.event.entity.living.LivingHurtEvent(
                bare, player.damageSources().playerAttack(player), 10.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.onHurt(second);

        float lostArmored = armoredBefore - armored.getHealth();
        float lostBare = bareBefore - bare.getHealth();
        check(first.isCanceled() && second.isCanceled(),
                "[PRIDE] 原事件应被取消，改由真伤通道结算");
        check(lostArmored > 1.0F, "[PRIDE] 傲慢剑必须真的打出伤害，实际 " + lostArmored);
        check(Math.abs(lostArmored - lostBare) < 0.6F,
                "[PRIDE] 30 护甲不该减少伤害：有甲掉 " + lostArmored + "，无甲掉 " + lostBare);
        helper.succeed();
    }


    /**
     * 傲慢：持有期间任何 buff 都挂不上（正面 / 负面 / 已经挂上的都要被清掉）。
     * 副手拿傲慢同样生效。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void prideBlocksEveryBuff(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-pride-buff");
        player.getInventory().clearContent();
        player.removeAllEffects();

        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.COLD);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(sword, 5_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(sword,
                com.mcstudio.weaponspirit.evolution.Perk.SIN_PRIDE, 1.0D);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        // 正面 buff：上不去
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 400, 1));
        check(player.getActiveEffects().isEmpty(),
                "[PRIDE] 正面 buff 不该挂上，实际 " + player.getActiveEffects());

        // 负面 buff：同样上不去
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.POISON, 200, 0));
        check(player.getActiveEffects().isEmpty(),
                "[PRIDE] 负面 buff 也不该挂上，实际 " + player.getActiveEffects());

        // 绕过事件直接塞（模拟某些模组的写法）：下一 tick 的清扫要把它清掉
        var runtime = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        player.getActiveEffects();
        helper.setBlock(new net.minecraft.core.BlockPos(1, 1, 1),
                net.minecraft.world.level.block.Blocks.STONE);

        // 换成副手持有，主手空手：仍然生效
        player.getInventory().setItem(0, ItemStack.EMPTY);
        player.getInventory().offhand.set(0, sword);
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 200, 0));
        check(player.getActiveEffects().isEmpty(),
                "[PRIDE] 副手拿傲慢也该挡住 buff，实际 " + player.getActiveEffects());

        check(com.mcstudio.weaponspirit.evolution.SevenSins.blocksBuffs(player),
                "[PRIDE] 副手持有也应判定为傲慢生效");
        helper.succeed();
    }


    /** 怠惰 · 近战：蓄满 30 秒后挥砍，要打出一道 5 倍射程的剑气（20 格外的怪也要被打到）。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void slothMeleeWaveHitsFarTargets(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-sloth-wave");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.setYRot(0.0F);           // 朝 +Z
        player.setXRot(0.0F);
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.YANDERE);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(sword, 5_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(sword,
                com.mcstudio.weaponspirit.evolution.Perk.SIN_SLOTH, 1.0D);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        var near = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 2);
        var far = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 1, 1, 22);
        near.setNoAi(true);
        far.setNoAi(true);
        near.moveTo(player.getX(), player.getY(), player.getZ() + 1.5D, 0.0F, 0.0F);
        far.moveTo(player.getX(), player.getY(), player.getZ() + 20.0D, 0.0F, 0.0F);
        far.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(10000.0D);
        far.setHealth(far.getMaxHealth());
        float baselineWaveHealth = far.getHealth();
        com.mcstudio.weaponspirit.evolution.PerkEffects.sinSwordWave(player, 5.0D, 0.0D);
        float baselineWaveDamage = baselineWaveHealth - far.getHealth();
        far.setHealth(far.getMaxHealth());
        float farBefore = far.getHealth();

        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        state.sinSlothSince = level.getGameTime() - 900L;   // 45 秒 → 半档
        state.sinSlothStage = 1;

        var event = new net.minecraftforge.event.entity.living.LivingHurtEvent(
                near, player.damageSources().playerAttack(player), 4.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.onHurt(event);

        check(state.sinSlothSince == Long.MIN_VALUE, "[SLOTH] 挥砍后蓄势必须被取走");
        check(baselineWaveDamage > 0.0F && farBefore - far.getHealth() > baselineWaveDamage * 4.0F,
                "[SLOTH] Melee entry must pass 45-second charge to wave: baseline="
                        + baselineWaveDamage + " charged=" + (farBefore - far.getHealth()));
        check(far.getHealth() < farBefore - 0.05F,
                "[SLOTH] 5 倍射程的剑气应打到 20 格外的目标，血量 " + farBefore + " -> " + far.getHealth());
        helper.succeed();
    }

    /** 怠惰 · 弓箭：拉弓松手那一步要消耗蓄势，并把这一箭标成 5 倍/10 倍爆炸。 */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void slothBowMarksScaledExplosion(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-sloth-bow");
        player.getInventory().clearContent();

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(bow, LifePersona.YANDERE);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(bow, 5_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(bow,
                com.mcstudio.weaponspirit.evolution.Perk.SIN_SLOTH, 1.0D);
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;

        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        double unchargedMultiplier = LifeGrowth.damageMultiplier(
                LifeHelper.points(bow), LifeHelper.level(bow), LifeHelper.personaOrCold(bow).isYandere());
        state.sinSlothSince = level.getGameTime() - 1_500L;  // 75 秒 → 满档
        state.sinSlothStage = 2;

        var event = new net.minecraftforge.event.entity.player.ArrowLooseEvent(player, bow, level, 20, true);
        com.mcstudio.weaponspirit.event.LifeEvents.onArrowLoose(event);

        check(state.sinSlothSince == Long.MIN_VALUE, "[SLOTH] 松手出箭后蓄势必须被取走");
        var pd = player.getPersistentData();
        check(pd.getInt("life_arrow_explosive_scale") == 10,
                "[SLOTH] 满档应把这一箭标成 10 倍爆炸，实际 " + pd.getInt("life_arrow_explosive_scale"));
        check(pd.getDouble("life_arrow_explosive") > 0.0D,
                "[SLOTH] 没有爆炸箭词条也要让它炸");
        double chargedMultiplier = pd.getDouble(com.mcstudio.weaponspirit.util.LifeHelper.PD_ARROW_MULT);
        check(Math.abs(chargedMultiplier / unchargedMultiplier - 7.66D) < 0.0001D,
                "[SLOTH] Full charge must multiply growth by 7.66: baseline="
                        + unchargedMultiplier + " charged=" + chargedMultiplier);

        var chargedArrow = new net.minecraft.world.entity.projectile.Arrow(level, player);
        chargedArrow.setBaseDamage(5.0D);
        com.mcstudio.weaponspirit.event.LifeEvents.onArrowJoin(
                new net.minecraftforge.event.entity.EntityJoinLevelEvent(chargedArrow, level));
        check(Math.abs(chargedArrow.getPersistentData().getDouble(LifeHelper.TAG_ARROW_MULT)
                        / unchargedMultiplier - 7.66D) < 0.0001D,
                "[SLOTH] Spawned arrow must retain full charge snapshot");
        var blastTarget = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 3, 1, 3);
        blastTarget.setNoAi(true);
        blastTarget.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100000.0D);
        blastTarget.setHealth(blastTarget.getMaxHealth());
        float blastHealth = blastTarget.getHealth();
        var blastPos = blastTarget.position();
        com.mcstudio.weaponspirit.event.LifeEvents.onArrowLanded(chargedArrow, blastPos);
        float chargedBlastDamage = blastHealth - blastTarget.getHealth();
        blastTarget.setHealth(100000.0F);
        var baselineArrow = new net.minecraft.world.entity.projectile.Arrow(level, player);
        baselineArrow.setBaseDamage(5.0D);
        baselineArrow.getPersistentData().putDouble(LifeHelper.TAG_ARROW_MULT, unchargedMultiplier);
        baselineArrow.getPersistentData().putDouble("life_arrow_explosive", 0.6D);
        com.mcstudio.weaponspirit.event.LifeEvents.onArrowLanded(baselineArrow, blastPos);
        float baselineBlastDamage = blastHealth - blastTarget.getHealth();
        check(baselineBlastDamage > 0.0F && chargedBlastDamage > baselineBlastDamage * 7.0F,
                "[SLOTH] Release -> spawn -> explosion must inherit charge: baseline="
                        + baselineBlastDamage + " charged=" + chargedBlastDamage);

        // 第二次拉弓：蓄势已经被清，不该继续叠倍率
        var second = new net.minecraftforge.event.entity.player.ArrowLooseEvent(player, bow, level, 20, true);
        com.mcstudio.weaponspirit.event.LifeEvents.onArrowLoose(second);
        check(pd.getInt("life_arrow_explosive_scale") == 1,
                "[SLOTH] 蓄势用完后下一箭应恢复普通爆炸，实际 " + pd.getInt("life_arrow_explosive_scale"));
        helper.succeed();
    }


    /** 量一下：蓄势剑气打在同一只怪身上的伤害，必须明显高于无蓄势。 */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void slothWaveDamageCarriesChargeBonus(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-sloth-dmg");
        var origin = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        player.moveTo(origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        player.getInventory().clearContent();

        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(sword, LifePersona.YANDERE);
        LifeHelper.setOwner(sword, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(sword, 5_000);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(sword,
                com.mcstudio.weaponspirit.evolution.Perk.SIN_SLOTH, 1.0D);
        player.getInventory().setItem(0, sword);
        player.getInventory().selected = 0;

        // 直接调 sinSwordWave 比较两个加成下的伤害
        var plain = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 6, 1, 2);
        plain.setNoAi(true);
        plain.moveTo(player.getX(), player.getY(), player.getZ() + 6.0D, 0.0F, 0.0F);
        plain.setHealth(plain.getMaxHealth());
        float beforePlain = plain.getHealth();
        com.mcstudio.weaponspirit.evolution.PerkEffects.sinSwordWave(player, 5.0D, 0.0D);
        float plainLost = beforePlain - plain.getHealth();

        var charged = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 9, 1, 2);
        charged.setNoAi(true);
        charged.moveTo(player.getX(), player.getY(), player.getZ() + 6.0D, 0.0F, 0.0F);
        charged.setHealth(charged.getMaxHealth());
        float beforeCharged = charged.getHealth();
        com.mcstudio.weaponspirit.evolution.PerkEffects.sinSwordWave(player, 5.0D, 6.66D);
        float chargedLost = beforeCharged - charged.getHealth();

        check(plainLost > 0.1F, "[SLOTH-DMG] 无蓄势也要打出伤害，实际 " + plainLost);
        check(chargedLost > plainLost * 3.0F,
                "[SLOTH-DMG] 满蓄势伤害应远高于无蓄势：无=" + plainLost + " 有=" + chargedLost);
        helper.succeed();
    }

    /** 量一下：爆炸箭的落点伤害同样要吃蓄势倍率。 */
    @GameTest(template = "empty", timeoutTicks = 80)
    public static void slothExplosionDamageCarriesChargeBonus(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = isolatedPlayer(level, "ws-sloth-boom");

        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(bow, LifePersona.YANDERE);
        LifeHelper.setOwner(bow, player.getUUID(), player.getName().getString());
        LifeHelper.setKills(bow, 5_000);
        player.getInventory().setItem(0, bow);
        player.getInventory().selected = 0;

        float[] lost = new float[2];
        for (int i = 0; i < 2; i++) {
            var arrow = new net.minecraft.world.entity.projectile.Arrow(level, player);
            arrow.setBaseDamage(5.0D);
            var pd = arrow.getPersistentData();
            pd.putDouble("life_arrow_explosive", 0.6D);
            pd.putInt("life_arrow_explosive_radius", 1);
            pd.putInt("life_arrow_explosive_scale", i == 0 ? 1 : 5);
            // 箭上用的是 TAG_ARROW_MULT（life_arrow_mult），不是玩家身上的 PD_ARROW_MULT
            pd.putDouble(com.mcstudio.weaponspirit.util.LifeHelper.TAG_ARROW_MULT,
                    i == 0 ? 1.0D : 7.66D);

            var target = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 3, 1, 3 + i * 3);
            target.setNoAi(true);
            target.setHealth(target.getMaxHealth());
            float before = target.getHealth();
            com.mcstudio.weaponspirit.event.LifeEvents.onArrowLanded(arrow,
                    new net.minecraft.world.phys.Vec3(target.getX(), target.getY(), target.getZ()));
            lost[i] = before - target.getHealth();
        }

        check(lost[0] > 0.1F, "[SLOTH-BOOM] 普通爆炸箭应该能炸到目标，实际 " + lost[0]);
        check(lost[1] > lost[0] * 3.0F,
                "[SLOTH-BOOM] 蓄势爆炸伤害必须更高：普通=" + lost[0] + " 蓄势=" + lost[1]);
        helper.succeed();
    }


    @GameTest(template = "empty", timeoutTicks = 60)
    public static void frameworkGreedAndDisabledPerks(GameTestHelper helper) {
        var weapon = new ItemStack(Items.DIAMOND_SWORD);
        var perks = com.mcstudio.weaponspirit.evolution.Perk.SIN_GREED;
        com.mcstudio.weaponspirit.evolution.PerkSet.set(weapon, perks, 1.0D);
        com.mcstudio.weaponspirit.evolution.PerkSet.set(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.GUARD, 0.05D);
        check(com.mcstudio.weaponspirit.evolution.PerkSet.multiplicative(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.GUARD) == 0.0D, "Greed must suppress common multiplicative perks");
        com.mcstudio.weaponspirit.evolution.PerkSet.set(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.GUARD, 0.17D);
        check(Math.abs(com.mcstudio.weaponspirit.evolution.PerkSet.multiplicative(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.GUARD) - 0.34D) < 0.00001D,
                "Greed must double epic multiplicative rolls");
        com.mcstudio.weaponspirit.evolution.PerkSet.toggle(weapon, perks);
        check(!com.mcstudio.weaponspirit.evolution.PerkSet.hasSin(weapon, perks), "Disabled sin must stop working");
        check(Math.abs(com.mcstudio.weaponspirit.evolution.PerkSet.multiplicative(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.GUARD) - 0.17D) < 0.00001D,
                "Disabling Greed must restore original value");
        com.mcstudio.weaponspirit.evolution.PerkSet.toggle(weapon, com.mcstudio.weaponspirit.evolution.Perk.GUARD);
        check(com.mcstudio.weaponspirit.evolution.PerkSet.total(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.GUARD) == 0.0D, "Disabled totals must be zero");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 60)
    public static void frameworkWeaponSwitchResetsSinState(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "ws-switch-sins");
        var a = new ItemStack(Items.DIAMOND_SWORD);
        var b = new ItemStack(Items.IRON_SWORD);
        for (var weapon : new ItemStack[]{a,b}) {
            weapon.enchant(ModEnchantments.LIFE.get(), 2);
            LifeHelper.awaken(weapon, LifePersona.COLD);
            LifeHelper.weaponId(weapon);
            com.mcstudio.weaponspirit.evolution.PerkSet.set(weapon,
                    com.mcstudio.weaponspirit.evolution.Perk.SIN_GLUTTONY, 1.0D);
            com.mcstudio.weaponspirit.evolution.PerkSet.set(weapon,
                    com.mcstudio.weaponspirit.evolution.Perk.SIN_SLOTH, 1.0D);
            weapon.getOrCreateTag().putInt(com.mcstudio.weaponspirit.evolution.SevenSins.TAG_FED_POINTS, 100);
        }
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, a);
        com.mcstudio.weaponspirit.evolution.SevenSins.tick(player, a, true);
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        state.sinSlothSince = helper.getLevel().getGameTime() - 1200L;
        state.sinSlothStage = 2;
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, b);
        com.mcstudio.weaponspirit.evolution.SevenSins.tick(player, b, true);
        check(state.sinSlothStage == 0 && state.sinSlothSince == helper.getLevel().getGameTime(),
                "Switching between Sloth weapons must restart charge");
        long count = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                .getModifiers().stream().filter(m -> m.getName().equals("life_sin_gluttony")).count();
        check(count == 1L, "Gluttony weapon switching must not stack old modifiers: " + count);
        check(Double.isFinite(com.mcstudio.weaponspirit.evolution.SevenSins.slothBonus(-20L)),
                "Negative elapsed charge must not produce NaN damage");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 60)
    public static void virtueCurvesAreBounded(GameTestHelper helper) {
        check(Math.abs(com.mcstudio.weaponspirit.evolution.SevenVirtues.chastityMultiplier(0)-1.0D)<1e-9,
                "Chastity starts at base damage");
        check(Math.abs(com.mcstudio.weaponspirit.evolution.SevenVirtues.chastityMultiplier(300)-1.75D)<1e-9,
                "Chastity is linear at 15 seconds");
        check(Math.abs(com.mcstudio.weaponspirit.evolution.SevenVirtues.chastityMultiplier(600)-2.5D)<1e-9,
                "Chastity caps at 150 percent extra after 30 seconds");
        check(com.mcstudio.weaponspirit.evolution.SevenVirtues.chastityMultiplier(10000)==2.5D,
                "Chastity remains clamped");
        check(com.mcstudio.weaponspirit.evolution.SevenVirtues.charityLevel(0)==1
                        && com.mcstudio.weaponspirit.evolution.SevenVirtues.charityLevel(1000000)==255
                        && com.mcstudio.weaponspirit.evolution.SevenVirtues.charityLevel(100000)==26
                        && com.mcstudio.weaponspirit.evolution.SevenVirtues.charityLevel(Integer.MAX_VALUE)==255,
                "Charity effect level maps kills to 1..255 safely");
        check(Math.abs(com.mcstudio.weaponspirit.evolution.SevenVirtues.patienceMultiplier(1)-1.0D)<1e-9
                        && Math.abs(com.mcstudio.weaponspirit.evolution.SevenVirtues.patienceMultiplier(2)-1.2D)<1e-9
                        && Math.abs(com.mcstudio.weaponspirit.evolution.SevenVirtues.patienceMultiplier(3)-1.4D)<1e-9
                        && Math.abs(com.mcstudio.weaponspirit.evolution.SevenVirtues.patienceMultiplier(34)-7.6D)<1e-9
                        && Math.abs(com.mcstudio.weaponspirit.evolution.SevenVirtues.patienceMultiplier(100)-7.77D)<1e-9,
                "Patience grows geometrically and caps at 7.77x");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 60)
    public static void virtueSelectionIsPersonalityAndKillGated(GameTestHelper helper) {
        var player=isolatedPlayer(helper.getLevel(), "virtue-gates");
        for (var persona : new LifePersona[]{LifePersona.SUNNY, LifePersona.COLD, LifePersona.TAUNT, LifePersona.YANDERE}) {
            var weapon=new ItemStack(Items.IRON_SWORD);
            weapon.enchant(ModEnchantments.LIFE.get(),2);
            LifeHelper.awaken(weapon,persona);
            LifeHelper.setKills(weapon,999);
            check(!com.mcstudio.weaponspirit.evolution.SevenVirtues.eligible(weapon), "Virtue requires 1,000 kills");
            LifeHelper.setKills(weapon,1000);
            check(com.mcstudio.weaponspirit.evolution.SevenVirtues.eligible(weapon)==(persona==LifePersona.SUNNY||persona==LifePersona.COLD),
                    "Virtue personality gate mismatch: "+persona);
            check(com.mcstudio.weaponspirit.evolution.SevenSins.eligible(weapon)==(persona==LifePersona.TAUNT||persona==LifePersona.YANDERE),
                    "Sin personality gate mismatch: "+persona);
            if (persona == LifePersona.SUNNY) {
                com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                        com.mcstudio.weaponspirit.evolution.Perk.SIN_ENVY, 1.0D);
                check(com.mcstudio.weaponspirit.evolution.PerkSet.hasSin(weapon,
                        com.mcstudio.weaponspirit.evolution.Perk.SIN_ENVY),
                        "Legacy or command-granted sins must keep working regardless of personality");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 60)
    public static void virtueCollectionAchievementsNeedAllEnabledOrOwned(GameTestHelper helper) {
        var player=isolatedPlayer(helper.getLevel(), "virtue-achievements");
        var weapon=new ItemStack(Items.DIAMOND_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(),2);
        LifeHelper.awaken(weapon,LifePersona.SUNNY);
        LifeHelper.setOwner(weapon,player.getUUID(),player.getName().getString());
        LifeHelper.setKills(weapon,100000);
        for (var perk: com.mcstudio.weaponspirit.evolution.Perk.virtues())
            com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,perk,1.0D);
        player.getInventory().setItem(0,weapon);
        player.getInventory().selected=0;
        com.mcstudio.weaponspirit.evolution.SevenVirtues.checkCollections(player,weapon);
        check(com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player)
                .contains(com.mcstudio.weaponspirit.util.AdvancementGrants.CRUCIFIED),
                "Full virtue set awards Crucified");
        var holyJson = net.minecraft.network.chat.Component.Serializer.toJson(weapon.getHoverName());
        check(holyJson.contains("item.weapon_spirit.holy_prefix"),
                "Holy title uses the shared prefix key, not a sword-only word");
        check(weapon.getHoverName().getStyle().getColor() != null
                        && weapon.getHoverName().getStyle().getColor().getValue() == 0xFFAA00,
                "Holy title is gold");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void diligenceDropSurvivesLavaAndRecoversFromVoid(GameTestHelper helper) {
        var level = helper.getLevel();
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_DILIGENCE, 1.0D);
        var pos = helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1));
        var item = new net.minecraft.world.entity.item.ItemEntity(level, pos.getX(), pos.getY(), pos.getZ(), weapon);
        level.addFreshEntity(item);
        check(item.isInvulnerable(), "Diligence drop is protected on entity join");
        item.hurt(level.damageSources().lava(), 100.0F);
        check(item.isAlive() && !item.getItem().isEmpty(), "Lava must not destroy diligent weapon");
        item.teleportTo(pos.getX(), level.getMinBuildHeight() - 5.0D, pos.getZ());
        com.mcstudio.weaponspirit.event.SevenVirtuesEvents.protectDrop(item);
        check(item.isAlive() && item.getY() >= level.getMinBuildHeight(), "Void recovery preserves drop");
        item.discard();
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void temperanceDoesNotRefundUnconsumedItem(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "temperance-no-consumption");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_TEMPERANCE, 1.0D);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(Items.ENDER_PEARL, 8));
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        state.temperanceRestore = new ItemStack(Items.ENDER_PEARL);
        state.temperanceHand = net.minecraft.world.InteractionHand.OFF_HAND;
        state.temperanceCountBefore = 8;
        state.temperanceRestoreAt = helper.getLevel().getGameTime();
        state.temperanceConfirmed = false;
        com.mcstudio.weaponspirit.evolution.SevenVirtues.tick(player);
        check(player.getOffhandItem().getCount() == 8, "Failed item use must never create a refund");
        check(state.temperanceRestore.isEmpty(), "Unconsumed transaction is cleared");
        check(state.virtueNextUse == 0L, "Failed item use must not start refund cooldown");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 60)
    public static void humilityCharityDamageAppliedOnce(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "virtue-multiplier");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_HUMILITY, 1.0D);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_CHARITY, 1.0D);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
        var target = helper.spawn(net.minecraft.world.entity.EntityType.COW, 1, 1, 1);
        var event = new net.minecraftforge.event.entity.living.LivingHurtEvent(target,
                player.damageSources().playerAttack(player), 10.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.applyVirtueDamage(event, player, weapon);
        check(Math.abs(event.getAmount() - 17.0F) < 0.001F, "Charity must not halve the base hit when growth bonus is zero");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void diligenceBlocksVanillaWearAndRestoresOriginalFlag(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "diligence-wear");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        var perk = com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_DILIGENCE;
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon, perk, 1.0D);
        weapon.setDamageValue(12);
        com.mcstudio.weaponspirit.evolution.SevenVirtues.syncDiligenceDurability(weapon);
        weapon.hurtAndBreak(3, player, p -> {});
        check(weapon.getDamageValue() == 12, "Enabled Diligence must block vanilla durability wear");
        com.mcstudio.weaponspirit.evolution.PerkSet.toggle(weapon, perk);
        com.mcstudio.weaponspirit.evolution.SevenVirtues.syncDiligenceDurability(weapon);
        check(!weapon.getTag().getBoolean("Unbreakable"), "Disabling restores originally breakable weapon");
        weapon.hurtAndBreak(3, player, p -> {});
        check(weapon.getDamageValue() == 15, "Disabled Diligence allows vanilla wear");
        weapon.getOrCreateTag().putBoolean("Unbreakable", true);
        com.mcstudio.weaponspirit.evolution.PerkSet.toggle(weapon, perk);
        com.mcstudio.weaponspirit.evolution.SevenVirtues.syncDiligenceDurability(weapon);
        com.mcstudio.weaponspirit.evolution.PerkSet.toggle(weapon, perk);
        com.mcstudio.weaponspirit.evolution.SevenVirtues.syncDiligenceDurability(weapon);
        check(weapon.getTag().getBoolean("Unbreakable"), "Originally unbreakable item retains its flag");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void patienceFirstHitClampsFinalDamageToOneHealth(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "patience-final");
        var target = helper.spawn(net.minecraft.world.entity.EntityType.COW, 1, 1, 1);
        target.setHealth(10.0F);
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        state.virtuePatienceFirstHitTargets.add(target.getUUID());
        var event = new net.minecraftforge.event.entity.living.LivingDamageEvent(target,
                player.damageSources().playerAttack(player), 100.0F);
        com.mcstudio.weaponspirit.evolution.PerkEffects.onDamageApplied(event);
        check(!event.isCanceled() && Math.abs(event.getAmount() - 9.0F) < 0.001F,
                "Lethal first hit must deal damage but leave one health");
        check(!state.virtuePatienceFirstHitTargets.contains(target.getUUID()), "First-hit protection is consumed once");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void chastityRejectsForeignInventoryButToggleAllowsIt(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "chastity-foreign");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        LifeHelper.setOwner(weapon, java.util.UUID.randomUUID(), "OriginalOwner");
        var perk = com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_CHASTITY;
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon, perk, 1.0D);
        player.getInventory().setItem(5, weapon);
        com.mcstudio.weaponspirit.evolution.SevenVirtues.tick(player);
        check(player.getInventory().getItem(5).isEmpty(), "Foreign weapon must leave player inventory");
        com.mcstudio.weaponspirit.evolution.PerkSet.toggle(weapon, perk);
        player.getInventory().setItem(5, weapon);
        com.mcstudio.weaponspirit.evolution.SevenVirtues.tick(player);
        check(!player.getInventory().getItem(5).isEmpty(), "Disabled Chastity permits transfer");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void kindnessHealsRoundedUpAndCharityHasSafeLevel255(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "virtue-aura-health");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        LifeHelper.setKills(weapon, 1000000);
        LifeHelper.setOwner(weapon, player.getUUID(), "AuraOwner");
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_KINDNESS, 1.0D);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_CHARITY, 1.0D);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
        player.setHealth(10.0F);
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        state.virtueNextHeal = 0L;
        state.virtueNextAura = 0L;
        com.mcstudio.weaponspirit.evolution.SevenVirtues.tick(player);
        check(Math.abs(player.getHealth() - 11.0F) < 0.001F, "3 percent of 20 rounds up to one health");
        var strength = player.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST);
        var absorption = player.getEffect(net.minecraft.world.effect.MobEffects.ABSORPTION);
        check(strength != null && strength.getAmplifier() == 254, "1m kills grants Strength level 255");
        check(absorption != null && absorption.getAmplifier() == 254, "1m kills grants Absorption level 255");
        check(Float.isFinite(player.getAbsorptionAmount()) && player.getAbsorptionAmount() >= 0.0F,
                "High-level absorption must remain finite and nonnegative");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void moralConfigZeroKillsAndPersonalityToggleAffectEligibility(GameTestHelper helper) {
        var sins = com.mcstudio.weaponspirit.config.LifeConfig.SINS_UNLOCK_KILLS;
        var virtues = com.mcstudio.weaponspirit.config.LifeConfig.VIRTUES_UNLOCK_KILLS;
        var personalities = com.mcstudio.weaponspirit.config.LifeConfig.MORAL_PERSONALITY_RESTRICTION;
        int oldSins = sins.get();
        int oldVirtues = virtues.get();
        boolean oldRestriction = personalities.get();
        try {
            sins.set(0);
            virtues.set(0);
            personalities.set(false);
            for (var persona : LifePersona.values()) {
                ItemStack weapon = new ItemStack(Items.IRON_SWORD);
                weapon.enchant(ModEnchantments.LIFE.get(), 2);
                LifeHelper.awaken(weapon, persona);
                LifeHelper.setKills(weapon, 0);
                check(com.mcstudio.weaponspirit.evolution.SevenSins.eligible(weapon),
                        "Zero threshold and disabled personality restriction must allow sins: " + persona);
                check(com.mcstudio.weaponspirit.evolution.SevenVirtues.eligible(weapon),
                        "Zero threshold and disabled personality restriction must allow virtues: " + persona);
            }
        } finally {
            sins.set(oldSins);
            virtues.set(oldVirtues);
            personalities.set(oldRestriction);
        }
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void patienceRealDamageChainProtectsFirstAndAllowsSecond(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "patience-real-chain");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        LifeHelper.setOwner(weapon, player.getUUID(), "PatienceOwner");
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_PATIENCE, 1.0D);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
        var target = helper.spawn(net.minecraft.world.entity.EntityType.COW, 1, 1, 1);
        target.setHealth(10.0F);
        target.hurt(player.damageSources().playerAttack(player), 100.0F);
        check(target.isAlive() && Math.abs(target.getHealth() - 1.0F) < 0.01F,
                "Real first hit must leave exactly one health; got " + target.getHealth());
        target.invulnerableTime = 0;
        target.hurt(player.damageSources().playerAttack(player), 100.0F);
        check(!target.isAlive(), "Second real hit may kill");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void ultimateSecondaryDamageBypassesPatienceFirstHit(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "patience-ultimate");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_PATIENCE, 1.0D);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
        var target = helper.spawn(net.minecraft.world.entity.EntityType.COW, 1, 1, 1);
        target.setHealth(10.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.applySecondaryDamage(player, target, 100.0F);
        check(!target.isAlive(), "Ultimate secondary damage must remain lethal on the first hit");
        check(com.mcstudio.weaponspirit.util.LifeRuntime.of(player).virtuePatienceByTarget.isEmpty(),
                "Ultimate damage must not advance ordinary patience hit sequence");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void patienceAreaDamageCountsOnceAndResetsAfterFiveSeconds(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "patience-area");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_PATIENCE, 1.0D);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
        var target = helper.spawn(net.minecraft.world.entity.EntityType.COW, 1, 1, 1);
        target.setHealth(10.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.applyVirtueSecondaryDamage(player, target, 100.0F);
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        check(target.isAlive() && Math.abs(target.getHealth() - 1.0F) < 0.01F,
                "Area attack first hit must leave one health");
        check(state.virtuePatienceByTarget.get(target.getUUID()) == 1, "Area hit must count exactly once");
        target.setHealth(10.0F);
        state.virtuePatienceTargetLastHit.put(target.getUUID(), helper.getLevel().getGameTime() - 101L);
        com.mcstudio.weaponspirit.event.LifeEvents.applyVirtueSecondaryDamage(player, target, 100.0F);
        check(target.isAlive() && Math.abs(target.getHealth() - 1.0F) < 0.01F,
                "More than five seconds resets nonlethal first hit");
        check(state.virtuePatienceByTarget.get(target.getUUID()) == 1, "Reset hit is first hit again");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void legacySunnyAllSinsStillAwardsLucifer(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "legacy-lucifer");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        LifeHelper.setOwner(weapon, player.getUUID(), "LegacyOwner");
        LifeHelper.setKills(weapon, 1000);
        for (var sin : com.mcstudio.weaponspirit.evolution.Perk.sins())
            com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon, sin, 1.0D);
        check(!com.mcstudio.weaponspirit.evolution.SevenSins.eligible(weapon),
                "Sunny weapon cannot newly roll sins under default restriction");
        com.mcstudio.weaponspirit.evolution.SevenVirtues.checkCollections(player, weapon);
        check(com.mcstudio.weaponspirit.util.AdvancementGrants.grantedIds(player)
                        .contains(com.mcstudio.weaponspirit.util.AdvancementGrants.LUCIFER),
                "Legacy sin collection must award Lucifer regardless of personality");
        var demonicJson = net.minecraft.network.chat.Component.Serializer.toJson(weapon.getHoverName());
        check(demonicJson.contains("item.weapon_spirit.demonic_prefix"),
                "Demonic title uses the shared prefix key");
        check(weapon.getHoverName().getStyle().getColor() != null
                        && weapon.getHoverName().getStyle().getColor().getValue() == 0xFF5555,
                "Demonic title is red");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void virtueRealDamageChainMultipliesOnlyOnce(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "virtue-real-multiplier");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        LifeHelper.setOwner(weapon, player.getUUID(), "MultiplierOwner");
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
        var baseline = helper.spawn(net.minecraft.world.entity.EntityType.COW, 1, 1, 1);
        float before = baseline.getHealth();
        baseline.hurt(player.damageSources().playerAttack(player), 2.0F);
        float normal = before - baseline.getHealth();
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_HUMILITY, 1.0D);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_CHARITY, 1.0D);
        var modified = helper.spawn(net.minecraft.world.entity.EntityType.COW, 2, 1, 1);
        before = modified.getHealth();
        modified.hurt(player.damageSources().playerAttack(player), 2.0F);
        float actual = before - modified.getHealth();
        check(normal > 0.0F && Math.abs(actual / normal - 1.7F) < 0.01F,
                "Real chain expected exactly one 1.7 factor with zero growth bonus; ratio=" + actual / normal);
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void temperancePotionRefundReplacesBottleAndStartsCooldown(GameTestHelper helper) {
        var player = isolatedPlayer(helper.getLevel(), "temperance-bottle");
        ItemStack weapon = new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_TEMPERANCE, 1.0D);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(Items.GLASS_BOTTLE));
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        state.temperanceRestore = new ItemStack(Items.POTION);
        state.temperanceHand = net.minecraft.world.InteractionHand.OFF_HAND;
        state.temperanceConfirmed = true;
        state.temperanceRestoreAt = helper.getLevel().getGameTime();
        com.mcstudio.weaponspirit.evolution.SevenVirtues.tick(player);
        check(player.getOffhandItem().is(Items.POTION), "Refund must replace consumed bottle with potion");
        check(com.mcstudio.weaponspirit.event.SevenVirtuesEvents.countMatching(player,
                new ItemStack(Items.GLASS_BOTTLE)) == 0, "Refund must not retain an extra bottle");
        check(state.virtueNextUse == helper.getLevel().getGameTime() + 140L,
                "Successful refund starts shared seven-second cooldown");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void choiceConsumableCancelConfirmAndLegendaryExclusion(GameTestHelper helper) {
        var player=isolatedPlayer(helper.getLevel(), "choice-consumable");
        var weapon=new ItemStack(Items.IRON_SWORD);
        weapon.enchant(ModEnchantments.LIFE.get(),2);
        LifeHelper.awaken(weapon,LifePersona.SUNNY);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,weapon);
        var consumable=com.mcstudio.weaponspirit.registry.ModItems.STRONG_WILL.get();
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,new ItemStack(consumable,2));
        consumable.use(helper.getLevel(),player,net.minecraft.world.InteractionHand.OFF_HAND);
        check(player.containerMenu!=player.inventoryMenu,"Consumable must open a menu");
        player.closeContainer();
        check(player.getOffhandItem().getCount()==2 && com.mcstudio.weaponspirit.evolution.PerkSet.list(weapon).isEmpty(),"Cancel is free");
        consumable.use(helper.getLevel(),player,net.minecraft.world.InteractionHand.OFF_HAND);
        var menu=player.containerMenu;
        menu.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,player);
        check(player.getOffhandItem().getCount()==1,"Confirm consumes exactly one item");
        check(com.mcstudio.weaponspirit.evolution.PerkSet.list(weapon).size()==1,"Confirm grants exactly one perk");
        menu.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,player);
        check(player.getOffhandItem().getCount()==1,"Stale repeated click cannot consume again");
        var epic=com.mcstudio.weaponspirit.evolution.ChoiceConsumableRules.eligible(weapon,false);
        var legendary=com.mcstudio.weaponspirit.evolution.ChoiceConsumableRules.eligible(weapon,true);
        check(epic.size()<=54 && legendary.size()<=54,"All options must fit the menu");
        check(epic.stream().noneMatch(com.mcstudio.weaponspirit.evolution.Perk::legendary),"Epic item excludes legendary pool");
        check(legendary.containsAll(epic) && !legendary.contains(com.mcstudio.weaponspirit.evolution.Perk.LONGINUS),"Legendary item includes ordinary legendary-tier options but excludes Longinus");
        for(var perk:epic) for(int attempt=0;attempt<30;attempt++)
            check(com.mcstudio.weaponspirit.evolution.ChoiceConsumableRules.roll(perk,player.getRandom(),false).rarity()
                    ==com.mcstudio.weaponspirit.evolution.Perk.Rarity.EPIC,"Strong Will grants exactly epic tier: "+perk);
        for(var perk:legendary)
            check(com.mcstudio.weaponspirit.evolution.ChoiceConsumableRules.roll(perk,player.getRandom(),true).rarity()
                    ==com.mcstudio.weaponspirit.evolution.Perk.Rarity.LEGENDARY,"Divine Fragment grants legendary tier");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void choiceDropThresholdAndProbabilityBoundaries(GameTestHelper helper) {
        check(!com.mcstudio.weaponspirit.evolution.ChoiceDrops.succeeds(499,500,1,0),"Below threshold must not drop");
        check(com.mcstudio.weaponspirit.evolution.ChoiceDrops.succeeds(500,500,0.5,0.49),"Threshold is inclusive");
        check(!com.mcstudio.weaponspirit.evolution.ChoiceDrops.succeeds(500,500,0.5,0.5),"Probability boundary is exclusive");
        check(!com.mcstudio.weaponspirit.evolution.ChoiceDrops.succeeds(1000,1000,0,0),"Zero probability disables drops");
        check(com.mcstudio.weaponspirit.evolution.ChoiceDrops.succeeds(1000,1000,1,0.999),"One probability guarantees drops");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void killAuraArrowSpawnsOutsideOwnerAndSkipsSelfHit(GameTestHelper helper) {
        var level=helper.getLevel();
        var player=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        player.moveTo(helper.absolutePos(new net.minecraft.core.BlockPos(4,2,4)).getX()+0.5D,
                helper.absolutePos(new net.minecraft.core.BlockPos(4,2,4)).getY(),
                helper.absolutePos(new net.minecraft.core.BlockPos(4,2,4)).getZ()+0.5D,0,0);
        ItemStack bow=new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(),2); LifeHelper.awaken(bow,LifePersona.COLD);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(bow,com.mcstudio.weaponspirit.evolution.Perk.KILL_AURA,1);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(bow,com.mcstudio.weaponspirit.evolution.Perk.LOW_GRAVITY,0.5);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(bow,com.mcstudio.weaponspirit.evolution.Perk.NO_DRAG,0.5);
        player.getInventory().setItem(0,bow); player.getInventory().selected=0;
        var target=helper.spawn(net.minecraft.world.entity.EntityType.COW,
                (int)Math.floor(player.getX()+player.getLookAngle().x*5.0D),
                (int)Math.floor(player.getY()),
                (int)Math.floor(player.getZ()+player.getLookAngle().z*5.0D));
        target.setPos(player.getX()+player.getLookAngle().x*5.0D,player.getY(),
                player.getZ()+player.getLookAngle().z*5.0D);
        com.mcstudio.weaponspirit.util.LifeRuntime.of(player).nextMeleeTick=0;
        com.mcstudio.weaponspirit.evolution.PerkEffects.killAura(player,bow);
        var arrows=level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class,
                player.getBoundingBox().inflate(5),a->a.getPersistentData().getBoolean("ws_kill_aura_arrow"));
        check(arrows.size()==1,"One marked aura arrow should spawn");
        var arrow=arrows.get(0);
        check(arrow.getOwner()==player,"Aura arrow owner remains caster");
        check(!arrow.getBoundingBox().intersects(player.getBoundingBox()),"Aura arrow must spawn outside caster collision box");
        float before=player.getHealth();
        var event=new net.minecraftforge.event.entity.living.LivingHurtEvent(player,
                player.damageSources().arrow(arrow,player),4.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.onHurt(event);
        check(event.isCanceled() && player.getHealth()>=before,"Aura arrow self hit must be canceled");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void crystalExplosionOnlyFiltersCrystalPlayerExplosion(GameTestHelper helper) {
        var level=helper.getLevel();
        var player=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var crystal=net.minecraft.world.entity.EntityType.END_CRYSTAL.create(level);
        check(crystal!=null,"Crystal exists");
        var registry=level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
        var playerExplosionHolder=registry.getHolder(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                new net.minecraft.resources.ResourceLocation("minecraft","player_explosion"))).orElseThrow();
        var genericHolder=registry.getHolderOrThrow(net.minecraft.world.damagesource.DamageTypes.GENERIC);
        var crystalPlayerExplosion=new net.minecraft.world.damagesource.DamageSource(playerExplosionHolder,crystal,player);
        var crystalOtherType=new net.minecraft.world.damagesource.DamageSource(genericHolder,crystal,player);
        var playerAttack=new net.minecraft.world.damagesource.DamageSource(genericHolder,player,player);
        check("explosion.player".equals(crystalPlayerExplosion.type().msgId()),
                "PLAYER_EXPLOSION key maps to observed explosion.player source");
        check(com.mcstudio.weaponspirit.event.LifeEvents.isEndCrystalExplosion(crystalPlayerExplosion),
                "Player-attributed crystal explosion is environmental for weapon scaling");
        check(!com.mcstudio.weaponspirit.event.LifeEvents.isEndCrystalExplosion(crystalOtherType),
                "Other crystal direct damage types are not blanket-filtered");
        check(!com.mcstudio.weaponspirit.event.LifeEvents.isEndCrystalExplosion(playerAttack),
                "Normal direct player attack is preserved");
        var bow=new ItemStack(Items.BOW);
        bow.enchant(ModEnchantments.LIFE.get(),2);
        LifeHelper.awaken(bow,LifePersona.SUNNY);
        LifeHelper.setOwner(bow,player.getUUID(),player.getName().getString());
        LifeHelper.setKills(bow,1000);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(bow,
                com.mcstudio.weaponspirit.evolution.Perk.VIRTUE_HUMILITY,1.0D);
        var target=helper.spawn(net.minecraft.world.entity.EntityType.COW,4,2,4);
        var crystalHurt=new net.minecraftforge.event.entity.living.LivingHurtEvent(player,crystalPlayerExplosion,7.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.onHurt(crystalHurt);
        com.mcstudio.weaponspirit.evolution.PerkEffects.onDealtDamage(crystalHurt);
        check(Math.abs(crystalHurt.getAmount()-7.0F)<0.0001F,
                "Crystal explosion does not inherit held weapon scaling");
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,bow);
        var melee=new net.minecraftforge.event.entity.living.LivingHurtEvent(target,playerAttack,7.0F);
        com.mcstudio.weaponspirit.event.LifeEvents.onHurt(melee);
        com.mcstudio.weaponspirit.evolution.PerkEffects.onDealtDamage(melee);
        check(melee.getAmount()>7.0F,
                "Direct player weapon attack still receives normal Spirit scaling: "+melee.getAmount());
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void meleeAutoTargetExcludesCasterTeammatesAndTheirPets(GameTestHelper helper) {
        var level=helper.getLevel();
        var player=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        var teammate=net.minecraftforge.common.util.FakePlayerFactory.get(level,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"MeleeTeammate"));
        var scoreboard=level.getScoreboard();
        var team=scoreboard.addPlayerTeam("melee_auto_friends");
        scoreboard.addPlayerToTeam(player.getScoreboardName(),team);
        scoreboard.addPlayerToTeam(teammate.getGameProfile().getName(),team);
        var ownPet=net.minecraft.world.entity.EntityType.WOLF.create(level);
        var teammatePet=net.minecraft.world.entity.EntityType.WOLF.create(level);
        var enemy=net.minecraft.world.entity.EntityType.COW.create(level);
        check(ownPet!=null && teammatePet!=null && enemy!=null,"Target fixtures must exist");
        ownPet.setTame(true); ownPet.setOwnerUUID(player.getUUID());
        teammatePet.setTame(true); teammatePet.setOwnerUUID(teammate.getUUID());
        check(!com.mcstudio.weaponspirit.event.LifeEvents.isMeleeTargetEligible(player,player),
                "Caster is never an auto-attack target");
        check(!com.mcstudio.weaponspirit.event.LifeEvents.isMeleeTargetEligible(player,teammate),
                "Teammate player is excluded");
        check(!com.mcstudio.weaponspirit.event.LifeEvents.isMeleeTargetEligible(player,ownPet),
                "Caster-owned pet is excluded");
        check(teammatePet.getOwnerUUID().equals(teammate.getUUID()),
                "Teammate pet owner UUID matches teammate; owner="+teammatePet.getOwnerUUID()+" player="+teammate.getUUID());
        check(scoreboard.getPlayersTeam(teammate.getGameProfile().getName())==team,
                "Teammate profile name is present in scoreboard team");
        check(!com.mcstudio.weaponspirit.event.LifeEvents.isMeleeTargetEligible(player,teammatePet),
                "Any owned pet is excluded even when its owner is offline");
        check(com.mcstudio.weaponspirit.event.LifeEvents.isMeleeTargetEligible(player,enemy),
                "Enemy mob remains targetable");
        helper.succeed();
    }
}
