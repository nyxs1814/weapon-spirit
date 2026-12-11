package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.evolution.Perk;
import com.mcstudio.weaponspirit.evolution.SevenVirtues;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Small untextured additive cross and tapered movement ribbon. Client-only. */
@Mod.EventBusSubscriber(modid=LifeEnchant.MOD_ID, value=Dist.CLIENT)
public final class LifeClientChastity {
    private static UUID weapon;
    private static int charge;
    private static boolean previousFirstPerson;
    private record Sample(Vec3 position, long time) {}
    private static final Deque<Sample> samples = new ArrayDeque<>();
    private static Vec3 previousPlayer;
    private static Vec3 hand(RenderLevelStageEvent e) {
        var camera=e.getCamera();
        Vec3 right=new Vec3(new org.joml.Vector3f(1,0,0).rotate(camera.rotation()));
        Vec3 up=new Vec3(new org.joml.Vector3f(0,1,0).rotate(camera.rotation()));
        Vec3 forward=new Vec3(new org.joml.Vector3f(0,0,1).rotate(camera.rotation()));
        if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            var p=Minecraft.getInstance().player;
            Vec3 bodyRight=new Vec3(1,0,0).yRot((float)Math.toRadians(-p.yBodyRot));
            double side=p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1;
            return p.getPosition(e.getPartialTick()).add(0,0.95,0)
                    .add(bodyRight.scale(-0.38*side)).add(p.getLookAngle().scale(0.25));
        }
        double halfHeight=0.65*Math.tan(Math.toRadians(Minecraft.getInstance().options.fov().get()/2.0));
        double aspect=Minecraft.getInstance().getWindow().getWidth()/(double)Math.max(1,Minecraft.getInstance().getWindow().getHeight());
        return camera.getPosition().add(forward.scale(0.65))
                .add(right.scale(-halfHeight*aspect*0.92*(Minecraft.getInstance().player.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1))).add(up.scale(-halfHeight*0.88));
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        if(e.phase!=TickEvent.Phase.END) return;
        var mc=Minecraft.getInstance(); var p=mc.player;
        if(p==null || mc.level==null) { weapon=null; charge=0; samples.clear(); previousPlayer=null; return; }
        if(mc.isPaused()) return;
        var stack=p.getMainHandItem(); UUID id=LifeHelper.weaponIdOrNull(stack);
        if(!SevenVirtues.active(stack,Perk.VIRTUE_CHASTITY)) { weapon=null; charge=0; samples.clear(); previousPlayer=null; return; }
        if(!Objects.equals(id,weapon)) { weapon=id; charge=0; samples.clear(); previousPlayer=null; }
        charge=Math.min(600,charge+1);
        if(charge<600) { samples.clear(); previousPlayer=null; }

    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES || charge<300
                || Minecraft.getInstance().player==null || !LifeClientScreenFx.allowed()
                || com.mcstudio.weaponspirit.config.LifeConfig.fxIntensity()<=0) return;
        float strength=0.15F+0.85F*(charge-300)/300F;
        Vec3 camera=e.getCamera().getPosition(), worldHand=hand(e), center=worldHand.subtract(camera);
        boolean firstPerson=Minecraft.getInstance().options.getCameraType().isFirstPerson();
        if(firstPerson!=previousFirstPerson) { samples.clear(); previousPlayer=null; previousFirstPerson=firstPerson; }
        long now=System.nanoTime();
        Vec3 playerPosition=Minecraft.getInstance().player.getPosition(e.getPartialTick());
        if(charge>=600 && !Minecraft.getInstance().isPaused()) {
            if(previousPlayer!=null && previousPlayer.distanceToSqr(playerPosition)>16) samples.clear();
            if(previousPlayer!=null && previousPlayer.distanceToSqr(playerPosition)>0.0000001)
                samples.addFirst(new Sample(worldHand,now));
            previousPlayer=playerPosition;
        }
        while(!samples.isEmpty() && (now-samples.peekLast().time()>1_400_000_000L || samples.size()>240)) samples.removeLast();
        Vec3 right=new Vec3(new org.joml.Vector3f(1,0,0).rotate(e.getCamera().rotation()));
        Vec3 up=new Vec3(new org.joml.Vector3f(0,1,0).rotate(e.getCamera().rotation()));
        var matrix=e.getPoseStack().last().pose();
        RenderSystem.enableBlend(); RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false); RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var b=Tesselator.getInstance().getBuilder(); b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        double size=0.11+0.13*strength;
        // Four concave, pointed petals rather than two intersecting bars.
        star(b,matrix,center,right,up,size*1.45,strength*0.13F);
        star(b,matrix,center,right,up,size,strength);
        if(charge>=600) {
            var points=new ArrayList<Vec3>();
            points.add(worldHand);
            for(var sample:samples) points.add(sample.position());
            for(int i=0;i+1<points.size();i++) {
                Vec3 a=points.get(i).subtract(camera), c=points.get(i+1).subtract(camera);
                if(a.distanceToSqr(c)<0.00001) continue;
                double w=0.065*Math.pow(1.0-i/(double)points.size(),1.5);
                Vec3 edge=c.subtract(a).cross(a.scale(-1)).normalize().scale(w);
                vertex(b,matrix,a.add(edge),0.5F*(1-i/(float)points.size()));
                vertex(b,matrix,a.subtract(edge),0.5F*(1-i/(float)points.size()));
                vertex(b,matrix,c.subtract(edge.scale(0.7)),0.3F*(1-i/(float)points.size()));
                vertex(b,matrix,c.add(edge.scale(0.7)),0.3F*(1-i/(float)points.size()));
            }
        }
        BufferUploader.drawWithShader(b.end());
        RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.defaultBlendFunc(); RenderSystem.disableBlend();
    }
    private static void star(BufferBuilder b,org.joml.Matrix4f m,Vec3 c,Vec3 right,Vec3 up,double size,float alpha) {
        for(int quadrant=0;quadrant<4;quadrant++) {
            double start=quadrant*Math.PI/2;
            for(int j=0;j<10;j++) {
                double t=start+j*Math.PI/20, u=start+(j+1)*Math.PI/20;
                Vec3 a=c.add(right.scale(Math.pow(Math.cos(t),3)*size)).add(up.scale(Math.pow(Math.sin(t),3)*size));
                Vec3 z=c.add(right.scale(Math.pow(Math.cos(u),3)*size)).add(up.scale(Math.pow(Math.sin(u),3)*size));
                vertex(b,m,c,alpha); vertex(b,m,a,alpha*0.08F);
                vertex(b,m,z,alpha*0.08F); vertex(b,m,c,alpha);
            }
        }
    }
    private static void vertex(BufferBuilder b,org.joml.Matrix4f m,Vec3 v,float a) {
        b.vertex(m,(float)v.x,(float)v.y,(float)v.z).color(1F,0.91F,0.63F,a).endVertex();
    }
}
