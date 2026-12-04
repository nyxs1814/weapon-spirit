package com.mcstudio.weaponspirit.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 「末影猎杀者」的锁定。
 *
 * 原版末影人挨了弹射物会瞬移闪避，而且这层逻辑写在 `hurt()` 内部，光取消伤害拦不住它真的瞬移走。
 * 这里做两件事，确保「命中就不再闪」：
 * 1. 命中瞬间给末影人打一个到期时间，`EnderTeleportEvent` 在这段时间内一律取消；
 * 2. 兜底：即使有别的瞬移路径绕过了事件，也会被拉回命中位置（位移超过 6 格才拉回，不干扰击退）。
 */
public final class EnderLock {

    /** 命中后锁定的时长（tick）。 */
    public static final long LOCK_TICKS = 60L;

    private record Entry(ServerLevel level, Vec3 pos, long until) {
    }

    private static final Map<UUID, Entry> LOCKS = new ConcurrentHashMap<>();

    private EnderLock() {
    }

    public static void lock(LivingEntity ender, long until) {
        if (ender != null && ender.level() instanceof ServerLevel serverLevel) {
            LOCKS.put(ender.getUUID(), new Entry(serverLevel, ender.position(), until));
        }
    }

    public static boolean locked(LivingEntity ender) {
        if (ender == null) {
            return false;
        }
        Entry entry = LOCKS.get(ender.getUUID());
        if (entry == null) {
            return false;
        }
        if (entry.level().getGameTime() > entry.until()) {
            LOCKS.remove(ender.getUUID());
            return false;
        }
        return true;
    }

    /** 每 tick 兜底：被锁定的末影人一旦“瞬移感”位移过大，就拉回命中位置。 */
    public static void tick() {
        if (LOCKS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Entry>> iterator = LOCKS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Entry> mapEntry = iterator.next();
            Entry entry = mapEntry.getValue();
            if (entry.level().getGameTime() > entry.until()) {
                iterator.remove();
                continue;
            }
            var entity = entry.level().getEntity(mapEntry.getKey());
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                iterator.remove();
                continue;
            }
            if (living.position().distanceToSqr(entry.pos()) > 36.0D) {
                living.teleportTo(entry.pos().x, entry.pos().y, entry.pos().z);
                living.setDeltaMovement(0.0D, 0.0D, 0.0D);
                living.hurtMarked = true;
            }
        }
    }
}
