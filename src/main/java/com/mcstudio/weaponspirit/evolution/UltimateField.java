package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.event.LifeEvents;
import com.mcstudio.weaponspirit.net.LifeNetwork;
import com.mcstudio.weaponspirit.registry.ModBlocks;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 持续型大招的实体化形态（第 4 期重做）：
 *
 * <ul>
 *   <li><b>阳光</b>「黎明怒号 / 日轮箭雨」—— 光柱。近战在脚下一圈落下 6 道，弓箭先朝天一箭
 *       再在前方目标区落下 8 道。光柱是**世界里真实存在的东西**（位置、半径、落地时刻、存活时长），
 *       每秒结算一次：柱内敌人被压制（虚弱 + 减速），柱内友军持续回血（溢出转伤害吸收）+ 力量。
 *       阳光仍然**不造成任何伤害**（纯辅助定位不变）。</li>
 *   <li><b>高冷</b>「霜狱囚笼 / 冰封万里」—— 浮游炮。幻化出武器的半透明副本绕身漂浮，
 *       数量和总输出都随阶段提升；近战贴脸劈砍（5.5 格），弓箭点射（24 格）。</li>
 * </ul>
 *
 * 数值全部来自 {@link UltimateNumbers}，与傲娇 / 病娇共用同一条基准曲线。
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(
        modid = com.mcstudio.weaponspirit.LifeEnchant.MOD_ID,
        bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.FORGE)
public final class UltimateField {

    // ------------------------------------------------------------------ 数据结构

    /** 一道光柱。落地前只画下落的束，落地后每秒结算。 */
    public static final class Pillar {
        final ResourceKey<Level> dimension;
        /** 跟随型光柱（阳光近战）会每 tick 更新到施法者脚下，所以不是 final。 */
        Vec3 pos;
        final long landTick;
        final long endTick;
        final double radius;
        final UUID ownerId;
        final int stage;
        /** true = 跟着施法者走（阳光近战）；false = 施法瞬间定死（远程箭雨）。 */
        final boolean follow;
        /** 跟随型光柱记住施法者实体（FakePlayer 不在玩家列表里，靠 UUID 找不到）。 */
        ServerPlayer ownerRef;
        boolean lit;
        long nextPulse;

        Pillar(ResourceKey<Level> dimension, Vec3 pos, long landTick, long endTick,
               double radius, UUID ownerId, int stage) {
            this(dimension, pos, landTick, endTick, radius, ownerId, stage, false);
        }

        Pillar(ResourceKey<Level> dimension, Vec3 pos, long landTick, long endTick,
               double radius, UUID ownerId, int stage, boolean follow) {
            this.dimension = dimension;
            this.pos = pos;
            this.landTick = landTick;
            this.endTick = endTick;
            this.radius = radius;
            this.ownerId = ownerId;
            this.stage = stage;
            this.follow = follow;
            this.nextPulse = landTick;
        }
    }

    /** 交给客户端画的一份光柱计划（偏移量相对施法者位置）。 */
    public record PillarPlan(double dx, double dy, double dz, double radius, int delayTicks) {
    }

    /** 交出去的视觉计划：光柱列表 + 浮游炮数量 + 阶段。 */
    public record VisualPlan(int stage, boolean bow, List<PillarPlan> pillars, int funnelCount) {
        public static VisualPlan ofFunnels(int stage, boolean bow) {
            return new VisualPlan(stage, bow, List.of(), UltimateNumbers.funnelCount(stage));
        }
    }

    private static final List<Pillar> PILLARS = new CopyOnWriteArrayList<>();

    /** 调试 / GameTest 用的计数器：落地了几次、结算了几次（排查“光柱没生效”时一眼就看出卡在哪一步）。 */
    private static int landCount;
    private static int pulseCount;

    public static int landCount() {
        return landCount;
    }

    public static int pulseCount() {
        return pulseCount;
    }

    public static void resetCounters() {
        landCount = 0;
        pulseCount = 0;
        lastPulseSeen = -1;
        lastPulseEnemies = -1;
    }

