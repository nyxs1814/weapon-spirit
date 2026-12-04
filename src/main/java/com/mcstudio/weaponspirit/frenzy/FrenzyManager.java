package com.mcstudio.weaponspirit.frenzy;

import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.event.LifeEvents;
import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * 连杀狂热：
 *  - 配置窗口内（默认 10 秒）击杀数达到阈值（默认 30）→ 进入狂热，冷却默认 5 分钟；
 *  - 狂热期间攻击力 / 攻击速度 +50%，直到连续 5 秒没有击杀；
 *  - 性格附带效果：高冷抗性、傲娇力量+速度、阳光持续回血（溢出转额外生命值）、病娇吸血；
 *  - 阳光的溢出治疗在狂热结束后转成额外生命值（默认 10 分钟）。
 */
public final class FrenzyManager {

    private static final UUID DAMAGE_ID = UUID.fromString("c1a0f6f2-9d61-4c47-8a3b-1f2e3d4c5b6a");
    private static final UUID SPEED_ID = UUID.fromString("d2b1f7f3-0e72-4d58-9b4c-2a3f4e5d6c7b");
    private static final UUID OVERFLOW_ID = UUID.fromString("e3c2f8f4-1f83-4e69-ac5d-3b4a5f6e7d8c");

    private FrenzyManager() {
    }

    private static int ticks(int seconds) {
        return seconds * 20;
    }

    public static boolean isFrenzy(ServerPlayer player) {
        return LifeRuntime.of(player).frenzy;
    }

    /** 纯判定，便于单测：窗口内击杀数够了、还没在狂热、冷却已好。 */
    public static boolean shouldStart(int killsInWindow, boolean alreadyFrenzy, boolean cooldownReady) {
        return !alreadyFrenzy && cooldownReady && killsInWindow >= LifeConfig.frenzyRequiredKills();
    }

    /** 词条「嗜血本能」会降低所需击杀数。 */
    public static int requiredKills(ItemStack weapon) {
        double reduce = Math.min(0.6D, com.mcstudio.weaponspirit.evolution.PerkSet.total(
                weapon, com.mcstudio.weaponspirit.evolution.Perk.FRENZY_THRESHOLD));
        return Math.max(5, (int) Math.round(LifeConfig.frenzyRequiredKills() * (1.0D - reduce)));
    }

    /** 吸血档位：等级决定起始档，连杀数每 N 个升一档，最多到最后一档。 */
    public static int lifestealTierIndex(int level, int frenzyKills) {
        int base = Math.max(0, Math.max(1, level) - 1);
        return base + frenzyKills / Math.max(1, LifeConfig.lifestealStepKills());
    }

    public static int frenzyKills(ServerPlayer player) {
        return LifeRuntime.of(player).frenzyKills;
    }

    public static double pendingOverflow(ServerPlayer player) {
        return LifeRuntime.of(player).overflow;
    }

    /** 每秒调用一次。 */
    public static void tick(ServerPlayer player) {
        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        if (state.frenzy) {
            if (now - state.lastFrenzyKill >= ticks(LifeConfig.frenzyIdleSeconds())) {
                end(player, now);
            } else {
                ItemStack weapon = LifeHelper.findAnyLifeWeapon(player);
                applyBuffs(player, weapon, state);
                if (weapon != null && LifeHelper.personaOrCold(weapon) == LifePersona.SUNNY) {
                    healOrOverflow(player, sunnyHealPerSecond(weapon), state);
                }
            }
        }
        if (state.overflowExpire > 0L && now >= state.overflowExpire) {
            clearOverflow(player, state);
        }
    }

    public static void onKill(ServerPlayer player, ItemStack weapon, LivingEntity victim) {
        long now = player.level().getGameTime();
        LifeRuntime.State state = LifeRuntime.of(player);

        state.killTicks.addLast(now);
        long window = ticks(LifeConfig.frenzyWindowSeconds());
        while (!state.killTicks.isEmpty() && now - state.killTicks.peekFirst() > window) {
            state.killTicks.removeFirst();
        }

        if (!state.frenzy && shouldStart(state.killTicks.size(), false, now >= state.frenzyCooldownUntil)
                && state.killTicks.size() >= requiredKills(weapon)) {
            state.frenzy = true;
            state.frenzyKills = 0;
            state.lastFrenzyKill = now;
            state.overflow = 0.0D;
            state.frenzyCooldownFactor = 1.0D - Math.min(0.6D,
                    com.mcstudio.weaponspirit.evolution.PerkSet.total(weapon,
                            com.mcstudio.weaponspirit.evolution.Perk.FRENZY_COOLDOWN));
            state.frenzyPowerBonus = Math.min(1.0D,
                    com.mcstudio.weaponspirit.evolution.PerkSet.total(weapon,
                            com.mcstudio.weaponspirit.evolution.Perk.FRENZY_POWER));
            applyBuffs(player, weapon, state);
            LifeEvents.forceSpeak(player, weapon, LifeDialogues.Cat.FRENZY_START);
        }

        if (state.frenzy) {
            state.frenzyKills++;
            state.lastFrenzyKill = now;
            lifesteal(player, weapon, victim, state);
            applyBuffs(player, weapon, state);
            LifeEvents.forceSpeak(player, weapon, LifeDialogues.Cat.FRENZY_KILL);
        }
    }

