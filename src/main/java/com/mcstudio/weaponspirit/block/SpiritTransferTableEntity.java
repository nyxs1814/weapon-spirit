package com.mcstudio.weaponspirit.block;

import com.mcstudio.weaponspirit.registry.ModTransferStation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 灵体转移台的方块实体：3 格容器（源 / 目标 / 媒介）+ 一个「符文亮起」的时间戳。
 *
 * <p>符文亮起完全由时间戳驱动：转移成功时记下当前游戏刻，客户端按
 * {@code 1 - (now - glowStart) / 40} 计算透明度，2 秒（40 tick）内自然渐灭。</p>
 */
public class SpiritTransferTableEntity extends BaseContainerBlockEntity {

    /** 源（左侧器灵武器）。 */
    public static final int SLOT_SOURCE = 0;
    /** 目标（右侧新武器）。 */
    public static final int SLOT_TARGET = 1;
    /** 媒介（灵魂精粹 / 人性）。 */
    public static final int SLOT_MEDIUM = 2;
    public static final int SIZE = 3;

    /** 符文亮起的总时长（tick）：2 秒。 */
    public static final int GLOW_TICKS = 40;

    private static final String TAG_ITEMS = "Items";
    private static final String TAG_GLOW = "GlowStart";
    private static final String TAG_GLOW_CLIENT = "GlowStartClient";

    private final net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private long glowStart = Long.MIN_VALUE;
    /** 客户端用的时间戳（服务端同步下来的游戏刻）。 */
    private long glowStartClient = Long.MIN_VALUE;

    public SpiritTransferTableEntity(BlockPos pos, BlockState state) {
        super(ModTransferStation.TABLE_ENTITY.get(), pos, state);
    }

