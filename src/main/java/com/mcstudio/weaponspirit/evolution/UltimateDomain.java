package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.event.LifeEvents;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * 大招「领域」：不再是放一下就结束，而是在一段时间内每秒结算一次。
 *
 * 规格（阳光近战「黎明怒号」为模板，其余 7 个同构）：
 *  - 视觉：释放时替换天空底色，阳光系还会在东边升起一个巨大的半日；
 *  - 友军（主人 + 带宠物标签的生物，病娇只认主人与宠物）：每秒回血 = 攻击力 × (25% + 5%·阶段)，
 *    溢出部分转成原版「伤害吸收」的额外生命；
 *  - 敌方：范围内所有敌方持续获得「虚弱」，持续时间 30 秒 + 2 秒·阶段，等级 阶段/2；
 *  - 半径、持续时间、百分比、buff 等级全部随阶段提升。
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = com.mcstudio.weaponspirit.LifeEnchant.MOD_ID, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.FORGE)
public final class UltimateDomain {

    /** 领域半径：10 格起步，每阶 +1。 */
    public static int radius(int stage) {
        return 10 + Math.max(0, stage);
    }

    /** 领域持续时间：8 秒 + 2 秒/阶。 */
    public static int durationTicks(int stage) {
        return (8 + 2 * Math.max(0, stage)) * 20;
    }

    /** 每秒治疗量 = 攻击力 × (25% + 5%/阶)。 */
    public static float healPerSecond(double attack, int stage) {
        return (float) (Math.max(0.0D, attack) * (0.25D + 0.05D * Math.max(0, stage)));
    }

    /** 敌方减益持续时间：30 秒 + 2 秒/阶，高冷再乘 1.5（控场更久）。 */
    public static int enemyDebuffTicks(int stage) {
        return (30 + 2 * Math.max(0, stage)) * 20;
    }

    public static int enemyDebuffTicks(int stage, LifePersona persona) {
        int base = enemyDebuffTicks(stage);
        return persona == LifePersona.COLD ? (int) (base * 1.5D) : base;
    }

    /** 只有阳光和高冷是「领域」（持续结算）；傲娇和病娇是单次爆发。 */
    public static boolean isDomain(LifePersona persona) {
        return persona == LifePersona.SUNNY || persona == LifePersona.COLD;
    }

    /** 每秒持续伤害：阳光领域完全不造成伤害，高冷很轻，傲娇/病娇（单次）另有算法。 */
    public static double dotPerSecond(double attack, int stage, LifePersona persona) {
        return UltimateNumbers.dps(attack, stage, persona);
    }

    /**
     * 单次爆发的伤害 = 领域「每秒伤害」× 12。
     * 注意不是「领域总伤害 × 12」——那是旧规则，会让爆发强得离谱。
     */
    public static double burstDamage(double attack, int stage, LifePersona persona) {
        return UltimateNumbers.burstTotal(attack, stage, persona);
    }

    /** 每秒持续伤害的性格倍率（现在统一由 {@link UltimateNumbers} 提供，避免两处漂移）。 */
    public static double dotMultiplier(LifePersona persona) {
        return UltimateNumbers.damageFactor(persona);
    }

