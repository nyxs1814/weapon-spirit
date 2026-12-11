package com.mcstudio.weaponspirit.evolution;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/** A Kill Aura arrow is a one-impact homing shot; it must not continue through targets. */
public final class KillAuraArrow extends Arrow {
    public KillAuraArrow(EntityType<? extends Arrow> type, Level level) { super(type, level); }
    public KillAuraArrow(Level level, ServerPlayer owner) { super(level, owner); }

    @Override
    protected void onHitEntity(net.minecraft.world.phys.EntityHitResult hit) {
        if (hit.getEntity() instanceof LivingEntity target && target != getOwner()) {
            // Run vanilla damage and enchantment hooks first, then end this homing shot.
            super.onHitEntity(hit);
            discard();
        } else if (targetIsOwner(hit)) {
            discard();
        } else {
            super.onHitEntity(hit);
        }
    }

    public void applyEntityImpact(net.minecraft.world.phys.EntityHitResult hit) { onHitEntity(hit); }

    private boolean targetIsOwner(net.minecraft.world.phys.EntityHitResult hit) {
        return getOwner() != null && hit.getEntity().getUUID().equals(getOwner().getUUID());
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        discard();
    }
}