    // ------------------------------------------------------------------ 容器

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = net.minecraft.world.ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return net.minecraft.world.ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
        syncToClient();
    }

    /**
     * 把「槽里有什么」立刻同步给客户端。
     *
     * <p>台面上悬浮的武器是客户端渲染的，只读方块实体自己的数据；
     * 菜单同步走的是客户端那份占位容器，不会回写方块实体 ——
     * 所以服务端每次改槽位都要主动推一次，否则取下武器后贴图不消失（用户报的 bug）。</p>
     */
    private void syncToClient() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(),
                    net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.weapon_spirit.spirit_transfer");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new SpiritTransferMenu(id, inventory, this);
    }

    // ------------------------------------------------------------------ 存档 / 同步

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        net.minecraft.world.ContainerHelper.saveAllItems(tag, items);
        if (glowStart > Long.MIN_VALUE) {
            tag.putLong(TAG_GLOW, glowStart);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        net.minecraft.world.ContainerHelper.loadAllItems(tag, items);
        glowStart = tag.contains(TAG_GLOW) ? tag.getLong(TAG_GLOW) : Long.MIN_VALUE;
        glowStartClient = glowStart;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
        glowStartClient = tag.contains(TAG_GLOW) ? tag.getLong(TAG_GLOW) : Long.MIN_VALUE;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection connection,
                             ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) {
            load(tag);
            glowStartClient = tag.contains(TAG_GLOW) ? tag.getLong(TAG_GLOW) : Long.MIN_VALUE;
        }
    }

    // ------------------------------------------------------------------ 符文亮起

    /** 服务端：标记一次亮起，并立刻同步给客户端。 */
    public void ignite(long now) {
        glowStart = now;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(),
                    net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    /** 客户端渲染用：0 = 已熄灭，1 = 刚亮起。 */
    public float glowAlpha(float partialTick) {
        if (level == null || glowStartClient == Long.MIN_VALUE) {
            return 0.0F;
        }
        double elapsed = level.getGameTime() + partialTick - glowStartClient;
        if (elapsed < 0.0D || elapsed > GLOW_TICKS) {
            return 0.0F;
        }
        return (float) (1.0D - elapsed / GLOW_TICKS);
    }

    /** 服务端（也用于光强）：现在是否还在亮。 */
    public boolean glowing(long now) {
        return glowStart != Long.MIN_VALUE && now - glowStart <= GLOW_TICKS;
    }

    /** 用自身所在世界的时间判断是否还在亮（方块 {@code getLightValue} 用）。 */
    public boolean glowing() {
        return level != null && glowing(level.getGameTime());
    }

    // ------------------------------------------------------------------ 每 tick 表现

    /** 飞符进度（0..1 循环），只走服务端。 */
    private int runeSeq;

    /** 台面上有左右两把武器时：符文不断从左武器处涌现，缓慢飞进右武器后消失。 */
    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state,
                                  SpiritTransferTableEntity entity) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (entity.getItem(SLOT_SOURCE).isEmpty() || entity.getItem(SLOT_TARGET).isEmpty()) {
            entity.runeSeq = 0;
            return;
        }
        entity.runeSeq++;
        if (entity.runeSeq % 2 != 0) {
            return;
        }
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.95D;
        double cz = pos.getZ() + 0.5D;
        double fromX = cx - 0.285D;
        double toX = cx + 0.285D;

        // 主路径：从左武器飘向右武器，中段略微抬升 + 绕轴螺旋
        double p = (entity.runeSeq % 80) / 80.0D;
        double x = fromX + (toX - fromX) * p;
        double y = cy + Math.sin(p * Math.PI) * 0.22D;
        double swirl = 0.16D * Math.sin(p * Math.PI);
        double ang = p * Math.PI * 4.0D;
        server.sendParticles(ParticleTypes.ENCHANT,
                x + Math.cos(ang) * swirl, y + 0.05D, cz + Math.sin(ang) * swirl,
                1, 0.0D, 0.0D, 0.0D, 0.0D);

        // 左武器四周持续涌现（每 6 次一波，避免刷屏）
        if (entity.runeSeq % 6 == 0) {
            double a = entity.runeSeq * 0.7D;
            server.sendParticles(ParticleTypes.ENCHANT,
                    fromX + Math.cos(a) * 0.22D, cy + 0.12D + Math.sin(a * 1.7D) * 0.1D,
                    cz + Math.sin(a) * 0.22D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    // ------------------------------------------------------------------ 一次转移

    /**
     * 执行一次转移（由菜单按钮调用）：校验 → 搬数据 → 清源 → 扣媒介 → 表现层。
     *
     * @return 结果，调用方据此给玩家提示
     */
    public SpiritTransferLogic.Result transfer(Player player) {
        ItemStack source = getItem(SLOT_SOURCE);
        ItemStack target = getItem(SLOT_TARGET);
        ItemStack medium = getItem(SLOT_MEDIUM);

        SpiritTransferLogic.Result result = SpiritTransferLogic.validate(source, target, medium);
        if (!result.ok()) {
            return result;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return result;
        }

        ItemStack moved = SpiritTransferLogic.applyTransfer(source, target);
        // 目标武器换上去（保留它自己的耐久/名字），源武器清空
        SpiritTransferLogic.stripSource(source);
        setItem(SLOT_TARGET, moved);
        if (SpiritTransferLogic.consumesMedium(medium)) {
            medium.shrink(1);
            if (medium.isEmpty()) {
                setItem(SLOT_MEDIUM, ItemStack.EMPTY);
            }
        }
        setChanged();
        ignite(serverLevel.getGameTime());
        playEffects(serverLevel, player);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            // 首次成功：成就「忒修斯之船」
            com.mcstudio.weaponspirit.util.AdvancementGrants.grant(serverPlayer,
                    com.mcstudio.weaponspirit.util.AdvancementGrants.SHIP_OF_THESEUS);
            // 器灵搬完家要说一句（人格台词，必发）
            com.mcstudio.weaponspirit.event.LifeEvents.forceSpeak(serverPlayer, moved,
                    com.mcstudio.weaponspirit.util.LifeDialogues.Cat.TRANSFER);
        }
        return SpiritTransferLogic.Result.OK;
    }

    /** 转移完成的符文魔法光效：贴身、克制、贴近原版（全部使用原版粒子）。 */
    private void playEffects(ServerLevel level, Player player) {
        double cx = worldPosition.getX() + 0.5D;
        double cy = worldPosition.getY() + 0.78D;
        double cz = worldPosition.getZ() + 0.5D;

        // 1) 附魔台的字形一圈（原版 enchant 粒子只认这个事件）
        level.sendParticles(ParticleTypes.ENCHANT, cx, cy + 0.35D, cz, 24, 0.35D, 0.25D, 0.35D, 0.45D);
        // 2) 从源武器到目标武器的"灵体搬家"弧线
        Vec3 from = new Vec3(cx - 0.28D, cy + 0.45D, cz);
        Vec3 to = new Vec3(cx + 0.28D, cy + 0.45D, cz);
        for (int i = 0; i <= 6; i++) {
            double t = i / 6.0D;
            double x = from.x + (to.x - from.x) * t;
            double y = from.y + Math.sin(t * Math.PI) * 0.28D;
            level.sendParticles(ParticleTypes.END_ROD, x, y, from.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        // 3) 四个金符点亮一下
        DustParticleOptions gold = new DustParticleOptions(new Vector3f(0.909F, 0.752F, 0.415F), 0.9F);
        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(45.0D + i * 90.0D);
            level.sendParticles(gold, cx + Math.cos(angle) * 0.36D, cy + 0.02D,
                    cz + Math.sin(angle) * 0.36D, 3, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        // 4) 原版附魔台音效
        level.playSound(null, cx, cy, cz, SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.BLOCKS, 0.8F, 1.0F);
    }
}
