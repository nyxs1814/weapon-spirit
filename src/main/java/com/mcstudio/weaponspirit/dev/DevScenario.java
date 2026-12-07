package com.mcstudio.weaponspirit.dev;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.enchant.ModEnchantments;
import com.mcstudio.weaponspirit.event.LifePanel;
import com.mcstudio.weaponspirit.evolution.UltimateManager;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 开发者布景（仅服务端、仅 {@code -Dvessel.capture=true} 时启用）。
 *
 * 代替玩家的手：进世界后自动发一把「器灵」武器、灌满杀敌数，然后
 * **近战四种性格 → 弓箭四种性格** 依次释放大招，让 {@link DevCapture} 每一种都有东西可拍。
 *
 * 第 4 期重做后八种形态各不一样（光柱阵 / 日轮箭雨 / 浮游炮近战 / 浮游炮弓箭 /
 * 紫色裂隙近战 / 紫色裂隙远程 / 切空剑气 / 黑洞），所以布景必须跑满 8 次大招。
 * 日志统一用 ASCII 标签，方便在日志里 grep。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID)
public final class DevScenario {

    /** 布景开关：默认开，{@code -Dvessel.captureScenario=false} 可只留截图。 */
    private static final boolean SCENARIO_ON =
            !"false".equalsIgnoreCase(System.getProperty("vessel.captureScenario", "true"));

    private static final boolean ENABLED =
            "true".equalsIgnoreCase(System.getProperty("vessel.capture", "false"));

    private static ServerPlayer player;
    private static int elapsed;
    private static int step;
    private static boolean EVER_LOGGED;

    private DevScenario() {
    }

