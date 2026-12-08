package com.mcstudio.weaponspirit.util;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * 「灵魂精粹 / 人性」对生物使用的强化（第 10 期）。
 *
 * 设计目的（用户原话）：让**不作弊**也能做「大卫与歌利亚」——需要击杀最大生命 ≥ 666 的生物。
 * 灵魂精粹给的是基础值的 **10 倍**（+1000 生命上限 / +100 攻击 / +100 护甲），
 * 「人性」给基础值（+100 / +10 / +10）。
 *
 * 实现注意：
 *  - 属性修饰符用**固定 UUID**，再次使用就把已有数额累加（而不是堆一堆新修饰符），避免 NBT 越滚越大；
 *  - 免疫玩家：玩家有自己的属性和平衡，绝不能让他们互相加；
 *  - `addPermanentModifier` 会写进生物 NBT，跨存档/重启都保留，正好符合“养一个巨兽”的玩法。
 */
public final class LifeEmpower {

    // 第 11 期按用户要求互换：人性更强，精粹较弱
    public static final double ESSENCE_HEALTH = 100.0D;
    public static final double ESSENCE_ATTACK = 10.0D;
    public static final double ESSENCE_ARMOR = 10.0D;

    public static final double HUMANITY_HEALTH = 1_000.0D;
    public static final double HUMANITY_ATTACK = 100.0D;
    public static final double HUMANITY_ARMOR = 100.0D;

    private LifeEmpower() {
    }

    /** 能不能对目标使用：任意生物，**除了玩家**。 */
    public static boolean canEmpower(LivingEntity target) {
        return target != null && target.isAlive() && !(target instanceof Player);
    }

    /**
     * 强化目标并返回是否成功。
     *
     * @param strength 倍率：灵魂精粹 10、人性 1（都基于“+100 生命 / +10 攻击 / +10 护甲”）
     */
    public static boolean empower(LivingEntity target, double strength) {
        if (!canEmpower(target)) {
            return false;
        }
        apply(target, Attributes.MAX_HEALTH, "empower_health", 100.0D * strength);
        apply(target, Attributes.ATTACK_DAMAGE, "empower_attack", 10.0D * strength);
        apply(target, Attributes.ARMOR, "empower_armor", 10.0D * strength);
        // 上限涨了，顺手把血补满（否则新上限要慢慢回）
        target.setHealth(target.getMaxHealth());
        // 让它别被自然刷掉（只有 Mob 有这个方法）
        if (target instanceof net.minecraft.world.entity.Mob mob) {
            mob.setPersistenceRequired();
        }

        if (target.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ENCHANTED_HIT,
                    target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                    40, 0.6D, 0.8D, 0.6D, 0.25D);
            level.sendParticles(ParticleTypes.SOUL,
                    target.getX(), target.getY() + 0.4D, target.getZ(),
                    20, 0.4D, 0.3D, 0.4D, 0.02D);
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8F, 0.7F);
        }
        return true;
    }

    private static void apply(LivingEntity target, Attribute attribute, String name, double amount) {
        AttributeInstance instance = target.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        UUID id = UUID.nameUUIDFromBytes(("weapon_spirit:" + name).getBytes(StandardCharsets.UTF_8));
        AttributeModifier existing = instance.getModifier(id);
        double total = amount + (existing == null ? 0.0D : existing.getAmount());
        if (existing != null) {
            instance.removeModifier(id);
        }
        instance.addPermanentModifier(new AttributeModifier(id, "weapon_spirit:" + name, total,
                AttributeModifier.Operation.ADDITION));
    }

    /** 统一的使用反馈（动作栏，不刷屏）。 */
    public static void feedback(Player player, LivingEntity target, double strength, String itemName) {
        if (player == null) {
            return;
        }
        player.displayClientMessage(Component.literal("「" + itemName + "」→「"
                        + target.getName().getString() + com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEmpower.103.0") + (int) (100 * strength)
                        + com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEmpower.104.0") + (int) (10 * strength) + com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEmpower.104.1") + (int) (10 * strength))
                .withStyle(ChatFormatting.DARK_PURPLE), true);
    }

    /** 对玩家使用时的一句提示。 */
    public static void refusePlayer(Player player, String itemName) {
        if (player != null) {
            player.displayClientMessage(Component.literal("「" + itemName + com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEmpower.111.1"))
                    .withStyle(ChatFormatting.GRAY), true);
        }
    }
}