    /** 最近一次光柱结算里“看到几个实体 / 判定了几个敌人”。排查光柱不生效时最关键的两个数。 */
    private static int lastPulseSeen = -1;
    private static int lastPulseEnemies = -1;

    public static int lastPulseSeen() {
        return lastPulseSeen;
    }

    public static int lastPulseEnemies() {
        return lastPulseEnemies;
    }

    private UltimateField() {
    }

    /** 供 GameTest / 调试查询：当前世界里的光柱数量。 */
    public static int activePillars() {
        return PILLARS.size();
    }

    /** 供 GameTest / 调试查询：世界里所有光柱的位置。 */
    public static java.util.List<Vec3> pillarPositions() {
        java.util.List<Vec3> out = new java.util.ArrayList<>(PILLARS.size());
        for (Pillar pillar : PILLARS) {
            out.add(pillar.pos);
        }
        return out;
    }

    /** 供 GameTest / 调试查询：指定位置附近的光柱数量。 */
    public static int pillarsNear(Vec3 center, double range) {
        int count = 0;
        for (Pillar pillar : PILLARS) {
            if (pillar.pos.distanceTo(center) <= range) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------------ 阳光：光柱

    /** 释放阳光光柱阵，返回给客户端用的视觉计划。 */
    public static VisualPlan castSunny(ServerPlayer player, boolean bow, int stage, double attack) {
        if (!(player.level() instanceof ServerLevel level)) {
            return VisualPlan.ofFunnels(stage, bow);
        }
        long now = level.getGameTime();
        int count = UltimateNumbers.pillarCount(stage, bow);
        double radius = UltimateNumbers.pillarRadius(stage);
        // 弓箭：光柱落在前方目标区（抬头射出去）；近战：围自己一圈
        Vec3 center = bow ? sunnyRainCenter(player) : player.position();
        double ring = UltimateNumbers.pillarRingRadius(stage, bow);

        /*
         * 远程「日轮箭雨」第 14 期改版：
         *  - 光柱不再围着施法者/落点摆成一个规整的环，而是**依次落到附近的生物脚下**；
         *  - 位置在施法瞬间就定死（世界坐标），施法者之后怎么跑都不会牵动它们；
         *  - 数量由阶段决定（见 UltimateNumbers#pillarCount）。
         * 附近生物不够时用落点周围的散点补位，避免“只有 2 只怪就只落 2 道光柱”。
         */
        List<net.minecraft.world.entity.LivingEntity> victims = new ArrayList<>();
        if (bow) {
            victims.addAll(level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    player.getBoundingBox().inflate(28.0D),
                    e -> e != player && e.isAlive() && !e.isSpectator()));
            victims.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(player)));
        }

