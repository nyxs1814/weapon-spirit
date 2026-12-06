package com.mcstudio.weaponspirit.util;

import com.mcstudio.weaponspirit.event.LifeEvents;
import com.mcstudio.weaponspirit.frenzy.FrenzyManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * 替死成功后的性格专属演出（按成长阶段成长）：
 *  - 病娇：对周围所有敌对生物造成 10 次攻击伤害，范围随阶段扩大；
 *  - 阳光：为主人回满血，阶段 ≥1 后再给 10 分钟的额外生命值；
 *  - 傲娇：一大串正面 buff，等级与时长随阶段成长；
 *  - 高冷：把主人传送到安全点，并持续推开周围敌对生物一分钟，附抗性提升。
 */
public final class GuardEffects {

    private static final UUID GUARD_BONUS_ID = UUID.fromString("7c3d1e2f-4a5b-4c6d-8e7f-90a1b2c3d4e5");

    /** 高冷挡刀传送的最小距离：太近看起来就像“没传送”（用户报的 bug）。 */
    private static final double MIN_TELEPORT = 3.0D;

    private GuardEffects() {
    }

    public static void apply(ServerPlayer player, ItemStack weapon) {
        LifePersona persona = LifeHelper.personaOrCold(weapon);
        int stage = LifeStage.of(LifeHelper.kills(weapon), LifeHelper.level(weapon));
        double growth = LifeGrowth.damageMultiplier(LifeHelper.points(weapon), LifeHelper.level(weapon),
                persona.isYandere());
        double attack = Math.max(1.0D, player.getAttributeValue(Attributes.ATTACK_DAMAGE));
        long now = player.level().getGameTime();
        LifeRuntime.State state = LifeRuntime.of(player);

        switch (persona) {
            case YANDERE -> {
                double radius = 10.0D + stage * 2.0D;
                for (LivingEntity victim : hostiles(player, radius)) {
                    for (int i = 0; i < 10; i++) {
                        LifeEvents.applySecondaryDamage(player, victim, (float) (attack * growth));
                    }
                }
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0D,
                            player.getZ(), 150, radius * 0.5D, 1.5D, radius * 0.5D, 0.05D);
                }
            }
            case SUNNY -> {
                player.setHealth(player.getMaxHealth());
                if (stage >= 1) {
                    float bonus = 2.0F + stage * 2.0F;
                    AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
                    if (maxHealth != null) {
                        if (maxHealth.getModifier(GUARD_BONUS_ID) != null) {
                            maxHealth.removeModifier(GUARD_BONUS_ID);
                        }
                        maxHealth.addTransientModifier(new AttributeModifier(GUARD_BONUS_ID, "life_guard_bonus",
                                bonus, AttributeModifier.Operation.ADDITION));
                        state.guardBonusApplied = bonus;
                        state.guardBonusExpire = now + 20L * 600L;
                    }
                }
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.6D, player.getZ(),
                            40, 1.5D, 1.0D, 1.5D, 0.0D);
                }
            }
            case TAUNT -> {
                int amplifier = Math.min(4, 1 + stage / 2);
                int duration = 600 + stage * 300;
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, amplifier, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, amplifier, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, duration, Math.min(4, stage), true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, duration, Math.min(4, stage), true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration / 2, amplifier, true, false, true));
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.ANGRY_VILLAGER, player.getX(), player.getY() + 1.8D,
                            player.getZ(), 20, 1.0D, 0.5D, 1.0D, 0.0D);
                }
            }
            case COLD -> {
                teleportSafe(player);
                int amplifier = Math.min(3, stage / 2);
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                        1200 + stage * 200, amplifier, true, false, true));
                state.repelUntil = now + 1200L;
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0D,
                            player.getZ(), 120, 3.0D, 1.5D, 3.0D, 0.02D);
                }
            }
        }
        FrenzyManager.tick(player);
    }

    /** 每秒由 LifeEvents 调用：高冷挡刀后的持续推开。 */
    public static void tickRepel(ServerPlayer player, long now) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (state.repelUntil <= 0L) {
            return;
        }
        if (now >= state.repelUntil) {
            state.repelUntil = 0L;
            return;
        }
        for (LivingEntity victim : hostiles(player, 12.0D)) {
            Vec3 away = victim.position().subtract(player.position());
            if (away.lengthSqr() < 0.01D) {
                continue;
            }
            Vec3 push = away.normalize().scale(0.9D);
            victim.push(push.x, 0.45D, push.z);
            victim.hurtMarked = true;
        }
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0D, player.getZ(),
                    12, 4.0D, 1.0D, 4.0D, 0.01D);
        }
    }

    private static java.util.List<LivingEntity> hostiles(ServerPlayer player, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> e != player && e.isAlive() && e instanceof Enemy);
    }

    /**
     * 找一个脚下有实体方块、头顶两格空气的安全点，把主人拉过去。
     *
     * <p>用户报「高冷挡刀传送不触发」的真因：半径从 0 开始搜，第一个候选就是**玩家现在站的地方**
     * （脚下是实心、脚下两格是空气），于是 `teleportTo` 把玩家“传送”到自己脚底，
     * 画面上什么都没发生。现在要求目标点离原位至少 {@link #MIN_TELEPORT} 格，
     * 并且在所有候选里挑「离最近敌对生物最远」的那个。</p>
     */
    private static void teleportSafe(ServerPlayer player) {
        BlockPos best = findSafeSpot(player);
        if (best == null) {
            return;
        }
        player.teleportTo((net.minecraft.server.level.ServerLevel) player.level(),
                best.getX() + 0.5D, best.getY(), best.getZ() + 0.5D,
                player.getYRot(), player.getXRot());
        player.resetFallDistance();
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        com.mcstudio.weaponspirit.LifeEnchant.LOGGER.debug(
                "[weapon_spirit] 高冷挡刀传送：{} -> {}", player.blockPosition(), best);
    }

    /**
     * 挑选挡刀后的落点：**离原位至少 {@link #MIN_TELEPORT} 格**、脚下实心、头顶两格空气，
     * 并在所有候选里选“离最近敌对生物最远”的那个。找不到返回 {@code null}。
     */
    public static BlockPos findSafeSpot(ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        Vec3 here = player.position();
        java.util.List<LivingEntity> enemies = hostiles(player, 24.0D);
        BlockPos best = null;
        double bestScore = -1.0D;
        for (int radius = 3; radius <= 12; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    for (int dy = 4; dy >= -4; dy--) {
                        BlockPos ground = origin.offset(dx, dy - 1, dz);
                        BlockPos feet = origin.offset(dx, dy, dz);
                        BlockPos head = feet.above();
                        if (!isSolid(player, ground) || !isEmpty(player, feet) || !isEmpty(player, head)) {
                            continue;
                        }
                        if (ground.getY() < player.level().getMinBuildHeight() + 1) {
                            continue;
                        }
                        double away = new Vec3(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D)
                                .distanceTo(here);
                        if (away < MIN_TELEPORT) {
                            continue; // 原地/贴脸：看起来像“没传送”，跳过
                        }
                        double nearest = enemies.isEmpty() ? 64.0D
                                : enemies.stream().mapToDouble(e -> e.distanceToSqr(
                                        feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D))
                                .min().orElse(64.0D);
                        double score = Math.sqrt(nearest) + Math.min(6.0D, away) * 0.5D;
                        if (score > bestScore) {
                            bestScore = score;
                            best = feet;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static boolean isSolid(ServerPlayer player, BlockPos pos) {
        BlockState state = player.level().getBlockState(pos);
        return state.isSolidRender(player.level(), pos) && state.getFluidState().isEmpty();
    }

    private static boolean isEmpty(ServerPlayer player, BlockPos pos) {
        BlockState state = player.level().getBlockState(pos);
        return state.getFluidState().isEmpty() && state.getCollisionShape(player.level(), pos).isEmpty();
    }
}