    /** 友军治疗的倍率：阳光最会奶，傲娇偏增伤，高冷偏抗性，病娇只护主人。 */
    public static double healMultiplier(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> 1.0D;
            case TAUNT -> 0.4D;
            case COLD -> 0.5D;
            case YANDERE -> 1.2D;
        };
    }

    /** 敌方减益等级（虚弱用）：阶段/2，最高 IV。 */
    public static int enemyAmp(int stage) {
        return Math.min(4, Math.max(0, stage) / 2);
    }

    /** 友军增益等级：阶段/2，最高 III。 */
    public static int allyAmp(int stage) {
        return Math.min(3, Math.max(0, stage) / 2);
    }

    public static String name(LifePersona persona, boolean bow) {
        return switch (persona) {
            case SUNNY -> bow ? "日轮箭雨" : "黎明怒号";
            case TAUNT -> bow ? "穿心之矢" : "血怒狂斩";
            case COLD -> bow ? "冰封万里" : "霜狱囚笼";
            case YANDERE -> bow ? "锁心蚀魂" : "挚爱之刃";
        };
    }

    /** 每次结算的敌方减益（8 套各不同，但结构一致：一个主要减益 + 一个持续伤害/减速）。 */
    private static MobEffect enemyEffect(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> MobEffects.WEAKNESS;
            case TAUNT -> MobEffects.WEAKNESS;
            case COLD -> MobEffects.MOVEMENT_SLOWDOWN;
            case YANDERE -> MobEffects.WEAKNESS;
        };
    }

    private static MobEffect allyEffect(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> MobEffects.DAMAGE_BOOST;
            case TAUNT -> MobEffects.DAMAGE_BOOST;
            case COLD -> MobEffects.DAMAGE_RESISTANCE;
            case YANDERE -> MobEffects.DAMAGE_BOOST;
        };
    }

    /** 友军判定：主人、主人名下的宠物、模组友方标记、（非病娇时）同队伍玩家。 */
    public static boolean isAlly(ServerPlayer owner, LifePersona persona, LivingEntity entity) {
        if (entity == owner) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && owner.getUUID().equals(ownable.getOwnerUUID())) {
            return true; // 主人名下的宠物
        }
        if (entity.getPersistentData().getBoolean("life_friendly")) {
            return true;
        }
        if (persona == LifePersona.YANDERE) {
            return false; // 病娇眼里只有主人和宠物
        }
        return entity instanceof ServerPlayer other && other.isAlliedTo(owner);
    }

    public static boolean isDomainEnemy(ServerPlayer owner, LifePersona persona, LivingEntity entity) {
        return entity != owner && entity.isAlive() && !entity.isSpectator() && !isAlly(owner, persona, entity);
    }

    // ------------------------------------------------------------------ 释放

    public static void cast(ServerPlayer player, ItemStack weapon, LifePersona persona, boolean bow,
                            int stage, double attack) {
        // 阳光 / 高冷在重做后变成「有形状的持续物」：光柱阵、浮游炮（见 UltimateField）
        if (persona == LifePersona.SUNNY || persona == LifePersona.COLD) {
            if (player.level() instanceof ServerLevel castLevel) {
                com.mcstudio.weaponspirit.fx.UltimateFx.playCast(castLevel, player.position(), persona, bow, stage);
            }
            UltimateField.VisualPlan plan = persona == LifePersona.SUNNY
                    ? UltimateField.castSunny(player, bow, stage, attack)
                    : UltimateField.castCold(player, bow, stage, attack);
            UltimateField.sendVisuals(player, persona, plan);
            return;
        }

        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        state.domainPersona = persona;
        state.domainBow = bow;
        state.domainStage = stage;
        state.domainAttack = attack;
        state.domainEndTick = now + durationTicks(stage);
        state.domainNextPulse = now; // 释放瞬间就结算第一次
        state.domainWeaponId = LifeHelper.weaponIdOrNull(weapon);

        if (player.level() instanceof ServerLevel castLevel) {
            com.mcstudio.weaponspirit.fx.UltimateFx.playCast(castLevel, player.position(), persona, bow, stage);
        }
        burst(player, persona, bow, stage);
        // 病娇专属开场：弓箭在命中点开一个黑洞，近战劈出一道山岳剑气
        if (persona == LifePersona.YANDERE) {
            if (bow) {
                // 第 51 期：还原为「施法瞬间、按固定距离」触发（命中触发试了几版仍不稳，按用户要求回退）
                spawnBlackHole(player, impactPoint(player));
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 1.0F, 0.5F);
            } else {
                cleaveSlash(player, stage, attack);
            }
        }
        com.mcstudio.weaponspirit.net.LifeNetwork.sendUltimateFx(player, persona, bow, durationTicks(stage));
    }

    // ------------------------------------------------------------------ 单次爆发（傲娇 / 病娇）

    /** 单次大招：一次性结算，数值是同级领域总伤害的 12 倍。 */
    public static void burstCast(ServerPlayer player, ItemStack weapon, LifePersona persona, boolean bow,
                                 int stage, double attack) {
        double damage = burstDamage(attack, stage, persona);
        if (persona == LifePersona.TAUNT) {
            if (bow) {
                tauntShot(player, stage, damage);
            } else {
                tauntSlam(player, stage, damage);
            }
        } else if (persona == LifePersona.YANDERE) {
            if (bow) {
                // 与 cast() 一致：固定距离触发（用户要求回退）
                spawnBlackHole(player, impactPoint(player));
                yandereShot(player, stage, damage);
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 1.0F, 0.5F);
            } else {
                cleaveSlash(player, stage, damage);
            }
        }
        // 一次性演出：锚定在施法瞬间的位置与朝向，lifeTicks 用完立刻消失。
        // 寿命给够一点（近战 22 tick / 弓箭 30 tick）：太短会和“第一帧还没亮起”叠在一起，看起来像没放。
        Vec3 look = player.getLookAngle();
        int lifeTicks = bow ? 30 : 22;
        com.mcstudio.weaponspirit.net.LifeNetwork.sendUltimateFx(player, persona, bow, lifeTicks, stage,
                java.util.List.of(), 0,
                (float) look.x, (float) look.y, (float) look.z, lifeTicks, true);
    }

    /** 傲娇近战「血怒斩」：一圈重劈 + 击退 + 虚弱。 */
    private static void tauntSlam(ServerPlayer player, int stage, double damage) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        double r = radius(stage);
        int amp = enemyAmp(stage);
        int debuffTicks = enemyDebuffTicks(stage, LifePersona.TAUNT);

        // 第 30 期：傲娇近战只挖**面朝方向**，脚下地形保留（用户要求）
        if (terrainsBreakable(player)) {
            int budget = com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreakLimit();
            net.minecraft.world.phys.Vec3 look = player.getLookAngle();
            net.minecraft.world.phys.Vec3 forward = new net.minecraft.world.phys.Vec3(look.x, 0.0D, look.z);
            if (forward.lengthSqr() < 1.0E-4D) {
                forward = new net.minecraft.world.phys.Vec3(1.0D, 0.0D, 0.0D);
            }
            forward = forward.normalize();
            int dug = carveCrater(level, player.position().add(forward.scale(3.2D)),
                    Math.max(2.6D, r * 0.55D), 2, 1, budget);
            if (!TAUNT_TERRAIN_LOGGED) {
                TAUNT_TERRAIN_LOGGED = true;
                com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info(
                        "[weapon_spirit] 傲娇近战地形破坏：broken={} pos={}", dug, player.blockPosition());
            }
        } else {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateDomain.257.0"))
                    .withStyle(net.minecraft.ChatFormatting.GRAY), true);
        }
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(r), e -> isDomainEnemy(player, LifePersona.TAUNT, e))) {
            LifeEvents.applySecondaryDamage(player, victim, (float) damage);
            victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, debuffTicks, amp, true, false, true));
            Vec3 push = victim.position().subtract(player.position()).normalize().scale(1.1D);
            victim.push(push.x, 0.45D, push.z);
            victim.hurtMarked = true;
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1.0D, player.getZ(),
                120, r * 0.8D, 0.8D, r * 0.8D, 0.0D);
        level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0D, player.getZ(),
                240, r * 0.9D, 1.0D, r * 0.9D, 0.6D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.5F, 0.5F);
    }

    /** 傲娇弓箭「穿心之矢」：大范围穿透光束，1 秒内分 5 次结算，并且劈开地形。 */
    private static void tauntShot(ServerPlayer player, int stage, double damage) {
        Vec3 start = player.getEyePosition();
        Vec3 dir = player.getLookAngle().normalize();
        double halfWidth = 3.0D + 0.35D * stage;
        double length = 80.0D + 4.0D * stage; // 第 46 期：射程翻倍（用户要求）
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BEAM_VOLLEYS.add(new BeamVolley(level.dimension(), start, dir, length, halfWidth,
                damage / 5.0D, 5, level.getGameTime() + 4L, player.getUUID(), stage));
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.6F, 0.6F);
    }

    /** 分段结算的光束：每 4 tick 打一次，共 5 次；第一次顺带劈地形。 */
    public record BeamVolley(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
                             Vec3 origin, Vec3 direction, double length, double halfWidth,
                             double damagePerHit, int hitsLeft, long nextHit, UUID ownerId, int stage) {
    }

    private static final List<BeamVolley> BEAM_VOLLEYS = new java.util.concurrent.CopyOnWriteArrayList<>();

    public static int activeBeams() {
        return BEAM_VOLLEYS.size();
    }

    private static void tickBeamVolleys(ServerLevel level, long now) {
        for (BeamVolley volley : BEAM_VOLLEYS) {
            if (!volley.dimension().equals(level.dimension())) {
                continue;
            }
            if (volley.hitsLeft() <= 0) {
                BEAM_VOLLEYS.remove(volley);
                continue;
            }
            if (now < volley.nextHit()) {
                continue;
            }
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(volley.ownerId());
            Vec3 end = volley.origin().add(volley.direction().scale(volley.length()));

            if (volley.hitsLeft() == 5 && com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreaksBlocks()) {
                breakAlongBeam(level, volley.origin(), volley.direction(), volley.length(),
                        volley.halfWidth(), com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreakLimit());
            }

            net.minecraft.world.phys.AABB area =
                    new net.minecraft.world.phys.AABB(volley.origin(), end).inflate(volley.halfWidth() + 1.0D);
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area,
                    e -> e.isAlive() && !e.isSpectator()
                            && !e.getUUID().equals(volley.ownerId()))) {
                if (distanceToRay(victim.position(), volley.origin(), volley.direction(), volley.length())
                        <= volley.halfWidth()) {
                    LifeEvents.applySecondaryDomainDamage(owner, victim, (float) volley.damagePerHit());
                }
            }

            // 光束可视化
            int steps = (int) (volley.length() * 2);
            for (int i = 0; i <= steps; i++) {
                Vec3 point = volley.origin().add(volley.direction().scale(volley.length() * i / steps));
                level.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 2, 0.12D, 0.12D, 0.12D, 0.01D);
            }
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, end.x, end.y, end.z, 20, 0.8D, 0.8D, 0.8D, 0.0D);

            BEAM_VOLLEYS.remove(volley);
            if (volley.hitsLeft() > 1) {
                BEAM_VOLLEYS.add(new BeamVolley(volley.dimension(), volley.origin(), volley.direction(),
                        volley.length(), volley.halfWidth(), volley.damagePerHit(), volley.hitsLeft() - 1,
                        now + 4L, volley.ownerId(), volley.stage()));
            }
        }
    }

    /** 点到射线的距离（用于判断是否在光束宽度内）。 */
    private static double distanceToRay(Vec3 point, Vec3 origin, Vec3 direction, double maxLength) {
        double along = point.subtract(origin).dot(direction);
        double clamped = Math.max(0.0D, Math.min(maxLength, along));
        return point.distanceTo(origin.add(direction.scale(clamped)));
    }

    /** 沿光束劈开地形。 */
    private static void breakAlongBeam(ServerLevel level, Vec3 origin, Vec3 dir, double length,
                                       double halfWidth, int budget) {
        int broken = 0;
        Vec3 lateral = new Vec3(-dir.z, 0.0D, dir.x);
        lateral = lateral.lengthSqr() < 1.0E-6D ? new Vec3(1.0D, 0.0D, 0.0D) : lateral.normalize();
        for (double step = 0.0D; step <= length && broken < budget; step += 1.0D) {
            Vec3 axis = origin.add(dir.scale(step));
            for (double offset = -halfWidth * 0.5D; offset <= halfWidth * 0.5D; offset += 1.0D) {
                Vec3 point = axis.add(lateral.scale(offset));
                for (int dy = -1; dy <= 1; dy++) {
                    net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(
                            point.x, point.y + dy, point.z);
                    if (!level.isLoaded(pos)) {
                        continue;
                    }
                    var state = level.getBlockState(pos);
                    if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) {
                        continue;
                    }
                    level.destroyBlock(pos, false);
                    broken++;
                    if (broken >= budget) {
                        return;
                    }
                }
            }
        }
    }

    /** 病娇弓箭「锁心箭」：单体毁灭一击（黑洞另行生成）。 */
    private static void yandereShot(ServerPlayer player, int stage, double damage) {
        UltimateManager.beam(player, 44.0D, 1.2D, damage, ParticleTypes.SOUL, 6, victim -> {
            victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
                    enemyDebuffTicks(stage, LifePersona.YANDERE), enemyAmp(stage), true, false, true));
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 2, true, false, true));
        });
    }

    // ------------------------------------------------------------------ 病娇：黑洞 / 劈山剑气

    /** 黑洞：记录在世界里，每 tick 吸怪 + 定时真伤，伴随螺旋粒子。 */
    public record Hole(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
                       Vec3 center, long endTick, UUID ownerId) {
    }

    private static final List<Hole> HOLES = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** 黑洞吸力半径：客户端特效盘面约 5.2 格，效果范围**略大于**特效范围（7 格）。 */
    public static final double HOLE_PULL_RADIUS = 14.0D; // 第 49 期：牵引范围加强约一倍
    /** 黑洞啃地形的半径（比吸力小一圈，避免把脚下整块地面抽空）。 */
    public static final double HOLE_BREAK_RADIUS = 3.2D;
    /** 每个黑洞每 tick 最多啃几块方块（防止一瞬间炸出大坑）。 */
    private static final int HOLE_BREAK_PER_TICK = 8;

    public static void spawnBlackHole(ServerPlayer player, Vec3 center) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        HOLES.add(new Hole(level.dimension(), center, level.getGameTime() + 200L, player.getUUID()));
        com.mcstudio.weaponspirit.net.LifeNetwork.sendBlackHole(player, center.x, center.y, center.z, 200);
        level.sendParticles(ParticleTypes.PORTAL, center.x, center.y + 1.0D, center.z, 240, 1.6D, 1.6D, 1.6D, 0.4D);
        level.sendParticles(ParticleTypes.SQUID_INK, center.x, center.y + 1.0D, center.z, 80, 1.0D, 1.0D, 1.0D, 0.05D);
    }

    public static int activeHoles() {
        return HOLES.size();
    }

    /** 黑洞把范围内的方块一块块啃掉（受 `enableBreakBlocks` 开关控制，不掉落物品）。 */
    private static void holeEatBlocks(ServerLevel level, Hole hole) {
        if (!com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreaksBlocks()) {
            return;
        }
        // 施法者可以在面板里单独关掉地形破坏
        var holeOwner = hole.ownerId() == null ? null
                : level.getServer().getPlayerList().getPlayer(hole.ownerId());
        if (holeOwner != null && com.mcstudio.weaponspirit.util.LifeHelper.terrainFxDisabled(holeOwner)) {
            return;
        }
        int broken = 0;
        double radius = HOLE_BREAK_RADIUS;
        var origin = net.minecraft.core.BlockPos.containing(hole.center());
        int r = (int) Math.ceil(radius);
        for (int dx = -r; dx <= r && broken < HOLE_BREAK_PER_TICK; dx++) {
            for (int dy = -r; dy <= r && broken < HOLE_BREAK_PER_TICK; dy++) {
                for (int dz = -r; dz <= r && broken < HOLE_BREAK_PER_TICK; dz++) {
                    var pos = origin.offset(dx, dy, dz);
                    if (pos.distSqr(origin) > radius * radius || !level.isLoaded(pos)) {
                        continue;
                    }
                    var state = level.getBlockState(pos);
                    if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) {
                        continue; // 空气与不可破坏方块（基岩等）
                    }
                    level.destroyBlock(pos, false);
                    broken++;
                }
            }
        }
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onLevelTick(net.minecraftforge.event.TickEvent.LevelTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END
                || !(event.level instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        // 多拍演出必须有人推进：之前 UltimateFx.tick 从来没被调用过，+3/+8/+14 的拍子永远不响。
        com.mcstudio.weaponspirit.fx.UltimateFx.tick(level, now);
        // 阳光光柱：落地 / 每秒结算 / 到期回收
        UltimateField.tickPillars(level, now);

        if (HOLES.isEmpty() && BEAM_VOLLEYS.isEmpty()) {
            return;
        }
        if (!BEAM_VOLLEYS.isEmpty()) {
            tickBeamVolleys(level, now);
        }
        for (Hole hole : HOLES) {
            if (!hole.dimension().equals(level.dimension())) {
                continue;
            }
            if (now >= hole.endTick()) {
                HOLES.remove(hole);
                continue;
            }
            double radius = HOLE_PULL_RADIUS;

            // 1) 活体：往中心拽，每 10 tick 掉一次血
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                    new net.minecraft.world.phys.AABB(hole.center(), hole.center()).inflate(radius),
                    e -> e.isAlive() && !e.isSpectator()
                            && !e.getUUID().equals(hole.ownerId())
                            && !e.getPersistentData().getBoolean("life_friendly"))) {
                Vec3 pull = hole.center().subtract(victim.position());
                double distance = pull.length();
                if (distance > 0.35D) {
                    // 越近吸力越强：1.0 格内几乎定住，外圈只是被拖拽
                    double strength = 0.22D + 0.5D * (1.0D - Math.min(1.0D, distance / radius));
                    victim.setDeltaMovement(pull.normalize().scale(strength));
                    victim.hurtMarked = true;
                }
                if (now % 10L == 0L) {
                    ServerPlayer owner = level.getServer().getPlayerList().getPlayer(hole.ownerId());
                    LifeEvents.applySecondaryDomainDamage(owner, victim, 6.0F);
                }
            }

            // 2) 掉落物 / 经验球：只吸不吞（用户要求保留掉落物，经验球也要被吸）
            for (net.minecraft.world.entity.item.ItemEntity item : level.getEntitiesOfClass(
                    net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(hole.center(), hole.center()).inflate(radius),
                    e -> e.isAlive())) {
                Vec3 pull = hole.center().subtract(item.position());
                double distance = pull.length();
                double strength = 0.30D + 0.45D * (1.0D - Math.min(1.0D, distance / radius));
                // 贴到中心就悬在那儿（不再 discard，物品不会被黑洞吃掉）
                item.setDeltaMovement(distance < 0.8D ? pull.scale(0.55D) : pull.normalize().scale(strength));
                item.hurtMarked = true;
            }
            for (net.minecraft.world.entity.ExperienceOrb orb : level.getEntitiesOfClass(
                    net.minecraft.world.entity.ExperienceOrb.class,
                    new net.minecraft.world.phys.AABB(hole.center(), hole.center()).inflate(radius),
                    e -> e.isAlive())) {
                Vec3 pull = hole.center().subtract(orb.position());
                double distance = pull.length();
                double strength = 0.32D + 0.50D * (1.0D - Math.min(1.0D, distance / radius));
                orb.setDeltaMovement(distance < 0.8D ? pull.scale(0.55D) : pull.normalize().scale(strength));
                orb.hurtMarked = true;
            }

            // 3) 地形：慢慢把周围啃掉（可配置关闭）
            if (now % 3L == 0L) {
                holeEatBlocks(level, hole);
            }

            level.sendParticles(ParticleTypes.PORTAL, hole.center().x, hole.center().y + 1.0D, hole.center().z,
                    18, 1.2D, 1.2D, 1.2D, 0.25D);
            // 视觉交给客户端贴图渲染（LifeClientBlackHole）。
            // 这里不再生成任何粒子：DUST / SOUL_FIRE_FLAME 都是方形贴图，
            // 撒在黑洞周围就会变成一堆「动态方片」，这是之前方片感的根源。
        }
    }

    /** 病娇的黑色粒子（1.20.1 没有纯黑粒子，用可染色的 DUST 调成近黑）。 */
    private static final net.minecraft.core.particles.DustParticleOptions BLACK_DUST =
            new net.minecraft.core.particles.DustParticleOptions(
                    new org.joml.Vector3f(0.04F, 0.02F, 0.06F), 1.6F);

    /** 剑气长度：14 格起步，每阶 +4（阶段 6 时 38 格）。 */
    public static double cleaveLength(int stage) {
        return 14.0D + 4.0D * Math.max(0, stage);
    }

    /** 剑气半宽：3.2 格起步，每阶 +0.4。 */
    public static double cleaveHalfWidth(int stage) {
        return 3.2D + 0.4D * Math.max(0, stage);
    }

    /**
     * 黑洞的三层表现：
     *  1. 视界：中心一团近黑的高密度尘，边缘用紫色微光描边（“吞噬一切”的球）；
     *  2. 吸积盘：贴着赤道面旋转的渐变尘环，内外两层反向旋转；
     *  3. 光线扭曲：视界外侧两圈细环（END_ROD）随相位呼吸，模拟被引力弯折的光。
     */
    private static void renderBlackHole(ServerLevel level, Hole hole, long now) {
        Vec3 center = hole.center();
        double phase = (now % 120L) / 120.0D * Math.PI * 2.0D;

        // 1) 视界（黑球）
        level.sendParticles(BLACK_DUST, center.x, center.y + 1.0D, center.z, 26, 0.55D, 0.55D, 0.55D, 0.0D);
        level.sendParticles(ParticleTypes.SQUID_INK, center.x, center.y + 1.0D, center.z, 8, 0.5D, 0.5D, 0.5D, 0.0D);
        // 边缘微光
        level.sendParticles(new net.minecraft.core.particles.DustColorTransitionOptions(
                        new org.joml.Vector3f(0.45F, 0.10F, 0.60F),
                        new org.joml.Vector3f(0.95F, 0.75F, 1.00F), 1.2F),
                center.x, center.y + 1.0D, center.z, 12, 0.75D, 0.75D, 0.75D, 0.0D);

        // 2) 吸积盘：内外两层反向旋转
        for (int layer = 0; layer < 2; layer++) {
            double radius = layer == 0 ? 2.6D : 3.6D;
            double spin = (layer == 0 ? phase : -phase * 0.7D);
            int points = layer == 0 ? 22 : 16;
            for (int i = 0; i < points; i++) {
                double angle = spin + i * (Math.PI * 2.0D / points);
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                double y = center.y + 1.0D + Math.sin(angle * 2.0D) * 0.08D * (layer + 1);
                level.sendParticles(new net.minecraft.core.particles.DustColorTransitionOptions(
                                new org.joml.Vector3f(0.85F, 0.55F, 1.00F),
                                new org.joml.Vector3f(0.20F, 0.05F, 0.25F), 1.4F),
                        x, y, z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            }
        }

        // 3) 光线扭曲：两圈呼吸的细环
        for (int ring = 0; ring < 2; ring++) {
            double radius = 1.5D + ring * 0.35D + Math.sin(phase * 2.0D + ring) * 0.12D;
            int points = 18;
            for (int i = 0; i < points; i++) {
                double angle = i * (Math.PI * 2.0D / points);
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                level.sendParticles(ParticleTypes.END_ROD, x, center.y + 1.0D, z, 1, 0.01D, 0.01D, 0.01D, 0.0D);
            }
        }

        // 被吸入的碎屑：从外圈向中心收束
        for (int i = 0; i < 6; i++) {
            double angle = phase * 3.0D + i * 1.05D;
            double radius = 5.0D - ((now + i * 7L) % 40L) * 0.1D;
            level.sendParticles(ParticleTypes.PORTAL,
                    center.x + Math.cos(angle) * radius, center.y + 1.0D + Math.sin(angle) * 0.4D,
                    center.z + Math.sin(angle) * radius, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
    }
    /** 劈山剑气：沿视线劈出一道长条冲击；会劈开地形（可配置），关掉时穿墙。 */
    /** 地形破坏总闸：全局配置开 + 玩家没在面板里关掉。 */
    private static boolean terrainsBreakable(ServerPlayer player) {
        return com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreaksBlocks()
                && !com.mcstudio.weaponspirit.util.LifeHelper.terrainFxDisabled(player);
    }

    /** 病娇近战地形破坏只打一条日志，方便排查“有没有真的挖”。 */
    private static boolean TERRAIN_LOGGED;
    /** 傲娇近战同理。 */
    private static boolean TAUNT_TERRAIN_LOGGED;

    /**
     * 以 center 为中心挖一个圆柱形浅坑（不掉落物品）。
     * 傲娇近战与病娇近战共用；返回值是实际破坏的方块数。
     */
    private static int carveCrater(ServerLevel level, Vec3 center, double radius, int down, int up, int budget) {
        int broken = 0;
        if (budget <= 0 || radius <= 0.0D) {
            return 0;
        }
        var origin = net.minecraft.core.BlockPos.containing(center);
        int r = (int) Math.ceil(radius);
        for (int dx = -r; dx <= r && broken < budget; dx++) {
            for (int dz = -r; dz <= r && broken < budget; dz++) {
                if (Math.sqrt((double) dx * dx + (double) dz * dz) > radius) {
                    continue;
                }
                for (int dy = -down; dy <= up && broken < budget; dy++) {
                    var pos = origin.offset(dx, dy, dz);
                    if (!level.isLoaded(pos)) {
                        continue;
                    }
                    var state = level.getBlockState(pos);
                    if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) {
                        continue;
                    }
                    level.destroyBlock(pos, false);
                    broken++;
                }
            }
        }
        return broken;
    }

    private static void cleaveSlash(ServerPlayer player, int stage, double damage) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 look = player.getLookAngle().normalize();
        double length = cleaveLength(stage);
        double halfWidth = cleaveHalfWidth(stage);

        int broken = 0;
        if (terrainsBreakable(player)) {
            int budget = com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreakLimit();
            /*
             * 第 15 期修正：朝天/朝地挥砍时原来的轴是「往天上」的，什么方块也扫不到
             * （用户测不出地形破坏，这是主因）。现在：
             *  1. 先把轴压平成水平方向，保证“往哪砍都挖脚下的地”；
             *  2. 施法者脚下额外炸一个半径 2.5 的坑，保证近战大招一定有可见地形破坏。
             */
            Vec3 flat = new Vec3(look.x, 0.0D, look.z);
            if (flat.lengthSqr() < 1.0E-4D) {
                float yaw = player.getYRot();
                flat = new Vec3(-Math.sin(Math.toRadians(yaw)), 0.0D, Math.cos(Math.toRadians(yaw)));
            }
            flat = flat.normalize();
            Vec3 lateralDir = new Vec3(-flat.z, 0.0D, flat.x).normalize();

            // 1) 施法者脚下的坑（半径 2.5，向下 2 格）
            broken += carveCrater(level, player.position(), 2.5D, 2, 1, budget - broken);

            // 2) 沿水平轴挖一条沟
            for (double step = 0.0D; step <= length && broken < budget; step += 0.6D) {
                Vec3 axis = player.position().add(flat.scale(step));
                for (double offset = -halfWidth * 0.6D; offset <= halfWidth * 0.6D; offset += 0.6D) {
                    Vec3 point = axis.add(lateralDir.scale(offset));
                    for (int dy = -2; dy <= 3; dy++) {
                        net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(
                                point.x, point.y + dy, point.z);
                        if (!level.isLoaded(pos)) {
                            continue;
                        }
                        var state = level.getBlockState(pos);
                        if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) {
                            continue; // 空气与不可破坏方块（基岩等）跳过
                        }
                        level.destroyBlock(pos, false); // 不掉落，避免刷屏
                        broken++;
                        if (broken >= budget) {
                            break;
                        }
                    }
                }
            }
        }
        if (!TERRAIN_LOGGED) {
            TERRAIN_LOGGED = true;
            com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info(
                    "[weapon_spirit] 病娇近战地形破坏：enabled={} broken={} dim={} pos={}",
                    com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreaksBlocks(), broken,
                    level.dimension().location(), player.blockPosition());
        }
        if (!com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreaksBlocks()) {
            // 用户“测不出地形破坏”的头号原因：配置里关掉了。给一句话，别让人对着地面猜。
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateDomain.257.0"))
                    .withStyle(net.minecraft.ChatFormatting.GRAY), true);
        }

        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(length + 3.0D + halfWidth),
                e -> e.isAlive() && e != player && !e.isSpectator())) {
            Vec3 to = victim.position().subtract(player.position());
            double along = to.dot(look);
            if (along < 0.0D || along > length) {
                continue;
            }
            Vec3 lateral = to.subtract(look.scale(along));
            if (lateral.length() > halfWidth) {
                continue;
            }
            // 不做视线遮挡判定：关掉方块破坏时剑气本来就该穿墙
            LifeEvents.applySecondaryDamage(player, victim, (float) damage);
            victim.push(look.x * 1.4D, 0.7D, look.z * 1.4D);
            victim.hurtMarked = true;
        }

        int steps = (int) (length * 3.0D);
        for (int i = 0; i <= steps; i++) {
            Vec3 point = player.position().add(look.scale(i / 3.0D)).add(0.0D, 1.1D, 0.0D);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y, point.z,
                    2 + stage / 2, 0.6D, 0.6D, 0.6D, 0.0D);
            // 病娇的剑气是纯黑的：黑尘 + 墨汁 + 烟
            level.sendParticles(BLACK_DUST, point.x, point.y, point.z, 3 + stage / 2, 0.4D, 0.4D, 0.4D, 0.0D);
            level.sendParticles(ParticleTypes.SQUID_INK, point.x, point.y, point.z,
                    1 + stage / 3, 0.3D, 0.3D, 0.3D, 0.01D);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.6F, 0.5F);
    }

    /** 释放瞬间的演出。 */
    private static void burst(ServerPlayer player, LifePersona persona, boolean bow, int stage) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        double r = radius(stage) * 0.6D;
        switch (persona) {
            case SUNNY -> {
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(),
                        200, r, 0.6D, r, 0.12D);
                level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.4D, player.getZ(),
                        60, r * 0.6D, 0.8D, r * 0.6D, 0.0D);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.1F);
            }
            case TAUNT -> {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1.0D, player.getZ(),
                        90, r, 0.6D, r, 0.0D);
                level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0D, player.getZ(),
                        180, r, 0.8D, r, 0.5D);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.4F, 0.6F);
            }
            case COLD -> {
                level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0D, player.getZ(),
                        240, r, 1.2D, r, 0.03D);
                level.sendParticles(ParticleTypes.ITEM_SNOWBALL, player.getX(), player.getY() + 1.0D, player.getZ(),
                        90, r, 0.8D, r, 0.1D);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2F, 0.5F);
            }
            case YANDERE -> {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0D, player.getZ(),
                        200, r, 1.2D, r, 0.03D);
                level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 1.0D, player.getZ(),
                        60, r * 0.7D, 0.8D, r * 0.7D, 0.02D);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.6F, 1.5F);
            }
        }
        if (bow) {
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, player.getX(), player.getY() + 1.2D, player.getZ(),
                    120, r, 0.9D, r, 0.35D);
        }
    }

    /** 每秒结算一次：友军回血/增益、敌方减益与持续伤害。 */
    public static void pulse(ServerPlayer player, int stage, double attack, LifePersona persona, boolean bow) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        double r = radius(stage);
        float heal = healPerSecond(attack, stage) * (float) healMultiplier(persona);
        int debuffTicks = enemyDebuffTicks(stage, persona);
        int amp = enemyAmp(stage);
        int allyAmp = allyAmp(stage);
        MobEffect enemyEffect = enemyEffect(persona);
        MobEffect allyEffect = allyEffect(persona);
        double dot = dotPerSecond(attack, stage, persona);

        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(r), e -> e.isAlive() && !e.isSpectator());
        // 主人自己也算友军：之前把 e != player 过滤掉了，导致“在领域里不掉血却回不了血”
        float cap = absorptionCap(attack);
        if (isAlly(player, persona, player)) {
            healWithOverflow(player, heal, cap);
        }
        for (LivingEntity entity : nearby) {
            if (isAlly(player, persona, entity)) {
                healWithOverflow(entity, heal, cap);
                if (allyEffect != null && allyAmp >= 0) {
                    entity.addEffect(new MobEffectInstance(allyEffect, 100, allyAmp, true, false, true));
                }
                if (entity instanceof ServerPlayer ally) {
                    level.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getY() + 1.6D, ally.getZ(),
                            6, 0.4D, 0.4D, 0.4D, 0.0D);
                }
            } else {
                // 敌方：一律上「攻击力降低」（原版虚弱），阳光领域只做这个，不造成任何伤害
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, debuffTicks, amp, true, false, true));
                if (persona == LifePersona.COLD) {
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, debuffTicks,
                            Math.min(4, amp + 1), true, false, true));
                    entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, debuffTicks,
                            Math.min(4, amp + 1), true, false, true));
                    entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 60));
                }
                if (dot > 0.0D) {
                    LifeEvents.applySecondaryDomainDamage(player, entity, (float) dot);
                }
            }
        }

        com.mcstudio.weaponspirit.fx.UltimateFx.domainTick(level, player.position(), persona, r, level.getGameTime());
        // 地面光环 + 火把级光源（1.20.1 没原版光源方块，用临时的不可见发光方块实现）
        level.sendParticles(switch (persona) {
            case SUNNY -> ParticleTypes.END_ROD;
            case TAUNT -> ParticleTypes.CRIT;
            case COLD -> ParticleTypes.SNOWFLAKE;
            case YANDERE -> ParticleTypes.SOUL;
        }, player.getX(), player.getY() + 0.2D, player.getZ(),
                (int) (40 + r * 4), r * 0.8D, 0.15D, r * 0.8D, 0.02D);
        com.mcstudio.weaponspirit.registry.ModBlocks.lightRing(level, player.getUUID(),
                player.blockPosition(), (int) Math.min(r, 12.0D), 2);
    }

    /** 吸收上限：20 点基础上限 + 10% 攻击力（攻击力越高，溢出的额外生命越厚）。 */
    public static float absorptionCap(double attack) {
        return (float) (20.0D + 0.10D * Math.max(0.0D, attack));
    }

    /** 回血，溢出转成伤害吸收（额外生命）：4 点 = 吸收 I，上限 20 + 10% 攻击力。 */
    public static void healWithOverflow(LivingEntity entity, float amount) {
        healWithOverflow(entity, amount, absorptionCap(0.0D));
    }

    public static void healWithOverflow(LivingEntity entity, float amount, float absorptionCap) {
        if (amount <= 0.0F || !entity.isAlive()) {
            return;
        }
        float before = entity.getHealth();
        float max = entity.getMaxHealth();
        float healed = Math.max(0.0F, Math.min(max - before, amount));
        if (healed > 0.0F) {
            entity.setHealth(before + healed);
            if (entity instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                    && serverPlayer.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.HEART,
                        serverPlayer.getX(), serverPlayer.getY() + 1.6D, serverPlayer.getZ(),
                        4, 0.4D, 0.4D, 0.4D, 0.0D);
            }
        }
        float overflow = amount - healed;
        if (overflow >= 1.0F) {
            int maxAmplifier = Math.max(0, (int) (absorptionCap / 4.0F) - 1);
            int wanted = Math.min(maxAmplifier, (int) (overflow / 4.0F));
            MobEffectInstance current = entity.getEffect(MobEffects.ABSORPTION);
            int amplifier = current == null ? wanted : Math.max(current.getAmplifier(), wanted);
            amplifier = Math.min(amplifier, maxAmplifier);
            entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, amplifier, true, false, true));
        }
    }

    /** 领域是否还在持续；时间到就清理。 */
    public static boolean active(ServerPlayer player, long now) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (state.domainPersona == null) {
            return false;
        }
        if (now >= state.domainEndTick) {
            clear(player);
            return false;
        }
        return true;
    }

    public static void clear(ServerPlayer player) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (player.level() instanceof ServerLevel level) {
            com.mcstudio.weaponspirit.registry.ModBlocks.clear(level, player.getUUID());
        }
        // 光柱留在世界里也不会自己消失，这里一并撤掉（灯交给 ModBlocks）
        UltimateField.clear(player.getUUID());
        state.domainPersona = null;
        state.domainEndTick = 0L;
        state.domainNextPulse = 0L;
        state.domainWeaponId = null;
    }

    /** 由 LifeEvents 每 tick 调用。 */
    public static void tick(ServerPlayer player, long now) {
        if (!active(player, now)) {
            return;
        }
        LifeRuntime.State state = LifeRuntime.of(player);
        // 高冷：浮游炮自己开火（每秒齐射一次）
        if (state.domainPersona == LifePersona.COLD) {
            UltimateField.tickCold(player, state, now);
            return;
        }
        // 阳光：光柱由 LevelTickEvent 结算，这里什么都不用做
        if (state.domainPersona == LifePersona.SUNNY) {
            return;
        }
        if (now >= state.domainNextPulse) {
            state.domainNextPulse = now + 20L;
            pulse(player, state.domainStage, state.domainAttack, state.domainPersona, state.domainBow);
        }
    }

    private UltimateDomain() {
    }
    /** 命中点：有锁定目标就落在目标身上，否则沿视线取 20 格。 */
    private static Vec3 impactPoint(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        var hit = player.pick(20.0D, 0.0F, false);
        if (hit instanceof net.minecraft.world.phys.EntityHitResult entityHit) {
            return entityHit.getEntity().position();
        }
        if (hit instanceof net.minecraft.world.phys.BlockHitResult blockHit) {
            return blockHit.getLocation();
        }
        return eye.add(look.scale(20.0D));
    }

    /** 病娇弓箭「锁心蚀魂」：一道灵魂光束 + 凋零。 */}