    @SubscribeEvent
    public static void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!ENABLED || !(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }
        player = serverPlayer;
        elapsed = 0;
        step = 0;
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: player joined, scenario armed");
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!EVER_LOGGED) {
            EVER_LOGGED = true;
            LifeEnchant.LOGGER.info("[weapon_spirit] dev: tick hook alive, enabled={}", ENABLED);
        }
        if (!ENABLED || player == null) {
            return;
        }
        // -Dvessel.captureScenario=false：只留截图器，不跑布景（单独看某个特效时用）
        if (!SCENARIO_ON) {
            return;
        }
        elapsed++;
        // t=2 先把人送到开阔天空下：室内取景会把光柱、日轮、乌云全部挡住，什么都看不出来
        if (elapsed == 2) {
            prepareOpenStage();
            return;
        }
        // t=60 丢一把「器灵 + 忠诚」武器出去，t=200 检查它有没有自己飞回背包（忠诚回流探针）
        if (elapsed == 60) {
            dropLoyaltyProbe();
            return;
        }
        if (elapsed == 200) {
            checkLoyaltyProbe();
            return;
        }
        // t=210 用真实玩家验一遍铁砧重铸（用户报“不生效”，自动化 FakePlayer 测不出真实配置差异）
        if (elapsed == 210) {
            probeAnvil();
            return;
        }
        // t=260 验投掷三叉戟吃不吃近战加成（真实弹射物 + 真实事件链）
        if (elapsed == 260) {
            probeTridentThrow();
            return;
        }
        if (elapsed == 300) {
            checkTridentThrow();
            return;
        }        // t=40 发武器，之后每 30 tick 推进一步
        if (elapsed == 40) {
            giveWeapon(true);
            return;
        }
        if (elapsed < 70 || (elapsed - 70) % 30 != 0) {
            return;
        }
        step++;
        switch (step) {
            case 1 -> {
                LifePanel.send(player);
                LifeEnchant.LOGGER.info("[weapon_spirit] dev: panel step {}", step);
            }
            // 近战四连：阳光光柱阵 → 傲娇紫色裂隙 → 高冷浮游炮 → 病娇切空
            case 2 -> castMelee("sunny", LifePersona.SUNNY);
            case 3 -> castMelee("taunt", LifePersona.TAUNT);
            case 4 -> castMelee("cold", LifePersona.COLD);
            case 5 -> castMelee("yandere", LifePersona.YANDERE);
            // 弓箭四连：日轮箭雨 → 紫色长裂隙 → 浮游炮点射 → 黑洞
            case 6 -> castRanged("sunny", LifePersona.SUNNY);
            case 7 -> castRanged("taunt", LifePersona.TAUNT);
            case 8 -> castRanged("cold", LifePersona.COLD);
            case 9 -> castRanged("yandere", LifePersona.YANDERE);
            default -> {
            }
        }
    }

    /** 投掷三叉戟探针：真实 ThrownTrident + 真实事件链，验证是否吃到近战加成。 */
    private static void probeTridentThrow() {
        try {
            ItemStack trident = new ItemStack(Items.TRIDENT);
            trident.enchant(ModEnchantments.LIFE.get(), 2);
            LifeHelper.awaken(trident, com.mcstudio.weaponspirit.util.LifePersona.TAUNT);
            LifeHelper.setKills(trident, 5_000);
            LifeHelper.setOwner(trident, player.getUUID(), player.getName().getString());
            player.getInventory().setItem(0, trident);
            player.getInventory().selected = 0;

            // 目标：悬空僵尸（关掉重力，避免在开发世界里掉下去摔死导致探针无效）
            net.minecraft.world.entity.LivingEntity mob = new net.minecraft.world.entity.monster.Zombie(player.level());
            net.minecraft.world.phys.Vec3 look = player.getLookAngle().normalize();
            mob.moveTo(player.getX() + look.x * 4.0D, player.getY(), player.getZ() + look.z * 4.0D, 0.0F, 0.0F);
            mob.setNoGravity(true);
            ((net.minecraft.world.entity.Mob) mob).setPersistenceRequired();
            player.level().addFreshEntity(mob);
            tridentProbeMobId = mob.getUUID();
            tridentProbeBefore = mob.getHealth();
            LifeEnchant.LOGGER.info("[weapon_spirit] dev: trident probe target={} hp={}",
                    mob.blockPosition(), mob.getHealth());

            // 真实弹射物：从眼睛射向目标
            var thrown = new net.minecraft.world.entity.projectile.ThrownTrident(player.level(), player,
                    trident.copy());
            thrown.setPos(player.getX(), player.getEyeY() - 0.2D, player.getZ());
            net.minecraft.world.phys.Vec3 dir = mob.getEyePosition()
                    .subtract(player.getEyePosition()).normalize();
            thrown.shoot(dir.x, dir.y, dir.z, 2.5F, 0.0F);
            player.level().addFreshEntity(thrown);
            LifeEnchant.LOGGER.info("[weapon_spirit] dev: trident probe thrown");
        } catch (Throwable throwable) {
            LifeEnchant.LOGGER.error("[weapon_spirit] dev: trident probe threw", throwable);
        }
    }

    private static void checkTridentThrow() {
        if (tridentProbeMobId == null || !(player.level() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }
        var entity = level.getEntity(tridentProbeMobId);
        if (!(entity instanceof net.minecraft.world.entity.LivingEntity mob)) {
            LifeEnchant.LOGGER.info("[weapon_spirit] dev: trident probe mob gone");
            return;
        }
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: trident probe hp {} -> {} (damage={})",
                tridentProbeBefore, mob.getHealth(), tridentProbeBefore - mob.getHealth());
        tridentProbeMobId = null;
    }

    private static java.util.UUID tridentProbeMobId;
    private static float tridentProbeBefore;

    /** 铁砧重铸探针：用真实 ServerPlayer 走一遍 AnvilUpdateEvent，日志里看能不能产出。 */
    private static void probeAnvil() {
        try {
            ItemStack broken = new ItemStack(Items.IRON_SWORD);
            broken.enchant(ModEnchantments.LIFE.get(), 2);
            broken.setDamageValue(broken.getMaxDamage());
            ItemStack fragment = LifeHelper.createFragment(broken);

            var essenceEvent = new net.minecraftforge.event.AnvilUpdateEvent(
                    fragment.copy(),
                    new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.SOUL_ESSENCE.get(), 3),
                    "", 0, player);
            com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(essenceEvent);
            ItemStack essenceOut = essenceEvent.getOutput();
            LifeEnchant.LOGGER.info("[weapon_spirit] dev: anvil essence out={} damage={} cost={} materials={}",
                    essenceOut == null ? "null" : essenceOut.getDescriptionId(),
                    essenceOut == null ? -1 : essenceOut.getDamageValue(),
                    essenceEvent.getCost(), essenceEvent.getMaterialCost());

            var humanityEvent = new net.minecraftforge.event.AnvilUpdateEvent(
                    fragment.copy(),
                    new ItemStack(com.mcstudio.weaponspirit.registry.ModItems.HUMANITY.get()),
                    "", 0, player);
            com.mcstudio.weaponspirit.event.LifeEvents.onAnvil(humanityEvent);
            ItemStack humanityOut = humanityEvent.getOutput();
            LifeEnchant.LOGGER.info("[weapon_spirit] dev: anvil humanity out={} damage={} cost={} materials={}",
                    humanityOut == null ? "null" : humanityOut.getDescriptionId(),
                    humanityOut == null ? -1 : humanityOut.getDamageValue(),
                    humanityEvent.getCost(), humanityEvent.getMaterialCost());
        } catch (Throwable throwable) {
            LifeEnchant.LOGGER.error("[weapon_spirit] dev: anvil probe threw", throwable);
        }
    }

    /** 忠诚回流探针：丢出去的那把武器（用武器 UUID 认，避免和手里那把混淆）。 */
    private static java.util.UUID loyaltyProbeId;

    /**
     * 丢一把「器灵 + 忠诚」的武器到地上。
     *
     * 只是为了在日志里留下 `dev: loyalty probe dropped/returned` 两行 ——
     * 自动化测试里 FakePlayer 不在玩家列表里，忠诚回流的每 tick 逻辑根本不会被触发，
     * 所以这条链路只能靠真实客户端跑一遍来验。
     */
    private static void dropLoyaltyProbe() {
        ItemStack probe = new ItemStack(Items.IRON_SWORD);
        probe.enchant(ModEnchantments.LIFE.get(), 2);
        probe.enchant(ModEnchantments.LOYALTY.get(), 1);
        LifeHelper.awaken(probe, LifePersona.SUNNY);
        LifeHelper.setOwner(probe, player.getUUID(), player.getGameProfile().getName());
        loyaltyProbeId = LifeHelper.weaponId(probe);
        player.drop(probe.copy(), false);
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: loyalty probe dropped id={}", loyaltyProbeId);
    }

    private static void checkLoyaltyProbe() {
        if (loyaltyProbeId == null) {
            return;
        }
        boolean inInventory = false;
        for (ItemStack stack : player.getInventory().items) {
            if (LifeHelper.isLifeWeapon(stack) && loyaltyProbeId.equals(LifeHelper.weaponIdOrNull(stack))) {
                inInventory = true;
                break;
            }
        }
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: loyalty probe returned={} (id={})",
                inInventory, loyaltyProbeId);
    }

    /** 把人送到高空、铺一小块石台、摆正视角并放晴 —— 只为“能把特效拍清楚”。 */
    private static void prepareOpenStage() {
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }
        double x = Math.floor(player.getX()) + 0.5D;
        double z = Math.floor(player.getZ()) + 0.5D;
        int y = 176; // 抬到地形之上、云层之下：光柱/光束/黑洞都不会被山挡住

        // 9×9 石台（只在空气处铺，不覆盖既有建筑）
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                var pos = new net.minecraft.core.BlockPos((int) x + dx, y - 1, (int) z + dz);
                if (!level.isLoaded(pos) || !level.isEmptyBlock(pos)) {
                    continue;
                }
                level.setBlockAndUpdate(pos, stone);
            }
        }
        level.setDayTime(1000L);           // 正午偏前，天空最亮
        level.setWeatherParameters(6000, 0, false, false);
        float yaw = 0.0F;
        float pitch = -14.0F;              // 稍微俯视平台与前方空域，特效全在画面里
        player.connection.teleport(x, y, z, yaw, pitch);
        player.setYRot(yaw);
        player.setXRot(pitch);
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: open stage ready at {} {} {}", x, y, z);
    }

    private static void castMelee(String tag, LifePersona persona) {
        giveWeaponIfNeeded(true);
        setPersona(persona);
        LifeRuntime.of(player).ultimateReady.clear(); // 布景要连发八次，冷却在这里没意义
        boolean cast = UltimateManager.trigger(player, player.getMainHandItem());
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: melee {} cast={} stage={} kills={}", tag, cast,
                com.mcstudio.weaponspirit.util.LifeStage.of(LifeHelper.kills(player.getMainHandItem()),
                        LifeHelper.level(player.getMainHandItem())),
                LifeHelper.kills(player.getMainHandItem()));
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: ultimate step {} -> {}", step, cast);
    }

    private static void castRanged(String tag, LifePersona persona) {
        giveWeaponIfNeeded(false);
        setPersona(persona);
        LifeRuntime.of(player).ultimateReady.clear();
        boolean cast = UltimateManager.trigger(player, player.getMainHandItem());
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: ranged {} cast={}", tag, cast);
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: ultimate step {} -> {}", step, cast);
    }

    /** 主手是不是想要的那种武器（近战 = 剑，远程 = 弓）？不是就重发一把。 */
    private static void giveWeaponIfNeeded(boolean melee) {
        ItemStack held = player.getMainHandItem();
        boolean isBow = held.getItem() instanceof net.minecraft.world.item.BowItem;
        if (LifeHelper.isLifeWeapon(held) && isBow != melee) {
            return;
        }
        giveWeapon(melee);
    }

    private static void giveWeapon(boolean melee) {
        ItemStack weapon = new ItemStack(melee ? Items.DIAMOND_SWORD : Items.BOW);
        weapon.enchant(ModEnchantments.LIFE.get(), 2);
        LifeHelper.awaken(weapon, LifePersona.SUNNY);
        // 阶段 = 万杀以上（2 级附魔再 +1 阶），浮游炮 / 光柱数量都在高档位，特效最容易看出差别
        LifeHelper.setKills(weapon, 40_000);
        LifeHelper.setOwner(weapon, player.getUUID(), player.getGameProfile().getName());
        // 灌几条词条，方便看列表排版
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.VOID_EDGE, 0.25D);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.SWORD_WAVE, 0.4D);
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.LONGINUS, 0.15D);

        // 目标 1 号：当前手持槽；再塞一把到背包，方便验证面板 / 病娇规则
        player.getInventory().setItem(0, weapon);
        player.getInventory().selected = 0;
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: weapon given, melee={} kills={} persona={}",
                melee, LifeHelper.kills(weapon), LifeHelper.persona(weapon));
    }

    private static void setPersona(LifePersona persona) {
        ItemStack held = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(held)) {
            LifeEnchant.LOGGER.warn("[weapon_spirit] dev: main hand is not a life weapon");
            return;
        }
        LifeHelper.setPersona(held, persona);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: persona {}", persona.name());
    }
}
