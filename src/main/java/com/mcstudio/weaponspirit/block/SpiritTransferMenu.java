package com.mcstudio.weaponspirit.block;

import com.mcstudio.weaponspirit.registry.ModItems;
import com.mcstudio.weaponspirit.registry.ModTransferStation;
import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 灵体转移台的容器菜单：3 个槽位 + 一个按钮（`clickMenuButton(0)`）。
 *
 * <p>走原版容器通道，不需要新增网络包：客户端按下按钮后由原版
 * `ServerboundContainerButtonClickPacket` 转到 {@link #clickMenuButton}。</p>
 */
public class SpiritTransferMenu extends AbstractContainerMenu {

    public static final int BUTTON_TRANSFER = 0;
    /** 玩家背包起点（3×9 + 1×9 = 36 格）。 */
    private static final int PLAYER_INV_START = 3;

    private final Container container;
    private final ContainerLevelAccess access;
    private final Player owner;

    /** 客户端构造：容器占位（内容由原版同步包填充）。 */
    public SpiritTransferMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SpiritTransferTableEntity.SIZE), ContainerLevelAccess.NULL);
    }

    /** 服务端构造：直接用方块实体的容器。 */
    public SpiritTransferMenu(int id, Inventory inventory, Container container) {
        this(id, inventory, container, ContainerLevelAccess.NULL);
    }

    private SpiritTransferMenu(int id, Inventory inventory, Container container, ContainerLevelAccess access) {
        super(ModTransferStation.TABLE_MENU.get(), id);
        this.container = container;
        this.access = access;
        this.owner = inventory.player;

        container.startOpen(inventory.player);

        // 槽位坐标与贴图（textures/gui/spirit_transfer.png）里画的槽底完全对齐
        addSlot(new Slot(container, SpiritTransferTableEntity.SLOT_SOURCE, 35, 16) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return LifeHelper.isLifeWeapon(stack);
            }
        });
        addSlot(new Slot(container, SpiritTransferTableEntity.SLOT_TARGET, 125, 16) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return LifeHelper.isWeaponLike(stack) && !LifeHelper.isAwakened(stack);
            }
        });
        addSlot(new Slot(container, SpiritTransferTableEntity.SLOT_MEDIUM, 80, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.SOUL_ESSENCE.get()) || stack.is(ModItems.HUMANITY.get());
            }
        });

        // 玩家背包 3×9
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // 快捷栏
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        if (container instanceof SpiritTransferTableEntity entity) {
            return net.minecraft.world.Container.stillValidBlockEntity(entity, player);
        }
        return true;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_TRANSFER) {
            return false;
        }
        if (!(container instanceof SpiritTransferTableEntity entity)) {
            return false;
        }
        SpiritTransferLogic.Result result = entity.transfer(player);
        player.displayClientMessage(Component.translatable(result.messageKey()), true);
        if (result.ok()) {
            broadcastChanges();
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return copy;
        }
        ItemStack stack = slot.getItem();
        copy = stack.copy();
        if (index < SpiritTransferTableEntity.SIZE) {
            // 台子 → 背包
            if (!this.moveItemStackTo(stack, PLAYER_INV_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            // 背包 → 台子：按物品类型找对应槽（源 / 目标 / 媒介）
            int target = -1;
            if (LifeHelper.isLifeWeapon(stack)) {
                target = SpiritTransferTableEntity.SLOT_SOURCE;
            } else if (LifeHelper.isWeaponLike(stack)) {
                target = SpiritTransferTableEntity.SLOT_TARGET;
            } else if (stack.is(ModItems.SOUL_ESSENCE.get()) || stack.is(ModItems.HUMANITY.get())) {
                target = SpiritTransferTableEntity.SLOT_MEDIUM;
            }
            if (target < 0 || !this.moveItemStackTo(stack, target, target + 1, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}
