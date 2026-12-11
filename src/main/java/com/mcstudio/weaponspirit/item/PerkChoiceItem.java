package com.mcstudio.weaponspirit.item;

import com.mcstudio.weaponspirit.evolution.*;
import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.*;
import net.minecraft.network.chat.Component;
import java.util.*;

/** Closing the menu is free; server confirms weapon identity before consuming. */
public final class PerkChoiceItem extends Item {
    private final boolean legendary;
    public PerkChoiceItem(boolean legendary) { super(new Properties().stacksTo(64).rarity(legendary?Rarity.EPIC:Rarity.RARE)); this.legendary=legendary; }
    @Override public InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, Player player, InteractionHand hand) {
        ItemStack item=player.getItemInHand(hand);
        if(hand!=InteractionHand.OFF_HAND) return InteractionResultHolder.pass(item);
        var options=ChoiceConsumableRules.eligible(player.getMainHandItem(),legendary);
        if(options.isEmpty()) return InteractionResultHolder.fail(item);
        if(player instanceof ServerPlayer server) {
            UUID weapon=LifeHelper.weaponId(player.getMainHandItem());
            server.openMenu(new SimpleMenuProvider((id,inv,p)->new ChoiceMenu(id,inv,this,weapon,options),getDescription()));
        }
        return InteractionResultHolder.sidedSuccess(item,level.isClientSide);
    }
    private static final class ChoiceMenu extends ChestMenu {
        private final PerkChoiceItem item;
        private final UUID weapon;
        private final List<Perk> options;
        private final List<PerkSet.Instance> rolls = new ArrayList<>();
        private boolean chosen;
        ChoiceMenu(int id,Inventory inv,PerkChoiceItem item,UUID weapon,List<Perk> options) {
            super(MenuType.GENERIC_9x6,id,inv,new SimpleContainer(54),6);
            this.item=item; this.weapon=weapon; this.options=options;
            for(int i=0;i<Math.min(54,options.size());i++) {
                Perk perk=options.get(i);
                rolls.add(ChoiceConsumableRules.roll(perk,inv.player.getRandom(),item.legendary));
                ItemStack icon=new ItemStack(Items.ENCHANTED_BOOK);
                icon.setHoverName(Component.translatable("perk.weapon_spirit."+perk.id()));
                var lore = new net.minecraft.nbt.ListTag();
                lore.add(net.minecraft.nbt.StringTag.valueOf(Component.Serializer.toJson(Component.literal(
                        EvolutionManager.PerkText.describe(rolls.get(i))))));
                icon.getOrCreateTagElement("display").put("Lore",lore);
                getSlot(i).set(icon);
            }
        }
        @Override public void clicked(int slot,int button,ClickType type,Player player) {
            if(!(player instanceof ServerPlayer server) || chosen || slot<0 || slot>=options.size() || slot>=54
                    || type!=ClickType.PICKUP || button!=0) return;
            var stack=player.getMainHandItem(); Perk perk=options.get(slot);
            if(!weapon.equals(LifeHelper.weaponIdOrNull(stack)) || !player.getOffhandItem().is(item)
                    || !ChoiceConsumableRules.eligible(stack,item.legendary).contains(perk)) { server.closeContainer(); return; }
            var roll=rolls.get(slot);
            PerkSet.add(stack,perk,roll.value());
            SevenVirtues.syncDiligenceDurability(stack);
            SevenVirtues.checkCollections(server,stack);
            player.getOffhandItem().shrink(1);
            chosen=true; server.closeContainer();
        }
        @Override public ItemStack quickMoveStack(Player p,int slot) { return ItemStack.EMPTY; }
    }
}