        /*
         * 第 40 期：阳光近战改成「脚下一根巨型光柱 + 魔法阵，并跟随施法者」，
         * 不再围成一圈放 6 道；远程「日轮箭雨」完全不变。
         */
        if (!bow) {
            Vec3 footGround = groundBelow(level, player.position());
            double giant = radius * 1.45D;
            long endTick = now + (long) UltimateNumbers.fieldSeconds(stage, LifePersona.SUNNY, false) * 20L;
            Pillar followPillar = new Pillar(level.dimension(), footGround, now, endTick, giant,
                    player.getUUID(), stage, true);
            followPillar.ownerRef = player;
            PILLARS.add(followPillar);
            List<PillarPlan> meleePlans = List.of(new PillarPlan(0.0D,
                    footGround.y - player.getY(), 0.0D, giant, 0));
            LifeRuntime.State meleeState = LifeRuntime.of(player);
            meleeState.domainPersona = LifePersona.SUNNY;
            meleeState.domainBow = false;
            meleeState.domainStage = stage;
            meleeState.domainAttack = attack;
            meleeState.domainEndTick = endTick;
            meleeState.domainNextPulse = now + 20L;
            meleeState.domainWeaponId = LifeHelper.weaponIdOrNull(player.getMainHandItem());
            level.playSound(null, player.getX(), player.getY() + 1.0D, player.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.1F, 0.9F);
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.4D, player.getZ(),
                    60, giant * 0.6D, 0.4D, giant * 0.6D, 0.05D);
            return new VisualPlan(stage, false, meleePlans, 0);
        }

        List<PillarPlan> plans = new ArrayList<>(count + 1);
        long lastEnd = now;
        // 远程形态：**脚下固定多一根光柱**（用户要求），先落、落得稳
        if (bow) {
            Vec3 footGround = groundBelow(level, player.position());
            long landTick = now + 6L;
            long endTick = landTick + UltimateNumbers.pillarLifetimeTicks(stage);
            PILLARS.add(new Pillar(level.dimension(), footGround, landTick, endTick, radius,
                    player.getUUID(), stage));
            plans.add(new PillarPlan(footGround.x - player.getX(), footGround.y - player.getY(),
                    footGround.z - player.getZ(), radius, 6));
            lastEnd = Math.max(lastEnd, endTick);
        }
        for (int i = 0; i < count; i++) {
            Vec3 pos;
            if (bow && i < victims.size()) {
                pos = victims.get(i).position();      // 依次落在生物身上
            } else {
                double angle = bow
                        ? (Math.PI * 2.0D * i / count) + 0.4D
                        : (Math.PI * 2.0D * i / count);
                // 近战环：围绕自己；弓箭：目标区里随机「落点」而不是标准圆，读起来更像箭雨
                // 第 15 期：没有生物的补位点要**撒得更开**，别堆在玩家眼前互相遮挡
                double spread = bow ? ring * (1.3D + 0.95D * ((i * 37 % 11) / 10.0D)) : ring;
                pos = center.add(Math.cos(angle) * spread, 0.0D, Math.sin(angle) * spread);
                if (bow) {
                    // 离玩家太近就往落区方向再推出去，保证不挡住视线
                    Vec3 away = pos.subtract(player.position());
                    double distance = Math.sqrt(away.x * away.x + away.z * away.z);
                    if (distance < 6.0D) {
                        Vec3 dir = distance < 0.5D ? player.getLookAngle() : away.scale(1.0D / distance);
                        pos = player.position().add(dir.x * 7.0D, 0.0D, dir.z * 7.0D);
                    }
                }
            }
            int delay = UltimateNumbers.pillarDelayTicks(i, bow);
            long landTick = now + delay;
            long endTick = landTick + UltimateNumbers.pillarLifetimeTicks(stage);
            // 落到地面：从落点向下找地面高度，找不到就保持在原地
            Vec3 ground = groundBelow(level, pos);
            PILLARS.add(new Pillar(level.dimension(), ground, landTick, endTick, radius,
                    player.getUUID(), stage));
            plans.add(new PillarPlan(ground.x - player.getX(), ground.y - player.getY(),
                    ground.z - player.getZ(), radius, delay));
            lastEnd = Math.max(lastEnd, endTick);
        }

        LifeRuntime.State state = LifeRuntime.of(player);
        state.domainPersona = LifePersona.SUNNY;
        state.domainBow = bow;
        state.domainStage = stage;
        state.domainAttack = attack;
        state.domainEndTick = lastEnd;
        state.domainNextPulse = now + 20L; // 光柱自己结算，这里只用来做存活判定
        state.domainWeaponId = LifeHelper.weaponIdOrNull(player.getMainHandItem());

        level.playSound(null, center.x, center.y + 1.0D, center.z,
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.1F, bow ? 1.4F : 1.0F);
        if (bow) {
            // 朝天一箭：从眼睛射向正上方 24 格
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getEyeY() + 0.5D, player.getZ(),
                    40, 0.15D, 0.6D, 0.15D, 0.06D);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.2F, 1.6F);
        }
        return new VisualPlan(stage, bow, List.copyOf(plans), 0);
    }

    /** 日轮箭雨的落区：准星命中点（最多 28 格），否则视线 18 格。 */
    private static Vec3 sunnyRainCenter(ServerPlayer player) {
        var hit = player.pick(28.0D, 0.0F, false);
        if (hit instanceof net.minecraft.world.phys.EntityHitResult entityHit) {
            return entityHit.getEntity().position();
        }
        if (hit instanceof net.minecraft.world.phys.BlockHitResult blockHit) {
            return blockHit.getLocation();
        }
        Vec3 target = player.position().add(player.getLookAngle().scale(18.0D));
        return player.level() instanceof ServerLevel level ? groundBelow(level, target) : target;
    }

    /**
     * 把一个点压到地面：向下找**第一个非空气方块**，取它的顶面。
     *
     * 之前的写法是“找下面也是空气的方块（真正的悬空顶面）”，从 y-2 开始扫，
     * 结果把脚下的地表整个跳过、一路扫到基岩顶，光柱落到地下 5 格——GameTest 就是这么抓到它的。
     */
    static Vec3 groundBelow(ServerLevel level, Vec3 point) {
        BlockPos start = BlockPos.containing(point.x, point.y, point.z);
        for (int dy = 0; dy <= 24; dy++) {
            BlockPos pos = start.below(dy);
            if (!level.isLoaded(pos)) {
                break;
            }
            if (!level.getBlockState(pos).isAir()) {
                return new Vec3(point.x, pos.getY() + 1.0D, point.z);
            }
        }
        // 找不到地面（悬空 / 虚空）：往上看一眼有没有天花板，最后才退回原点
        for (int dy = 1; dy <= 6; dy++) {
            BlockPos up = start.above(dy);
            if (level.isLoaded(up) && !level.getBlockState(up).isAir()) {
                return new Vec3(point.x, up.getY() + 1.0D, point.z);
            }
        }
        return point;
    }

    /** 每 tick：光柱落地 / 每秒结算 / 到期回收。由 LevelTickEvent 驱动。 */
    public static void tickPillars(ServerLevel level, long now) {
        if (PILLARS.isEmpty()) {
            return;
        }
        for (Pillar pillar : PILLARS) {
            if (!pillar.dimension.equals(level.dimension())) {
                continue;
            }
            if (now >= pillar.endTick) {
                PILLARS.remove(pillar);
                if (!hasPillarFor(level, pillar.ownerId)) {
                    ModBlocks.clear(level, pillar.ownerId); // 最后一道光柱结束才收灯
                }
                continue;
            }
            if (pillar.follow) {
                ServerPlayer live = pillar.ownerRef != null && pillar.ownerRef.isAlive()
                        ? pillar.ownerRef : owner(level, pillar.ownerId);
                if (live == null) {
                    // 玩家列表里找不到（FakePlayer / 刚下线）：保持原位置，交给 endTick 或 clear() 收拾，
                    // 不能直接删除——否则 GameTest 与“离线一瞬”都会把跟随柱误撤掉
                    for (ServerPlayer candidate : level.players()) {
                        if (candidate.getUUID().equals(pillar.ownerId)) {
                            live = candidate;
                            break;
                        }
                    }
                }
                if (live != null && live.level() == level) {
                    pillar.pos = groundBelow(level, live.position());
                }
            }
            if (now < pillar.landTick) {
                continue;
            }
            if (!pillar.lit) {
                pillar.lit = true;
                land(level, pillar);
            }
            if (now >= pillar.nextPulse) {
                pillar.nextPulse = now + 20L;
                pulsePillar(level, pillar);
            }
        }
    }

    private static boolean hasPillarFor(ServerLevel level, UUID ownerId) {
        for (Pillar pillar : PILLARS) {
            if (pillar.ownerId.equals(ownerId) && pillar.dimension.equals(level.dimension())) {
                return true;
            }
        }
        return false;
    }

    private static ServerPlayer owner(ServerLevel level, UUID ownerId) {
        return level.getServer() == null ? null : level.getServer().getPlayerList().getPlayer(ownerId);
    }

    /** 落地瞬间：一点光尘 + 一盏灯（真的有光，光影包下也亮）。 */
    private static void land(ServerLevel level, Pillar pillar) {
        landCount++;
        Vec3 pos = pillar.pos;
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 0.4D, pos.z,
                18, pillar.radius * 0.5D, 0.5D, pillar.radius * 0.5D, 0.05D);
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 0.6D, pos.z, 2, 0.2D, 0.2D, 0.2D, 0.0D);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_POWER_SELECT,
                SoundSource.PLAYERS, 0.7F, 1.6F);
        ModBlocks.lightRing(level, pillar.ownerId, BlockPos.containing(pos).below(), 2, 1);
    }

    /** 光柱每秒结算：柱内敌人被压制，柱内友军回血 + 力量。 */
    private static void pulsePillar(ServerLevel level, Pillar pillar) {
        pulseCount++;
        ServerPlayer owner = owner(level, pillar.ownerId);
        double radius = pillar.radius;
        int weakAmp = UltimateNumbers.pillarWeaknessAmp(pillar.stage);
        int slowAmp = UltimateNumbers.pillarSlowAmp(pillar.stage);
        int suppressTicks = UltimateNumbers.pillarSuppressTicks(pillar.stage);
        double heal = UltimateNumbers.healPerSecond(
                owner == null ? 0.0D : stateAttack(owner), pillar.stage, LifePersona.SUNNY);

        AABB area = new AABB(pillar.pos, pillar.pos).inflate(radius, Math.max(2.0D, radius * 0.6D), radius);
        List<LivingEntity> inside = level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && !e.isSpectator());
        lastPulseSeen = inside.size();
        lastPulseEnemies = 0;
        Set<UUID> healed = new HashSet<>();
        int allyAmp = UltimateDomain.allyAmp(pillar.stage);
        for (LivingEntity entity : inside) {
            if (isFriendly(owner, entity)) {
                // 同一 tick 里几道光柱重叠也只结算一次治疗，但作用范围照旧叠加
                if (heal > 0.0D && healed.add(entity.getUUID())) {
                    UltimateDomain.healWithOverflow(entity, (float) heal,
                            UltimateDomain.absorptionCap(heal * 8.0D));
                    entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, allyAmp,
                            true, false, true));
                }
            } else {
                lastPulseEnemies++;
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, suppressTicks, weakAmp,
                        true, false, true));
                if (slowAmp > 0) {
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, suppressTicks,
                            slowAmp, true, false, true));
                }
                entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 20));
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, pillar.pos.x, pillar.pos.y + 0.25D, pillar.pos.z,
                6, radius * 0.45D, 0.1D, radius * 0.45D, 0.01D);
    }

    /** 取施法者当前的期望攻击力（按阶段与成长算出来的那份快照存在 runtime 里）。 */
    private static double stateAttack(ServerPlayer owner) {
        LifeRuntime.State state = LifeRuntime.of(owner);
        return state.domainAttack > 0.0D ? state.domainAttack : 1.0D;
    }

    /** 友军判定：主人、主人名下宠物、模组友方标记、同队伍玩家（阳光不搞独占）。 */
    static boolean isFriendly(ServerPlayer owner, LivingEntity entity) {
        if (owner != null && entity.getUUID().equals(owner.getUUID())) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && owner != null
                && owner.getUUID().equals(ownable.getOwnerUUID())) {
            return true;
        }
        if (entity.getPersistentData().getBoolean("life_friendly")) {
            return true;
        }
        return owner != null && entity instanceof ServerPlayer other && other.isAlliedTo(owner);
    }

    // ------------------------------------------------------------------ 高冷：浮游炮

    /** 释放浮游炮，返回视觉计划。 */
    public static VisualPlan castCold(ServerPlayer player, boolean bow, int stage, double attack) {
        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        state.domainPersona = LifePersona.COLD;
        state.domainBow = bow;
        state.domainStage = stage;
        state.domainAttack = attack;
        state.domainEndTick = now + (long) UltimateNumbers.fieldSeconds(stage, LifePersona.COLD, bow) * 20L;
        state.domainNextPulse = now; // 落地就开火
        state.domainWeaponId = LifeHelper.weaponIdOrNull(player.getMainHandItem());

        if (!bow) {
            // 近战形态：没有浮游炮，只有一个跟着自己走的「霜狱领域」
            if (player.level() instanceof ServerLevel level) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.9F, 0.5F);
                level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 2.2D,
                        player.getZ(), 60, 4.0D, 0.8D, 4.0D, 0.03D);
            }
            return new VisualPlan(stage, false, List.of(), 0);
        }
        if (player.level() instanceof ServerLevel level) {
            int count = UltimateNumbers.funnelCount(stage);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.9F, 0.6F);
            level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 2.2D, player.getZ(),
                    40, 3.0D, 0.8D, 3.0D, 0.04D);
            // 头顶压下来的乌云：粒子只做“云层在下雪”的提示，3D 云交给客户端
            level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 9.0D, player.getZ(),
                    60, 7.0D, 0.4D, 7.0D, 0.02D);
            LifeEnchant.LOGGER.debug("[weapon_spirit] 浮游炮展开：{} 门，{} 秒", count,
                    UltimateNumbers.fieldSeconds(stage, LifePersona.COLD, bow));
        }
        return VisualPlan.ofFunnels(stage, bow);
    }

    /** 浮游炮每秒齐射一次。由 {@link UltimateDomain#tick} 按玩家调用。 */
    public static void tickCold(ServerPlayer player, LifeRuntime.State state, long now) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (now < state.domainNextPulse) {
            return;
        }
        state.domainNextPulse = now + 20L;
        int stage = state.domainStage;
        boolean bow = state.domainBow;
        if (!bow) {
            coldDomainPulse(player, level, stage, now);
            return;
        }
        int count = UltimateNumbers.funnelCount(stage);
        // 每门炮各自按满 dps 结算（不再除以门数），由下面的“每目标一发”保证不会叠加
        double perHit = UltimateNumbers.funnelHitDamage(state.domainAttack, stage);
        double range = UltimateNumbers.funnelRange(bow);
        int slowAmp = UltimateNumbers.funnelSlowAmp(stage);
        int debuffTicks = UltimateNumbers.funnelDebuffTicks(stage);

        // 主人自己吃一口抗性（高冷的身份是“控场 + 站得住”）
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                UltimateDomain.allyAmp(stage), UltimateDomain.allyAmp(stage), true, false, true));

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range),
                e -> e.isAlive() && !e.isSpectator() && !isFriendly(player, e));
        targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));
        if (targets.isEmpty()) {
            return;
        }
        for (int i = 0; i < Math.min(count, targets.size()); i++) {
            LivingEntity target = targets.get(i);
            if (target.distanceToSqr(player) > range * range) {
                continue;
            }
            LifeEvents.applySecondaryDomainDamage(player, target, (float) perHit);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, debuffTicks, slowAmp,
                    true, false, true));
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), 60));
            if (bow) {
                // 点射：从浮游炮位置到目标的细线
                Vec3 from = funnelPosition(player, i, true);
                beamParticles(level, from, target.getEyePosition());
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.5F, 1.8F);
            } else {
                Vec3 from = funnelPosition(player, i, false);
                beamParticles(level, from, target.getEyePosition());
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0D,
                        target.getZ(), 2, 0.3D, 0.4D, 0.3D, 0.0D);
            }
        }
    }

    /**
     * 高冷近战领域（第 40 期）：每秒一次的控场结算。
     *
     * <ul>
     *   <li>范围内的**非玩家、非宠物**生物：AI 被持续抹除（40 tick 缓冲，离开领域 2 秒内恢复）；</li>
     *   <li>范围内的**玩家**（不含主人自己）：高级缓慢 + 失明 + 黑暗；</li>
     *   <li>主人自己：抗性（与远程一致）。</li>
     * </ul>
     */
    private static void coldDomainPulse(ServerPlayer player, ServerLevel level, int stage, long now) {
        double range = UltimateNumbers.funnelRange(false) * 1.6D;
        int slowAmp = Math.max(3, UltimateNumbers.funnelSlowAmp(stage) + 1);
        int debuffTicks = Math.max(60, UltimateNumbers.funnelDebuffTicks(stage));

        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                UltimateDomain.allyAmp(stage), UltimateDomain.allyAmp(stage), true, false, true));

        AABB area = player.getBoundingBox().inflate(range, 4.0D, range);
        List<LivingEntity> inside = level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && !e.isSpectator() && e != player);
        for (LivingEntity entity : inside) {
            if (entity instanceof ServerPlayer other) {
                if (isFriendly(player, other)) {
                    continue;
                }
                applyColdDomainDebuffs(other, slowAmp, debuffTicks);
                continue;
            }
            if (isFriendly(player, entity)) {
                continue;
            }
            // 非玩家、非宠物：持续抹除 AI（带缓冲，离开领域后自动恢复）
            if (entity instanceof net.minecraft.world.entity.Mob mob) {
                mob.setNoAi(true);
                mob.getPersistentData().putLong(com.mcstudio.weaponspirit.evolution.PerkEffects.TAG_AI_LOCK_UNTIL,
                        now + 40L);
            }
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, debuffTicks, slowAmp,
                    true, false, true));
            entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 40));
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 0.4D, player.getZ(),
                8, range * 0.7D, 0.2D, range * 0.7D, 0.01D);
    }

    /**
     * 高冷近战领域的**玩家**减益：高级缓慢 + 失明 + 黑暗。
     * 抽成独立方法是为了 GameTest 能直接对指定的玩家验证（FakePlayer 不一定在 level 的实体表里）。
     */
    public static void applyColdDomainDebuffs(ServerPlayer target, int slowAmp, int debuffTicks) {
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, debuffTicks, slowAmp,
                true, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, debuffTicks, 0,
                true, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, debuffTicks, 0,
                true, false, true));
    }

    /** 浮游炮的环绕位置（服务端算一次用于特效，客户端自己再算一遍）。 */
    public static Vec3 funnelPosition(ServerPlayer player, int index, boolean bow) {
        int count = Math.max(1, UltimateNumbers.funnelCount(LifeRuntime.of(player).domainStage));
        double radius = UltimateNumbers.funnelOrbitRadius(bow);
        double angle = (Math.PI * 2.0D * index / count) + player.level().getGameTime() * 0.06D;
        return player.position()
                .add(Math.cos(angle) * radius, UltimateNumbers.funnelHeight(index), Math.sin(angle) * radius);
    }

    private static void beamParticles(ServerLevel level, Vec3 from, Vec3 to) {
        double distance = from.distanceTo(to);
        int steps = (int) Math.max(4, distance * 2);
        for (int i = 0; i <= steps; i++) {
            Vec3 point = from.lerp(to, i / (double) steps);
            level.sendParticles(ParticleTypes.SNOWFLAKE, point.x, point.y, point.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        level.sendParticles(ParticleTypes.FLASH, to.x, to.y, to.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    // ------------------------------------------------------------------ 清理

    /** 玩家死亡 / 下线 / 换维度：把属于他的光柱一并撤掉（灯由 ModBlocks 清）。 */
    public static void clear(UUID ownerId) {
        PILLARS.removeIf(pillar -> pillar.ownerId.equals(ownerId));
    }

    /** 供 {@link LifeNetwork} 打包视觉计划。领域型跟着施法者走（anchored=false）。 */
    public static void sendVisuals(ServerPlayer player, LifePersona persona, VisualPlan plan) {
        /*
         * 阳光近战是「跟着施法者走的巨型光柱」：packet 里仍然是 anchored=false
         * （这样客户端 origin() 取的是**实时玩家位置**），
         * 真正的“别再偏移回施法点”由客户端 sunnyAnchor 判断（见 LifeClientUltimate3D）。
         */
        boolean followCaster = false;
        LifeNetwork.sendUltimateFx(player, persona, plan.bow(),
                (int) (UltimateNumbers.fieldSeconds(plan.stage(), persona, plan.bow()) * 20L),
                plan.stage(), plan.pillars(), plan.funnelCount(),
                (float) player.getLookAngle().x, (float) player.getLookAngle().y,
                (float) player.getLookAngle().z,
                (int) (UltimateNumbers.fieldSeconds(plan.stage(), persona, plan.bow()) * 20L), followCaster);
    }
}
