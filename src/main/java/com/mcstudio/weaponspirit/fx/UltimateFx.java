package com.mcstudio.weaponspirit.fx;

import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.util.LifePersona;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * 大招粒子编排（特效第 1 期）。
 *
 * 不再是一口气把粒子全撒出去，而是分成几拍：
 *  0 tick  闪爆（中心一团亮）
 *  +3      环形冲击波（贴地扩散的圆环）
 *  +8      上升光柱（垂直螺旋）
 *  +14     二次爆发 + 余韵环绕
 * 之后每拍按性格给不同颜色/粒子组合。
 *
 * 强度由配置 `[fx] intensity` 控制：0 = 低配精简，1 = 华丽（默认），2 = 极致。
 * 所有粒子总量按档位缩放，单次大招峰值约：0 → 300，1 → 1100，2 → 2600。
 */
public final class UltimateFx {

    /** 一次延迟执行的粒子动作。 */
    private record Beat(ResourceKey<Level> dimension, long atTick, Runnable action) {
    }

    private static final List<Beat> PENDING = new ArrayList<>();

    private UltimateFx() {
    }

    public static int intensity() {
        return Math.max(0, Math.min(2, LifeConfig.fxIntensity()));
    }

    /** 按档位缩放数量。 */
    private static int scale(int base) {
        return switch (intensity()) {
            case 0 -> Math.max(1, base / 4);
            case 2 -> base * 2;
            default -> base;
        };
    }

    // ------------------------------------------------------------------ 颜色

