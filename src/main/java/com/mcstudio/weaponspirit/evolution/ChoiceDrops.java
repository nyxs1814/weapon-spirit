package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class ChoiceDrops {
    private ChoiceDrops() {}
    public static boolean succeeds(double health,double threshold,double probability,double roll) {
        return Double.isFinite(health) && health>=threshold && probability>0 && roll<probability;
    }
    public static void onSpiritKill(ServerPlayer player,LivingEntity victim) {
        double health=victim.getMaxHealth();
        if(succeeds(health,LifeConfig.STRONG_WILL_HP.get(),LifeConfig.STRONG_WILL_CHANCE.get(),player.getRandom().nextDouble()))
            drop(player,new ItemStack(ModItems.STRONG_WILL.get()));
        if(succeeds(health,LifeConfig.DIVINE_FRAGMENT_HP.get(),LifeConfig.DIVINE_FRAGMENT_CHANCE.get(),player.getRandom().nextDouble()))
            drop(player,new ItemStack(ModItems.DIVINE_FRAGMENT.get()));
    }
    private static void drop(ServerPlayer player,ItemStack stack) {
        var entity=new ItemEntity(player.level(),player.getX(),player.getY(),player.getZ(),stack);
        entity.setDeltaMovement(0,0.08,0);
        entity.setDefaultPickUpDelay();
        player.level().addFreshEntity(entity);
    }
}
