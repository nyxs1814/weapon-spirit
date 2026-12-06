package com.mcstudio.weaponspirit.registry;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.block.SpiritTransferMenu;
import com.mcstudio.weaponspirit.block.SpiritTransferTableBlock;
import com.mcstudio.weaponspirit.block.SpiritTransferTableEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 「灵体转移台」的全部注册项。
 *
 * <p>单独放一个类里，**不改动既有的 {@link ModItems} / {@link ModBlocks}**——
 * 那两个文件里是已经发布过的内容，能跑就不碰（用户要求）。</p>
 */
public final class ModTransferStation {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, LifeEnchant.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, LifeEnchant.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, LifeEnchant.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, LifeEnchant.MOD_ID);

    /** 灵体转移台方块。 */
    public static final RegistryObject<Block> TABLE = BLOCKS.register("spirit_transfer_table",
            SpiritTransferTableBlock::new);

    /** 它的方块物品（进创造栏由 {@code ModTransferStationTab} 负责）。 */
    public static final RegistryObject<Item> TABLE_ITEM = ITEMS.register("spirit_transfer_table",
            () -> new BlockItem(TABLE.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<SpiritTransferTableEntity>> TABLE_ENTITY =
            BLOCK_ENTITIES.register("spirit_transfer_table",
                    () -> BlockEntityType.Builder.of(SpiritTransferTableEntity::new, TABLE.get()).build(null));

    /**
     * 菜单类型。
     *
     * <p>不需要额外数据包：服务端用 {@code SimpleMenuProvider} 把方块实体塞进去，
     * 客户端用同一构造器造一个占位容器，槽位内容由原版容器同步包填充。</p>
     */
    public static final RegistryObject<MenuType<SpiritTransferMenu>> TABLE_MENU =
            MENUS.register("spirit_transfer_table", () -> IForgeMenuType.create(
                    (windowId, inv, data) -> new SpiritTransferMenu(windowId, inv)));

    private ModTransferStation() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
    }

    /** 创造栏用的方块物品（供事件订阅者取用，避免直接引用 RegistryObject 顺序问题）。 */
    public static Item item() {
        return TABLE_ITEM.get();
    }
}
