package com.mcstudio.weaponspirit.dev;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid=LifeEnchant.MOD_ID,value=Dist.CLIENT)
public final class KillAuraClientProbe {
    private record Sample(net.minecraft.world.phys.Vec3 pos,net.minecraft.world.phys.Vec3 motion) {}
    private static final Map<UUID,Sample> LAST=new HashMap<>();
    private KillAuraClientProbe() {}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        var mc=Minecraft.getInstance(); if(mc.level==null || mc.player==null) return;
        for(var entity:mc.level.entitiesForRendering()) {
            if(!(entity instanceof AbstractArrow arrow) || !arrow.getPersistentData().getBoolean("ws_kill_aura_arrow")) continue;
            Sample now=new Sample(arrow.position(),arrow.getDeltaMovement()); Sample old=LAST.put(arrow.getUUID(),now);
            if(old==null || old.pos().distanceToSqr(now.pos())>0.0001 || old.motion().distanceToSqr(now.motion())>0.0001) {
                String owner=arrow.getOwner()==null?"null":arrow.getOwner().getUUID().toString();
                LifeEnchant.LOGGER.info("[KILL_AURA_TRACE][CLIENT][TICK] clientTick={} id={} pos={} motion={} owner={} localPlayer={} delta={} removed={} onGround={}",
                        mc.level.getGameTime(),arrow.getUUID(),arrow.position(),arrow.getDeltaMovement(),owner,
                        mc.player.getUUID(),old==null?"first":arrow.position().subtract(old.pos()),arrow.isRemoved(),arrow.onGround());
                LifeProbe.logThrottled("ka-client:"+arrow.getUUID(),50L,"KILL_AURA_CLIENT","CLIENT tick=%d id=%s pos=%s motion=%s owner=%s player=%s delta=%s removed=%s onGround=%s",
                        mc.level.getGameTime(),arrow.getUUID(),arrow.position(),arrow.getDeltaMovement(),owner,
                        mc.player.getUUID(),old==null?"first":arrow.position().subtract(old.pos()),arrow.isRemoved(),arrow.onGround());
            }
        }
        if (LAST.size()>512) LAST.clear();
    }
}
