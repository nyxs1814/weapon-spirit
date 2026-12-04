package com.mcstudio.weaponspirit.registry;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 大招用的「光源方块」：不可见、无碰撞、亮度 15，像火把一样把周围照亮。
 *
 * 1.20.1 没有原版光源方块，所以自己注册一个，只在领域期间临时摆放，
 * 领域结束后**只拆回自己放的格子**，绝不覆盖玩家建筑。
 */
public final class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, LifeEnchant.MOD_ID);

    public static final RegistryObject<Block> LIFE_GLOW = BLOCKS.register("life_glow", () ->
            new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .lightLevel(state -> 15)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .replaceable()
                    .noLootTable()));

    /** 每个玩家摆过哪些格子（领域结束时按这个还原）。 */
    private static final Map<java.util.UUID, List<BlockPos>> PLACED = new HashMap<>();
    /** 每个玩家最后一次摆放光源的游戏刻，用于清扫残留。 */
    private static final Map<java.util.UUID, Long> LAST_TOUCH = new HashMap<>();

    private ModBlocks() {
    }

    public static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
        BLOCKS.register(bus);
    }

    /** 在目标位置附近摆一圈光源（只占空气格）。 */
    public static void lightRing(ServerLevel level, java.util.UUID owner, BlockPos center, int radius, int height) {
        if (LIFE_GLOW.get() == null) {
            return;
        }
        BlockState glow = LIFE_GLOW.get().defaultBlockState();
        LAST_TOUCH.put(owner, level.getGameTime());
        List<BlockPos> placed = PLACED.computeIfAbsent(owner, id -> new ArrayList<>());
        int step = Math.max(2, radius / 3);
        for (int angle = 0; angle < 360; angle += 45) {
            double radians = Math.toRadians(angle);
            int x = center.getX() + (int) Math.round(Math.cos(radians) * radius);
            int z = center.getZ() + (int) Math.round(Math.sin(radians) * radius);
            for (int dy = 0; dy <= height; dy++) {
                BlockPos pos = new BlockPos(x, center.getY() + dy, z);
                if (!level.isLoaded(pos) || !level.isEmptyBlock(pos)) {
                    continue;
                }
                if (placed.contains(pos)) {
                    continue;
                }
                level.setBlockAndUpdate(pos, glow);
                placed.add(pos);
            }
        }
    }

    /** 定期清扫：超过 15 秒没有再摆光源的玩家（死亡 / 下线 / 大招中断）全部收回。 */
    public static void sweep(ServerLevel level, long now) {
        if (PLACED.isEmpty()) {
            return;
        }
        for (java.util.UUID owner : java.util.List.copyOf(PLACED.keySet())) {
            long touched = LAST_TOUCH.getOrDefault(owner, 0L);
            if (now - touched > 300L) {
                clear(level, owner);
            }
        }
    }

    /** 领域结束：把放过并且仍然是光源的格子还原成空气。 */
    public static void clear(ServerLevel level, java.util.UUID owner) {
        LAST_TOUCH.remove(owner);
        List<BlockPos> placed = PLACED.remove(owner);
        if (placed == null || LIFE_GLOW.get() == null) {
            return;
        }
        Block glow = LIFE_GLOW.get();
        for (BlockPos pos : placed) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (level.getBlockState(pos).is(glow)) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
    }

    /** 玩家下线等异常路径的兜底清理。 */
    public static void clearAll(ServerLevel level) {
        for (Map.Entry<java.util.UUID, List<BlockPos>> entry : Set.copyOf(PLACED.entrySet())) {
            clear(level, entry.getKey());
        }
    }
}
