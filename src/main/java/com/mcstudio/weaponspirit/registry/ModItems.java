package com.mcstudio.weaponspirit.registry;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.item.LifeFragmentItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 本模组的物品与创造模式物品栏。
 *
 * 注意：mcstudio_asset_gen 重新生成资源时会重写这个文件，
 * 重生成后记得把自定义 Item 类与「器灵」物品栏补回来。
 */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, LifeEnchant.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LifeEnchant.MOD_ID);

    /** 破碎的残片：耐久掉光后的武器，保留全部 NBT。 */
    public static final RegistryObject<Item> LIFE_FRAGMENT =
            ITEMS.register("life_fragment", () -> new LifeFragmentItem(new Item.Properties().stacksTo(1)));

    /**
     * 灵魂精粹：中间灵魂沙 + 八瓶附魔之瓶。
     * 是食物（回满饱食度 + 300 秒「灵魂饱满」），也能**右键生物**把它强化成巨兽。
     */
    public static final RegistryObject<Item> SOUL_ESSENCE =
            ITEMS.register("soul_essence", () -> new com.mcstudio.weaponspirit.item.SoulEssenceItem(
                    new Item.Properties().food(com.mcstudio.weaponspirit.item.SoulEssenceItem.food())));

    public static final RegistryObject<Item> STRONG_WILL = ITEMS.register("strong_will", () -> new com.mcstudio.weaponspirit.item.PerkChoiceItem(false));
    public static final RegistryObject<Item> DIVINE_FRAGMENT = ITEMS.register("divine_fragment", () -> new com.mcstudio.weaponspirit.item.PerkChoiceItem(true));

    /** 本模组专属创造物品栏（图鉴书走帕秋莉自己的位置，不在这里）。 */
    public static final RegistryObject<CreativeModeTab> TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.weapon_spirit.main"))
                    .icon(() -> new ItemStack(SOUL_ESSENCE.get()))
                    .displayItems((parameters, output) -> {
                        // 创造栏里的残片要有来源 NBT，否则铁砧还原会返回 null（创造模式修不了残片）
                        output.accept(sampleFragment());
                        output.accept(SOUL_ESSENCE.get());
                        output.accept(STRONG_WILL.get());
                        output.accept(DIVINE_FRAGMENT.get());
                        output.accept(lifeBook(1));
                        output.accept(lifeBook(2));
                    })
                    .build());

    /**
     * 「人性」——查拉图斯特拉成就的奖励。
     *
     * **故意不放进任何创造物品栏**（包括本模组的 TAB 与原版工具栏）：
     * 它是隐藏物品，只能靠隐藏线获得或 `/give weapon_spirit:humanity` 拿到。
     * 注册本身是公开的，所以 give / 战利品 / 指令都正常。
     */
    public static final RegistryObject<Item> HUMANITY =
            ITEMS.register("humanity", () -> new com.mcstudio.weaponspirit.item.HumanityItem(
                    new Item.Properties().stacksTo(1).food(com.mcstudio.weaponspirit.item.HumanityItem.food())));

    /** 一本「器灵」附魔书（等级 1 或 2）。 */
    /** 创造栏用的示例残片：来源是铁剑、0 杀，还原出来就是一把 1 级器灵铁剑。 */
    public static ItemStack sampleFragment() {
        ItemStack sample = new ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
        sample.enchant(com.mcstudio.weaponspirit.enchant.ModEnchantments.LIFE.get(), 1);
        return com.mcstudio.weaponspirit.util.LifeHelper.createFragment(sample);
    }

    public static ItemStack lifeBook(int level) {
        ItemStack book = new ItemStack(net.minecraft.world.item.Items.ENCHANTED_BOOK);
        net.minecraft.world.item.EnchantedBookItem.addEnchantment(book,
                new net.minecraft.world.item.enchantment.EnchantmentInstance(
                        com.mcstudio.weaponspirit.enchant.ModEnchantments.LIFE.get(),
                        Math.max(1, Math.min(2, level))));
        return book;
    }

    private ModItems() {
    }

    /** 把器灵附魔书也放进原版的「工具与实用物品」栏（与独立栏并存）。 */
    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(
            modid = LifeEnchant.MOD_ID, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
    public static final class VanillaTab {
        private VanillaTab() {
        }

        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void onBuild(net.minecraftforge.event.BuildCreativeModeTabContentsEvent event) {
            if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(lifeBook(1));
                event.accept(lifeBook(2));
            }
        }
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