    /** 外部治疗（金苹果、治疗药水等）在狂热期间也会累积溢出。 */
    public static void onHeal(ServerPlayer player, float amount) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (!state.frenzy || amount <= 0.0F) {
            return;
        }
        float max = player.getMaxHealth();
        float overflow = player.getHealth() + amount - max;
        if (overflow > 0.0F) {
            state.overflow = Math.min(LifeConfig.overflowMaxHealth(), state.overflow + overflow);
        }
    }

    public static void forceStop(ServerPlayer player) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (state.frenzy) {
            end(player, player.level().getGameTime());
        }
    }

    // ------------------------------------------------------------------ 内部

    private static void end(ServerPlayer player, long now) {
        LifeRuntime.State state = LifeRuntime.of(player);
        state.frenzy = false;
        state.frenzyCooldownUntil = now + ticks((int) Math.round(
                LifeConfig.frenzyCooldownSeconds() * Math.max(0.2D, state.frenzyCooldownFactor)));
        removeAttribute(player, DAMAGE_ID, Attributes.ATTACK_DAMAGE);
        removeAttribute(player, SPEED_ID, Attributes.ATTACK_SPEED);

        float bonus = (float) Math.min(LifeConfig.overflowMaxHealth(), state.overflow);
        state.overflow = 0.0D;
        if (bonus > 0.01F) {
            clearOverflow(player, state);
            AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                maxHealth.addTransientModifier(new AttributeModifier(OVERFLOW_ID, "life_overflow",
                        bonus, AttributeModifier.Operation.ADDITION));
                state.overflowApplied = bonus;
                state.overflowExpire = now + ticks(LifeConfig.overflowSeconds());
            }
        }

        ItemStack weapon = LifeHelper.findAnyLifeWeapon(player);
        if (weapon != null) {
            LifeEvents.forceSpeak(player, weapon, LifeDialogues.Cat.FRENZY_END);
        }
    }

    private static void clearOverflow(ServerPlayer player, LifeRuntime.State state) {
        removeAttribute(player, OVERFLOW_ID, Attributes.MAX_HEALTH);
        state.overflowApplied = 0.0F;
        state.overflowExpire = 0L;
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void removeAttribute(ServerPlayer player, UUID id, net.minecraft.world.entity.ai.attributes.Attribute attribute) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null && instance.getModifier(id) != null) {
            instance.removeModifier(id);
        }
    }

    private static void applyBuffs(ServerPlayer player, ItemStack weapon, LifeRuntime.State state) {
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            if (damage.getModifier(DAMAGE_ID) == null) {
                damage.addTransientModifier(new AttributeModifier(DAMAGE_ID, "life_frenzy_damage",
                        LifeConfig.frenzyDamageBonus() + state.frenzyPowerBonus,
                        AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null) {
            if (speed.getModifier(SPEED_ID) == null) {
                speed.addTransientModifier(new AttributeModifier(SPEED_ID, "life_frenzy_speed",
                        LifeConfig.frenzySpeedBonus() + state.frenzyPowerBonus,
                        AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
        if (weapon == null) {
            return;
        }
        int level = Math.max(1, LifeHelper.level(weapon));
        LifePersona persona = LifeHelper.personaOrCold(weapon);
        switch (persona) {
            case COLD -> applyEffect(player, MobEffects.DAMAGE_RESISTANCE, LifeConfig.coldResistanceLevel(), level);
            case TAUNT -> {
                applyEffect(player, MobEffects.DAMAGE_BOOST, LifeConfig.tauntStrengthLevel(), level);
                applyEffect(player, MobEffects.MOVEMENT_SPEED, LifeConfig.tauntSpeedLevel(), level);
            }
            case SUNNY -> {
                // 回血由 tick 自己算，这样溢出可以精确计入
            }
            case YANDERE -> {
                // 吸血在击杀时结算
            }
        }
    }

    private static void applyEffect(ServerPlayer player, MobEffect effect, int baseAmplifier, int level) {
        int amplifier = Math.max(0, baseAmplifier * level - 1);
        player.addEffect(new MobEffectInstance(effect, 60, amplifier, true, false, true));
    }

    private static float sunnyHealPerSecond(ItemStack weapon) {
        int level = Math.max(1, LifeHelper.level(weapon));
        return LifeConfig.sunnyRegenLevel() * level;
    }

    private static void lifesteal(ServerPlayer player, ItemStack weapon, LivingEntity victim, LifeRuntime.State state) {
        if (LifeHelper.personaOrCold(weapon) != LifePersona.YANDERE) {
            return;
        }
        int level = Math.max(1, LifeHelper.level(weapon));
        int tierIndex = lifestealTierIndex(level, state.frenzyKills);
        double tier = LifeConfig.lifestealTier(tierIndex);
        float damage = (float) Math.max(1.0D, player.getAttributeValue(Attributes.ATTACK_DAMAGE));
        healOrOverflow(player, (float) (damage * tier), state);
    }

    private static void healOrOverflow(ServerPlayer player, float amount, LifeRuntime.State state) {
        if (amount <= 0.0F) {
            return;
        }
        float max = player.getMaxHealth();
        float room = Math.max(0.0F, max - player.getHealth());
        float healing = Math.min(amount, room);
        if (healing > 0.0F) {
            player.heal(healing);
        }
        float overflow = amount - healing;
        if (overflow > 0.0F && state.frenzy) {
            state.overflow = Math.min(LifeConfig.overflowMaxHealth(), state.overflow + overflow);
        }
    }
}