    private static Vector3f primary(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> new Vector3f(1.00F, 0.85F, 0.45F);
            case TAUNT -> new Vector3f(0.95F, 0.18F, 0.20F);
            case COLD -> new Vector3f(0.55F, 0.85F, 1.00F);
            case YANDERE -> new Vector3f(0.12F, 0.04F, 0.16F);
        };
    }

    private static Vector3f secondary(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> new Vector3f(1.00F, 0.98F, 0.80F);
            case TAUNT -> new Vector3f(0.30F, 0.02F, 0.05F);
            case COLD -> new Vector3f(0.90F, 0.98F, 1.00F);
            case YANDERE -> new Vector3f(0.55F, 0.10F, 0.60F);
        };
    }

    private static ParticleOptions gradient(LifePersona persona) {
        return new DustColorTransitionOptions(primary(persona), secondary(persona), 1.6F);
    }

    private static ParticleOptions ambient(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> ParticleTypes.END_ROD;
            case TAUNT -> ParticleTypes.CRIT;
            case COLD -> ParticleTypes.SNOWFLAKE;
            case YANDERE -> ParticleTypes.SOUL_FIRE_FLAME;
        };
    }

    // ------------------------------------------------------------------ 释放编排

    /** 大招释放时的多拍演出。 */
    public static void playCast(ServerLevel level, Vec3 center, LifePersona persona, boolean bow, int stage) {
        int r = 3 + stage;
        // 第 0 拍：闪爆
        flash(level, center, persona);
        // 第 1 拍：贴地冲击环
        schedule(level, 3L, () -> ring(level, center, r * 1.4D, persona));
        // 第 2 拍：上升光柱
        schedule(level, 8L, () -> pillar(level, center, r, persona));
        // 第 3 拍：二次爆发
        schedule(level, 14L, () -> {
            flash(level, center, persona);
            ring(level, center, r * 2.2D, persona);
            level.playSound(null, center.x, center.y, center.z,
                    persona == LifePersona.YANDERE ? SoundEvents.WITHER_SPAWN : SoundEvents.BEACON_POWER_SELECT,
                    SoundSource.PLAYERS, 0.9F, 0.8F);
        });
        if (bow) {
            schedule(level, 6L, () -> level.sendParticles(ambient(persona),
                    center.x, center.y + 1.2D, center.z, scale(120), r * 0.6D, 1.2D, r * 0.6D, 0.35D));
        }
    }

    /** 领域每 tick 的持续粒子（每拍由 UltimateDomain 调用）。 */
    public static void domainTick(ServerLevel level, Vec3 center, LifePersona persona, double radius, long tick) {
        // 环绕旋转的尘环
        int points = scale(24);
        double phase = (tick % 40L) / 40.0D * Math.PI * 2.0D;
        for (int i = 0; i < points; i++) {
            double angle = phase + i * (Math.PI * 2.0D / points);
            double x = center.x + Math.cos(angle) * radius * 0.85D;
            double z = center.z + Math.sin(angle) * radius * 0.85D;
            level.sendParticles(gradient(persona), x, center.y + 0.25D, z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        }
        // 中心光尘
        level.sendParticles(ambient(persona), center.x, center.y + 0.8D, center.z,
                scale(4), 0.5D, 0.6D, 0.5D, 0.02D);
    }

    /** 命中/爆发点的定格爆。 */
    public static void impact(ServerLevel level, Vec3 pos, LifePersona persona) {
        level.sendParticles(gradient(persona), pos.x, pos.y, pos.z, scale(60), 0.5D, 0.5D, 0.5D, 0.12D);
        level.sendParticles(ambient(persona), pos.x, pos.y, pos.z, scale(40), 0.6D, 0.6D, 0.6D, 0.2D);
    }

    /** 剑气/光束的拖尾。 */
    public static void trail(ServerLevel level, Vec3 point, LifePersona persona, int count) {
        level.sendParticles(gradient(persona), point.x, point.y, point.z, Math.max(1, count / 2),
                0.12D, 0.12D, 0.12D, 0.0D);
        level.sendParticles(ambient(persona), point.x, point.y, point.z, Math.max(1, count / 3),
                0.1D, 0.1D, 0.1D, 0.0D);
    }

    // ------------------------------------------------------------------ 蓄力（约 0.4 秒）

    /** 蓄力开始：脚下一圈向内收拢的粒子 + 音调渐升。 */
    public static void playCharge(net.minecraft.server.level.ServerPlayer player, LifePersona persona,
                                  boolean bow, int chargeTicks) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        Vec3 center = player.position();
        level.playSound(null, center.x, center.y, center.z,
                bow ? SoundEvents.ARROW_HIT_PLAYER : SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 0.7F, 1.6F);
        schedule(level, 0L, () -> chargeRing(level, center, persona, chargeTicks, 0));
        // 每 2 tick 一拍向内收拢
        for (int i = 2; i < chargeTicks; i += 2) {
            int step = i;
            schedule(level, i, () -> chargeRing(level, center, persona, chargeTicks, step));
        }
        // 收尾的一下“定住”
        schedule(level, chargeTicks, () -> {
            level.sendParticles(ambient(persona), center.x, center.y + 1.0D, center.z, scale(40),
                    0.4D, 0.5D, 0.4D, 0.15D);
            level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_POWER_SELECT,
                    SoundSource.PLAYERS, 0.9F, 1.4F);
        });
        PENDING.add(new Beat(level.dimension(), now + chargeTicks, () -> { }));
    }

    /** 蓄力中途每 tick 的细碎光点（跟随玩家）。 */
    public static void chargeTick(net.minecraft.server.level.ServerPlayer player, long now) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 center = player.position();
        double angle = (now % 8L) / 8.0D * Math.PI * 2.0D;
        double radius = 0.9D;
        level.sendParticles(gradient(com.mcstudio.weaponspirit.util.LifeHelper
                        .personaOrCold(player.getMainHandItem())),
                center.x + Math.cos(angle) * radius, center.y + 0.9D, center.z + Math.sin(angle) * radius,
                scale(3), 0.05D, 0.05D, 0.05D, 0.0D);
    }

    /** 一圈从 3.2 格收拢到 0.4 格的粒子环。 */
    private static void chargeRing(ServerLevel level, Vec3 center, LifePersona persona,
                                   int totalTicks, int step) {
        double t = totalTicks <= 0 ? 1.0D : step / (double) totalTicks;
        double radius = 5.0D - 3.8D * t;   // 从 5 格收到 1.2 格，离脸更远
        int points = scale(20 - (int) (8 * t));
        // 圆形粒子（END_ROD/CRIT）比方形 DUST 更柔和，不糊视线
        ParticleOptions dot = ambient(persona);
        for (int i = 0; i < points; i++) {
            double angle = i * (Math.PI * 2.0D / points) + t * 2.0D;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            level.sendParticles(dot, x, center.y + 0.25D + t * 0.35D, z,
                    1, 0.01D, 0.01D, 0.01D, 0.0D);
        }
        level.playSound(null, center.x, center.y, center.z, SoundEvents.NOTE_BLOCK_PLING.value(),
                SoundSource.PLAYERS, 0.35F, (float) (0.8D + t * 0.9D));
    }
    // ------------------------------------------------------------------ 组合动作

    private static void flash(ServerLevel level, Vec3 center, LifePersona persona) {
        level.sendParticles(ambient(persona), center.x, center.y + 1.0D, center.z, scale(90),
                0.8D, 0.9D, 0.8D, 0.25D);
        level.sendParticles(gradient(persona), center.x, center.y + 1.0D, center.z, scale(50),
                0.6D, 0.8D, 0.6D, 0.1D);
        // 傲娇：一圈爱心（“嘴上不承认，特效很诚实”）
        if (persona == LifePersona.TAUNT) {
            level.sendParticles(ParticleTypes.HEART, center.x, center.y + 1.4D, center.z,
                    scale(26), 1.6D, 0.8D, 1.6D, 0.0D);
        }
        // 病娇：黑色触须状的花瓣
        if (persona == LifePersona.YANDERE) {
            level.sendParticles(ParticleTypes.SQUID_INK, center.x, center.y + 1.2D, center.z,
                    scale(40), 1.4D, 1.0D, 1.4D, 0.02D);
        }
    }

    /** 贴地扩散的环。 */
    private static void ring(ServerLevel level, Vec3 center, double radius, LifePersona persona) {
        int points = scale(72);
        for (int i = 0; i < points; i++) {
            double angle = i * (Math.PI * 2.0D / points);
            for (double y = 0.0D; y <= 0.6D; y += 0.3D) {
                level.sendParticles(gradient(persona),
                        center.x + Math.cos(angle) * radius, center.y + y, center.z + Math.sin(angle) * radius,
                        1, 0.02D, 0.02D, 0.02D, 0.0D);
            }
        }
        level.sendParticles(ambient(persona), center.x, center.y + 0.2D, center.z,
                scale(40), radius * 0.3D, 0.1D, radius * 0.3D, 0.03D);
    }

    /** 上升的螺旋光柱。 */
    private static void pillar(ServerLevel level, Vec3 center, double radius, LifePersona persona) {
        int height = scale(40);
        for (int i = 0; i < height; i++) {
            double t = i / (double) height;
            double angle = t * Math.PI * 6.0D;
            double spread = radius * 0.25D * (1.0D - t);
            double x = center.x + Math.cos(angle) * spread;
            double z = center.z + Math.sin(angle) * spread;
            level.sendParticles(ambient(persona), x, center.y + 0.4D + t * 6.0D, z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            if (i % 2 == 0) {
                level.sendParticles(gradient(persona), x, center.y + 0.4D + t * 6.0D, z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            }
        }
    }

    private static void schedule(ServerLevel level, long delay, Runnable action) {
        PENDING.add(new Beat(level.dimension(), level.getGameTime() + delay, action));
    }

    /** 由 LevelTickEvent 每 tick 调用，跑掉到期的拍子。 */
    public static void tick(ServerLevel level, long now) {
        if (PENDING.isEmpty()) {
            return;
        }
        List<Beat> due = new ArrayList<>();
        for (Beat beat : PENDING) {
            if (beat.dimension().equals(level.dimension()) && now >= beat.atTick()) {
                due.add(beat);
            }
        }
        for (Beat beat : due) {
            PENDING.remove(beat);
            try {
                beat.action().run();
            } catch (RuntimeException ignored) {
                // 单个拍子出错不该影响游戏
            }
        }
    }
}
