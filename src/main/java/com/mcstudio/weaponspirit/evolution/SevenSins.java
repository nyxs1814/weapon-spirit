package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.util.LifeDamageTypes;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import com.mcstudio.weaponspirit.util.WsText;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 七大罪。
 *
 * <p>七条都是**传说级、唯一**词条，只有「千杀之后、性格为傲娇或病娇」的器灵武器才可能刷到
 * （见 {@link #eligible}）；同一罪在一把武器上只会有一条。</p>
 *
 * <p>这里只放规则本身，各处的接线在调用点：伤害结算（嫉妒 / 傲慢）、暴击（暴怒）、
 * 攻速（怠惰）、每 tick 维护（暴食 / 色欲 / 暴怒 / 傲慢）、进食（暴食）。</p>
 */
public final class SevenSins {

    // ---------------------------------------------------------------- NBT / 常量

    /** 暴食：已累计的「饱食度 + 饱和度」点数（每 10 点换 0.1 攻击力）。 */
    public static final String TAG_FED_POINTS = "sin_gluttony_points";
    /** 暴食：最后一次进食的游戏刻。 */
    public static final String TAG_LAST_FED = "sin_gluttony_last_fed";

    /** 暴食：满 10 点换多少基础攻击力。 */
    public static final double GLUTTONY_ATTACK_PER_10 = 0.1D;
    /** 暴食：多久没喂就自己翻背包（游戏刻，一天 = 24000）。 */
    public static final long GLUTTONY_HUNGRY_TICKS = 24_000L;
    /** 暴食：翻不到食物时对主人造成的伤害 = 最大生命 × 这个比例。 */
    public static final float GLUTTONY_BITE_RATIO = 0.5F;

    /** 色欲：不拿在手上时多久掉 1 击杀（tick）。 */
    public static final long LUST_DRAIN_TICKS = 200L;
    /** 怠惰：蓄势满档时间（tick）。 */
    public static final long SLOTH_FULL_CHARGE_TICKS = 1_200L;
    /** 怠惰：满档时的伤害加成。 */
    public static final double SLOTH_MAX_BONUS = 6.66D;
    /** 暴怒：狂热期间每秒烧掉主人最大生命的比例。 */
    public static final double WRATH_BURN_RATIO = 0.02D;

    private static final String ATK_MODIFIER_ID = "life_sin_gluttony_attack";

    /** 真伤重入护栏：本模组自己追加的伤害不再走一遍「真实伤害」转换。 */
    private static final ThreadLocal<Boolean> IN_SIN = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private SevenSins() {
    }

    // ---------------------------------------------------------------- 抽取门槛

    /**
     * 七大罪的抽取门槛：**千杀之后的已觉醒器灵武器**。
     *
     * <p>性格限制暂时不启用：七美德还没设计，先让四种性格共用同一套池子。
     * 等美德做出来再把「只有傲娇/病娇」这条加回来（{@code LifePersona} 判断即可）。</p>
     */
    public static boolean eligible(ItemStack weapon) {
        if (weapon == null || weapon.isEmpty() || !LifeHelper.isLifeWeapon(weapon)) {
            return false;
        }
        int killGate = com.mcstudio.weaponspirit.config.LifeConfig.sinsUnlockKills();
        boolean personaGate = !com.mcstudio.weaponspirit.config.LifeConfig.moralPersonalityRestriction()
                || LifeHelper.personaOrCold(weapon) == LifePersona.TAUNT
                || LifeHelper.personaOrCold(weapon) == LifePersona.YANDERE;
        return LifeHelper.isAwakened(weapon) && (killGate == 0 || LifeHelper.kills(weapon) >= killGate)
                && personaGate;
    }

    /** 高好感门槛（千杀），与台词分层用的是同一个数。 */
    private static int LifeDialogueThreshold() {
        return com.mcstudio.weaponspirit.util.LifeDialogues.HIGH_FAVOR_KILLS;
    }

    // ---------------------------------------------------------------- 嫉妒

    /**
     * 嫉妒之罪：目标的**最大生命**比持有者高，就按差距比例追加真实伤害（封顶目标最大生命的 50%）；
     * 比持有者低，就按差距比例削减这次伤害（最多削 90%）。
     */
    public static float envyAmount(ItemStack weapon, ServerPlayer player, LivingEntity target, float amount) {
        return envySplit(weapon, player, target, amount)[0];
    }

    /**
     * 嫉妒拆成两段：{@code [0]} 是调整后的**普通伤害**（对更弱的目标按差距削减），
     * {@code [1]} 是**要单独追加的真实伤害**（对更强的目标，按差距比例，封顶目标最大生命的 50%）。
     *
     * <p>追加的那段必须走真伤通道，否则会被护甲吃掉 —— 之前的实现只是把数值加进普通伤害里，
     * 等于白给。</p>
     */
    public static float[] envySplit(ItemStack weapon, ServerPlayer player, LivingEntity target, float amount) {
        if (!PerkSet.hasSin(weapon, Perk.SIN_ENVY) || target == null || player == null) {
            return new float[]{amount, 0.0F};
        }
        float holderMax = Math.max(1.0F, player.getMaxHealth());
        float targetMax = Math.max(1.0F, target.getMaxHealth());
        double ratio = (targetMax - holderMax) / (double) holderMax;
        if (ratio > 0.0D) {
            float bonus = (float) (Math.min(0.5D, ratio) * targetMax);
            return new float[]{amount, bonus};
        }
        double cut = Math.min(0.9D, -ratio);
        return new float[]{(float) (amount * (1.0D - cut)), 0.0F};
    }

    // ---------------------------------------------------------------- 暴食

    /** 暴食：累计点数里已经兑换出的攻击力。 */
    public static double gluttonyAttackBonus(ItemStack weapon) {
        if (!PerkSet.hasSin(weapon, Perk.SIN_GLUTTONY) || !weapon.hasTag()) {
            return 0.0D;
        }
        int points = weapon.getTag().getInt(TAG_FED_POINTS);
        return (points / 10) * GLUTTONY_ATTACK_PER_10;
    }

    /**
     * 吃一份食物：把「饱食度 + 饱和度」累加进武器，满 10 点换 0.1 攻击力，零头留着下次算。
     *
     * @return 实际吃进去的点数（0 表示这份食物没有营养，不吃）
     */
    public static int feed(ServerPlayer player, ItemStack weapon, FoodProperties food) {
        if (!PerkSet.hasSin(weapon, Perk.SIN_GLUTTONY) || food == null) {
            return 0;
        }
        int gain = food.getNutrition() + Math.round(food.getSaturationModifier() * food.getNutrition() * 2.0F);
        if (gain <= 0) {
            return 0;
        }
        CompoundTag tag = weapon.getOrCreateTag();
        tag.putInt(TAG_FED_POINTS, tag.getInt(TAG_FED_POINTS) + gain);
        tag.putLong(TAG_LAST_FED, player.level().getGameTime());
        applyGluttonyAttack(player, weapon);
        return gain;
    }

    /** 把暴食的攻击力加成同步到玩家属性面板上（按武器 id 区分，换武器不会叠加）。 */
    public static void applyGluttonyAttack(ServerPlayer player, ItemStack weapon) {
        var attribute = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (attribute == null) {
            return;
        }
        // Only the current weapon may contribute a gluttony modifier.
        java.util.UUID currentId = java.util.UUID.nameUUIDFromBytes(
                (ATK_MODIFIER_ID + ":" + String.valueOf(LifeHelper.weaponIdOrNull(weapon))).getBytes());
        for (var modifier : new ArrayList<>(attribute.getModifiers())) {
            if (modifier.getName().equals("life_sin_gluttony") && !modifier.getId().equals(currentId))
                attribute.removeModifier(modifier.getId());
        }
        var existing = attribute.getModifier(java.util.UUID.nameUUIDFromBytes(
                (ATK_MODIFIER_ID + ":" + String.valueOf(LifeHelper.weaponIdOrNull(weapon))).getBytes()));
        double bonus = gluttonyAttackBonus(weapon);
        if (bonus <= 0.0D) {
            if (existing != null) {
                attribute.removeModifier(existing.getId());
            }
            return;
        }
        if (existing != null && Math.abs(existing.getAmount() - bonus) < 1.0E-4D) {
            return;
        }
        if (existing != null) {
            attribute.removeModifier(existing.getId());
        }
        attribute.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                java.util.UUID.nameUUIDFromBytes((ATK_MODIFIER_ID + ":" + LifeHelper.weaponIdOrNull(weapon)).getBytes()),
                "life_sin_gluttony", bonus,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
    }

    // ---------------------------------------------------------------- 暴怒

    /** 暴怒：必定暴击（暴击伤害翻倍由近战倍率那边处理）。 */
    public static boolean forcesCrit(ItemStack weapon) {
        return PerkSet.hasSin(weapon, Perk.SIN_WRATH);
    }

    // ---------------------------------------------------------------- 怠惰

    /** 怠惰：蓄势时长换算成的额外伤害倍率（0 → 6.66）。 */
    public static double slothBonus(long heldTicks) {
        double t = Math.max(0.0D, Math.min(1.0D, heldTicks / (double) SLOTH_FULL_CHARGE_TICKS));
        // 越握越强，后段更陡
        return SLOTH_MAX_BONUS * Math.pow(t, 1.35D);
    }

    // ---------------------------------------------------------------- 每 tick 维护

    /**
     * 每位玩家每 tick 调一次。处理暴食的饥饿、色欲的掉击杀、怠惰的蓄势与提示、
     * 暴怒的狂热自伤、傲慢的 buff 免疫。
     *
     * @param held  玩家当前主手武器（可能为空）
     * @param inHand 主手或副手是否持有该武器
     */
    public static void tick(ServerPlayer player, ItemStack held, boolean inHand) {
        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();

        // ---- 暴食：超过一天没喂 → 自己翻背包
        if (PerkSet.hasSin(held, Perk.SIN_GLUTTONY)) {
            CompoundTag tag = held.getOrCreateTag();
            long last = tag.contains(TAG_LAST_FED) ? tag.getLong(TAG_LAST_FED) : now;
            if (!tag.contains(TAG_LAST_FED)) {
                tag.putLong(TAG_LAST_FED, now);
            } else if (now - last >= GLUTTONY_HUNGRY_TICKS) {
                tag.putLong(TAG_LAST_FED, now);
                devour(player, held, tag);
            }
            applyGluttonyAttack(player, held);
        } else {
            clearGluttonyAttack(player);
        }

        // ---- 色欲：不拿在手上每 10 秒掉 1 击杀
        ItemStack lustWeapon = findSinWeapon(player, Perk.SIN_LUST);
        if (lustWeapon != null && !isHeld(player, lustWeapon)) {
            if (now >= state.sinLustNextDrain) {
                state.sinLustNextDrain = now + LUST_DRAIN_TICKS;
                int kills = LifeHelper.kills(lustWeapon);
                if (kills > 0) {
                    LifeHelper.setKills(lustWeapon, kills - 1);
                }
            }
        } else {
            state.sinLustNextDrain = now + LUST_DRAIN_TICKS;
        }

        // ---- 怠惰：蓄势计时（30 秒半档 / 60 秒满档，各打出一道剑气 + 提示）
        if (PerkSet.hasSin(held, Perk.SIN_SLOTH) && inHand) {
            var weaponId = LifeHelper.weaponId(held);
            if (state.sinSlothSince == Long.MIN_VALUE || !java.util.Objects.equals(state.sinSlothWeaponId, weaponId)) {
                state.sinSlothSince = now;
                state.sinSlothStage = 0;
                state.sinSlothWeaponId = weaponId;
            }
            long heldTicks = now - state.sinSlothSince;
            int stage = heldTicks >= SLOTH_FULL_CHARGE_TICKS ? 2 : (heldTicks >= 600L ? 1 : 0);
            if (stage > state.sinSlothStage) {
                // 只提示 + 特效，**不自动放剑气**：剑气要等真正挥剑/拉弓那一刻才发
                state.sinSlothStage = stage;
                player.displayClientMessage(net.minecraft.network.chat.Component
                        .literal(WsText.get(WsText.of(player),
                                stage == 2 ? "ui.SevenSins.slothFull" : "ui.SevenSins.slothHalf"))
                        .withStyle(stage == 2 ? net.minecraft.ChatFormatting.DARK_RED
                                : net.minecraft.ChatFormatting.RED), true);
                spawnSlothFx(player, stage == 2);
            }
            // 30 秒之后才显示蓄力条（动作栏），每 10 tick 刷一次
            if (heldTicks >= 600L && now % 10L == 0L) {
                int percent = (int) Math.min(100L, heldTicks * 100L / SLOTH_FULL_CHARGE_TICKS);
                player.displayClientMessage(net.minecraft.network.chat.Component
                        .literal(slothBar(player, percent))
                        .withStyle(net.minecraft.ChatFormatting.RED), true);
            }
        } else {
            state.sinSlothSince = Long.MIN_VALUE;
            state.sinSlothStage = 0;
            state.sinSlothWeaponId = null;
        }

        // ---- 暴怒：狂热期间每秒烧自己 2% 最大生命（至少 1 点）
        if (PerkSet.hasSin(held, Perk.SIN_WRATH) && com.mcstudio.weaponspirit.frenzy.FrenzyManager.isFrenzy(player)) {
            if (now >= state.sinWrathNextBurn) {
                state.sinWrathNextBurn = now + 20L;
                float burn = Math.max(1.0F, player.getMaxHealth() * (float) WRATH_BURN_RATIO);
                trueDamage(player, player, burn);
            }
        } else {
            state.sinWrathNextBurn = now + 20L;
        }

        // ---- 傲慢：免疫一切 buff（持续清除已有，主手/副手都算持有）
        if (blocksBuffs(player)) {
            purgeBuffs(player);
        }
    }

    /** 蓄力条文本：30 秒后开始显示，满格 100%。 */
    private static String slothBar(ServerPlayer player, int percent) {
        int filled = Math.max(0, Math.min(20, percent / 5));
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            bar.append(i < filled ? '█' : '░');
        }
        return WsText.get(WsText.of(player), "ui.SevenSins.slothBar",
                bar.toString(), String.valueOf(percent));
    }

    /**
     * 取走当前蓄势档位并清零（出手即消耗）。
     *
     * @return 0 = 没蓄够 30 秒；1 = 半档（≥30 秒）；2 = 满档（≥60 秒）
     */
    public static int consumeSloth(ServerPlayer player) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (state.sinSlothSince == Long.MIN_VALUE) {
            return 0;
        }
        int tier = state.sinSlothStage;
        state.sinSlothSince = Long.MIN_VALUE;
        state.sinSlothStage = 0;
        return Math.max(0, Math.min(2, tier));
    }

    /**
     * 当前蓄势带来的伤害加成（0 → 6.66），**不消耗**。
     *
     * <p>用于"快照"：剑气 / 爆炸箭要在消耗之前把加成取出来，才能真正吃到 666%。</p>
     */
    public static double currentSlothBonus(ServerPlayer player) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (state.sinSlothSince == Long.MIN_VALUE) {
            return 0.0D;
        }
        return slothBonus(player.level().getGameTime() - state.sinSlothSince);
    }

    /** 平 a（命中或挥空）都会**打断并重置**蓄势。 */
    public static void onSwing(ServerPlayer player) {
        consumeSloth(player);
    }

    /** 暴力找一遍背包里带某个罪的武器。 */
    private static ItemStack findSinWeapon(ServerPlayer player, Perk sin) {
        for (ItemStack stack : player.getInventory().items) {
            if (PerkSet.hasSin(stack, sin)) {
                return stack;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (PerkSet.hasSin(stack, sin)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isHeld(ServerPlayer player, ItemStack weapon) {
        return player.getMainHandItem() == weapon || player.getOffhandItem() == weapon
                || LifeHelper.sameWeapon(player.getMainHandItem(), weapon)
                || LifeHelper.sameWeapon(player.getOffhandItem(), weapon);
    }

    /** 暴食：翻背包吃掉营养最高的一份食物；没有食物就咬主人一半血。 */
    private static void devour(ServerPlayer player, ItemStack weapon, CompoundTag tag) {
        int bestSlot = -1;
        int bestGain = 0;
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (stack.isEmpty() || !stack.isEdible()) {
                continue;
            }
            FoodProperties food = stack.getItem().getFoodProperties(stack, player);
            if (food == null) {
                continue;
            }
            int gain = food.getNutrition()
                    + Math.round(food.getSaturationModifier() * food.getNutrition() * 2.0F);
            if (gain > bestGain) {
                bestGain = gain;
                bestSlot = i;
            }
        }
        if (bestSlot >= 0) {
            ItemStack food = player.getInventory().items.get(bestSlot);
            int gain = bestGain;
            food.shrink(1);
            tag.putInt(TAG_FED_POINTS, tag.getInt(TAG_FED_POINTS) + gain);
            applyGluttonyAttack(player, weapon);
            player.displayClientMessage(net.minecraft.network.chat.Component
                    .literal(WsText.get(WsText.of(player), "ui.SevenSins.gluttonyDevour"))
                    .withStyle(net.minecraft.ChatFormatting.DARK_GREEN), true);
            return;
        }
        // 翻不到食物：反噬
        float bite = player.getMaxHealth() * GLUTTONY_BITE_RATIO;
        trueDamage(player, player, bite);
        player.displayClientMessage(net.minecraft.network.chat.Component
                .literal(WsText.get(WsText.of(player), "ui.SevenSins.gluttonyBite"))
                .withStyle(net.minecraft.ChatFormatting.DARK_RED), false);
    }

    private static void clearGluttonyAttack(ServerPlayer player) {
        var attribute = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (attribute == null) {
            return;
        }
        List<java.util.UUID> ids = new ArrayList<>();
        for (var modifier : attribute.getModifiers()) {
            if (modifier.getName().equals("life_sin_gluttony")) {
                ids.add(modifier.getId());
            }
        }
        for (java.util.UUID id : ids) {
            attribute.removeModifier(id);
        }
    }

    // ---------------------------------------------------------------- 傲慢

    /** 傲慢：挡住一切 buff（正面负面、原版和模组的都挡）。 */
    public static boolean blocksBuff(ServerPlayer player, MobEffectInstance effect) {
        return blocksBuffs(player);
    }

    /** 玩家当前是否在"傲慢生效"状态（主手或副手拿着带傲慢的器灵武器）。 */
    public static boolean blocksBuffs(ServerPlayer player) {
        return PerkSet.hasSin(player.getMainHandItem(), Perk.SIN_PRIDE)
                || PerkSet.hasSin(player.getOffhandItem(), Perk.SIN_PRIDE);
    }

    /** 傲慢：无来源伤害直接免掉。 */
    public static boolean blocksSourceless(net.minecraft.world.damagesource.DamageSource source) {
        return source.getEntity() == null && source.getDirectEntity() == null;
    }

    /**
     * 清空玩家身上所有 effect。
     *
     * <p>不只调 {@code removeEffect}：有些模组的效果会在同一 tick 被自己的 tick 逻辑续期，
     * 所以这里循环清到真的空为止（最多 3 轮），再兜底走一次 {@code removeAllEffects}。</p>
     */
    private static void purgeBuffs(ServerPlayer player) {
        for (int round = 0; round < 3 && !player.getActiveEffects().isEmpty(); round++) {
            for (MobEffectInstance effect : new ArrayList<>(player.getActiveEffects())) {
                player.removeEffect(effect.getEffect());
            }
        }
        if (!player.getActiveEffects().isEmpty()) {
            player.removeAllEffects();
        }
    }

    // ---------------------------------------------------------------- 真伤

    /**
     * 打出一记**真实伤害**。
     *
     * <p>走**原版虚空伤害**（{@code minecraft:out_of_world}）并把来源指给玩家：
     * 这个伤害类型的标签是 bypasses_armor / bypasses_effects / bypasses_enchantments /
     * bypasses_invulnerability / bypasses_resistance，所以护甲、抗性提升、附魔减伤、
     * 无敌帧全部绕过 —— 下界合金甲也减不掉。</p>
     *
     * <p>之前用的是模组自己的 VOID 伤害类型，实测仍会被护甲吃，已废弃。</p>
     */
    public static void trueDamage(ServerPlayer source, LivingEntity target, float amount) {
        if (amount <= 0.0F || target == null || !target.isAlive() || target.level().isClientSide) {
            return;
        }
        Boolean outer = IN_SIN.get();
        IN_SIN.set(Boolean.TRUE);
        try {
            var registry = target.level().registryAccess()
                    .registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
            var holder = registry.getHolderOrThrow(
                    net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD);
            // 第二个参数是“直接造成者”，第三个是“真正的来源”：都指给玩家，击杀归属才正确
            target.hurt(new net.minecraft.world.damagesource.DamageSource(holder, source, source), amount);
        } finally {
            IN_SIN.set(outer);
        }
    }

    /** 本模组正在追加真实伤害（用于避免自己再触发一遍结算）。 */
    public static boolean inTrueDamage() {
        return IN_SIN.get();
    }

    // ---------------------------------------------------------------- 表现

    private static void spawnSlothFx(ServerPlayer player, boolean full) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                player.getX(), player.getY() + 0.9D, player.getZ(),
                full ? 40 : 18, 0.5D, 0.7D, 0.5D, 0.02D);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                player.getX(), player.getY() + 0.9D, player.getZ(),
                full ? 24 : 10, 0.4D, 0.6D, 0.4D, 0.08D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                net.minecraft.sounds.SoundEvents.WARDEN_HEARTBEAT,
                net.minecraft.sounds.SoundSource.PLAYERS, full ? 1.2F : 0.7F, 0.8F);
        LifeEnchant.LOGGER.debug("[weapon_spirit] 怠惰蓄势 {} ({})", full ? "满档" : "30 秒", player.getName().getString());
    }
}
