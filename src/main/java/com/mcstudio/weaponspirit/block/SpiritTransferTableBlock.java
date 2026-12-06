package com.mcstudio.weaponspirit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 灵体转移台。
 *
 * <p>造型复用原版附魔台的几何（12 格高的方块本体），三张自定义贴图；
 * 台面上悬浮的两把武器与符文亮起由 {@code SpiritTransferRenderer} 画，不在方块模型里，
 * 所以这里不需要朝向属性（四个面都长得一样）。</p>
 */
public class SpiritTransferTableBlock extends Block implements EntityBlock {

    /** 常亮光强（符文余韵）与亮起时的光强。 */
    private static final int LIGHT_IDLE = 7;
    private static final int LIGHT_GLOW = 12;

    public SpiritTransferTableBlock() {
        super(Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(5.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.STONE)
                .lightLevel(state -> LIGHT_IDLE));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpiritTransferTableEntity(pos, state);
    }

    /** 只有服务端需要 tick（飞符表现）。 */
    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return level.isClientSide ? null
                : (lvl, pos, st, be) -> SpiritTransferTableEntity.serverTick(lvl, pos, st,
                        (SpiritTransferTableEntity) be);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof SpiritTransferTableEntity entity) {
            player.openMenu(entity);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /** 符文亮起时把光强临时提到 12，2 秒后自己降回 7（原版钩子 getLightEmission）。 */
    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof SpiritTransferTableEntity entity && entity.glowing()) {
            return LIGHT_GLOW;
        }
        return LIGHT_IDLE;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SpiritTransferTableEntity entity) {
            Containers.dropContents(level, pos, entity);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SpiritTransferTableEntity entity
                ? AbstractContainerMenu.getRedstoneSignalFromContainer(entity)
                : 0;
    }
}
