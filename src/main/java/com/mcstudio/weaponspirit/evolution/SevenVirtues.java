package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import net.minecraft.world.item.ItemStack;

/** Shared rules for the seven virtues. Runtime effects are integrated separately. */
public final class SevenVirtues {
    private SevenVirtues() { }

    /** Only selection is gated. Previously acquired or command-granted perks remain effective. */
    public static boolean eligible(ItemStack weapon) {
        if (weapon == null || weapon.isEmpty() || !LifeHelper.isLifeWeapon(weapon)
                || !LifeHelper.isAwakened(weapon)) return false;
        int gate = com.mcstudio.weaponspirit.config.LifeConfig.virtuesUnlockKills();
        if (gate > 0 && LifeHelper.kills(weapon) < gate) return false;
        if (!com.mcstudio.weaponspirit.config.LifeConfig.moralPersonalityRestriction()) return true;
        LifePersona persona = LifeHelper.personaOrCold(weapon);
        return persona == LifePersona.SUNNY || persona == LifePersona.COLD;
    }

    public static boolean active(ItemStack weapon, Perk perk) {
        return weapon != null && !weapon.isEmpty() && LifeHelper.isLifeWeapon(weapon)
                && PerkSet.stacks(weapon, perk) > 0 && PerkSet.isEnabled(weapon, perk);
    }

    /** A linear extra 150% over 600 ticks; changing weapons resets the runtime timer. */
    public static double chastityMultiplier(long heldTicks) {
        return 1.0D + 1.5D * Math.max(0.0D, Math.min(1.0D, heldTicks / 600.0D));
    }

    /** One-based effect level: 1 at zero kills, 255 at 1,000,000 kills, safely clamped. */
    public static int charityLevel(int kills) {
        return 1 + (int) (254L * Math.max(0L, Math.min(1000000L, kills)) / 1000000L);
    }

    public static double growthMultiplier(ItemStack weapon) {
        double growth = com.mcstudio.weaponspirit.util.LifeGrowth.damageMultiplier(
                LifeHelper.points(weapon), LifeHelper.level(weapon), LifeHelper.personaOrCold(weapon).isYandere());
        return active(weapon, Perk.VIRTUE_CHARITY) ? 1.0D + (growth - 1.0D) * 0.5D : growth;
    }

    public static double patienceMultiplier(int hitIndex) {
        return Math.min(7.77D, 1.0D + 0.2D * Math.max(0, Math.min(34, hitIndex - 1)));
    }

    public static int nextPatienceHit(net.minecraft.server.level.ServerPlayer player, ItemStack weapon,
                                      net.minecraft.world.entity.LivingEntity target) {
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        long now = player.level().getGameTime();
        java.util.UUID weaponId = LifeHelper.weaponId(weapon);
        if (!weaponId.equals(state.virtuePatienceWeaponId)) {
            state.virtuePatienceByTarget.clear();
            state.virtuePatienceTargetLastHit.clear();
            state.virtuePatienceFirstHitTargets.clear();
            state.virtuePatienceWeaponId = weaponId;
        }
        var expired = state.virtuePatienceTargetLastHit.entrySet().iterator();
        while (expired.hasNext()) {
            var entry = expired.next();
            if (now - entry.getValue() > 100L) {
                state.virtuePatienceByTarget.remove(entry.getKey());
                state.virtuePatienceFirstHitTargets.remove(entry.getKey());
                expired.remove();
            }
        }
        java.util.UUID targetId = target.getUUID();
        long last = state.virtuePatienceTargetLastHit.getOrDefault(targetId, now);
        if (now - last > 100L)
            state.virtuePatienceByTarget.remove(targetId);
        int hits = Math.min(101, state.virtuePatienceByTarget.getOrDefault(targetId, 0) + 1);
        state.virtuePatienceByTarget.put(targetId, hits);
        state.virtuePatienceTargetLastHit.put(targetId, now);
        state.virtuePatienceHits = hits;
        state.virtuePatienceLastHit = now;
        return hits;
    }

    public static double humilityMultiplier(ItemStack weapon) {
        if (!active(weapon, Perk.VIRTUE_HUMILITY)) return 1.0D;
        int others = 0;
        for (Perk virtue : Perk.virtues()) {
            if (virtue != Perk.VIRTUE_HUMILITY && active(weapon, virtue)) others++;
        }
        return Math.pow(1.7D, others);
    }

    /** Keep a first hit from killing its target; the caller cancels the original damage event. */
    public static void applyFirstHitProtection(net.minecraft.world.entity.LivingEntity target) {
        if (target == null || !target.isAlive()) return;
        target.setHealth(Math.max(1.0F, target.getHealth()));
    }

    public static void syncDiligenceDurability(ItemStack stack) {
        if (stack.isEmpty()) return;
        String marker = "ws_diligence_original_unbreakable";
        if (active(stack, Perk.VIRTUE_DILIGENCE)) {
            var tag = stack.getOrCreateTag();
            if (!tag.contains(marker)) tag.putBoolean(marker, tag.getBoolean("Unbreakable"));
            if (!tag.getBoolean("Unbreakable")) tag.putBoolean("Unbreakable", true);
        } else if (stack.hasTag() && stack.getTag().contains(marker)) {
            var tag = stack.getTag();
            boolean original = tag.getBoolean(marker);
            tag.remove(marker);
            if (original) tag.putBoolean("Unbreakable", true);
            else tag.remove("Unbreakable");
        }
    }

    public static void tick(net.minecraft.server.level.ServerPlayer player) {
        var state = com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            syncDiligenceDurability(stack);
            if (active(stack, Perk.VIRTUE_CHASTITY)) {
                java.util.UUID owner = LifeHelper.owner(stack);
                if (owner == null) LifeHelper.setOwner(stack, player.getUUID(), player.getName().getString());
                else if (!owner.equals(player.getUUID())) {
                    ItemStack rejected = stack.copy();
                    player.getInventory().setItem(slot, ItemStack.EMPTY);
                    var dropped = player.drop(rejected, false);
                    if (dropped != null) dropped.setPickUpDelay(20);
                }
            }
        }
        ItemStack held = player.getMainHandItem();
        long now = player.level().getGameTime();
        java.util.UUID id = LifeHelper.weaponIdOrNull(held);
        if (!java.util.Objects.equals(id, state.virtueHeldId)) {
            state.virtueHeldId = id;
            state.virtueHeldSince = now;
        }
        if (!active(held, Perk.VIRTUE_CHASTITY)) state.virtueHeldSince = now;
        if (now >= state.virtueNextHeal) {
            state.virtueNextHeal = now + 20L;
            if (active(held, Perk.VIRTUE_KINDNESS) && player.isAlive()
                    && player.getHealth() < player.getMaxHealth()) {
                float heal = (float) Math.max(1.0D, Math.ceil(player.getMaxHealth() * 0.03D));
                player.heal(heal);
            }
        }
        if (now >= state.virtueNextAura) {
            state.virtueNextAura = now + 80L;
            if (active(held, Perk.VIRTUE_CHARITY)) {
                int amplifier = charityLevel(LifeHelper.kills(held)) - 1;
                java.util.Set<net.minecraft.world.entity.LivingEntity> targets = new java.util.LinkedHashSet<>(
                        player.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                                player.getBoundingBox().inflate(15.0D),
                                e -> e.isAlive() && e.distanceToSqr(player) <= 225.0D && charityAlly(player, e)));
                if (player.isAlive()) targets.add(player);
                for (var target : targets) {
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 220, amplifier, true, false, true));
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.ABSORPTION, 220, amplifier, true, false, true));
                    float absorption = target.getAbsorptionAmount();
                    if (!Float.isFinite(absorption)) target.setAbsorptionAmount(4.0F * (amplifier + 1));
                    else if (absorption < 0.0F) target.setAbsorptionAmount(0.0F);
                }
            }
        }
        if (!state.temperanceRestore.isEmpty() && now >= state.temperanceRestoreAt) {
            boolean consumed = state.temperanceConfirmed
                    || com.mcstudio.weaponspirit.event.SevenVirtuesEvents.countMatching(player, state.temperanceRestore)
                            < state.temperanceCountBefore;
            boolean refund = consumed && active(player.getMainHandItem(), Perk.VIRTUE_TEMPERANCE)
                    && (state.temperanceConfirmed || player.getRandom().nextFloat() < 0.67F);
            if (refund) {
                ItemStack current = player.getItemInHand(state.temperanceHand);
                if (current.isEmpty() || isReturnedContainer(current, state.temperanceRestore))
                    player.setItemInHand(state.temperanceHand, state.temperanceRestore.copy());
                else if (ItemStack.isSameItemSameTags(current, state.temperanceRestore)
                        && current.getCount() < current.getMaxStackSize()) current.grow(1);
                else if (!player.getInventory().add(state.temperanceRestore.copy())) player.drop(state.temperanceRestore.copy(), false);
                state.virtueNextUse = now + 140L;
            }
            state.temperanceConfirmed = false;
            state.temperanceRestore = ItemStack.EMPTY;
            state.temperanceHand = null;
            state.temperanceRestoreAt = 0L;
        }
        if (player.tickCount % 20 == 0) {
            for (ItemStack stack : player.getInventory().items) checkCollections(player, stack);
            for (ItemStack stack : player.getInventory().offhand) checkCollections(player, stack);
            for (ItemStack stack : player.getInventory().armor) checkCollections(player, stack);
        }
    }

    private static boolean isReturnedContainer(ItemStack current, ItemStack consumed) {
        if (current.getCount() != 1) return false;
        if (current.is(net.minecraft.world.item.Items.GLASS_BOTTLE)
                && consumed.getItem() instanceof net.minecraft.world.item.PotionItem) return true;
        return current.is(net.minecraft.world.item.Items.BUCKET)
                && (consumed.getItem() instanceof net.minecraft.world.item.BucketItem
                    || consumed.getItem() instanceof net.minecraft.world.item.MilkBucketItem);
    }

    public static boolean charityAlly(net.minecraft.server.level.ServerPlayer source,
                                      net.minecraft.world.entity.LivingEntity target) {
        if (target == source) return true;
        if (target instanceof net.minecraft.world.entity.player.Player other)
            return source.getTeam() != null && source.isAlliedTo(other);
        if (target instanceof net.minecraft.world.entity.OwnableEntity pet) {
            if (source.getUUID().equals(pet.getOwnerUUID())) return true;
            var owner = pet.getOwner();
            return owner instanceof net.minecraft.world.entity.player.Player
                    && source.getTeam() != null && source.isAlliedTo(owner);
        }
        return false;
    }

    public static void checkCollections(net.minecraft.server.level.ServerPlayer player, ItemStack weapon) {
        if (weapon.isEmpty() || !LifeHelper.isLifeWeapon(weapon)) return;
        boolean sins = Perk.sins().stream().allMatch(p -> PerkSet.stacks(weapon, p) > 0);
        boolean virtues = Perk.virtues().stream().allMatch(p -> PerkSet.stacks(weapon, p) > 0);
        if (sins) com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon,
                com.mcstudio.weaponspirit.util.AdvancementGrants.LUCIFER);
        if (virtues) com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon,
                com.mcstudio.weaponspirit.util.AdvancementGrants.CRUCIFIED);
        String title = virtues ? "holy" : sins ? "demonic" : "";
        if (!title.isEmpty()) {
            var tag = weapon.getOrCreateTag();
            String marker = "ws_collection_title";
            if (!tag.contains("ws_collection_original_name"))
                tag.putString("ws_collection_original_name", net.minecraft.network.chat.Component.Serializer.toJson(weapon.getHoverName()));
            // Rebuild from the stored original name every time, so a prefix change
            // (e.g. an older "圣剑" title) migrates instead of stacking a second prefix.
            var original = net.minecraft.network.chat.Component.Serializer.fromJson(tag.getString("ws_collection_original_name"));
            if (original == null) original = weapon.getHoverName().copy();
            var name = net.minecraft.network.chat.Component.translatable("item.weapon_spirit." + title + "_prefix")
                    .append(original.copy())
                    .withStyle(virtues ? net.minecraft.ChatFormatting.GOLD : net.minecraft.ChatFormatting.RED);
            String desired = net.minecraft.network.chat.Component.Serializer.toJson(name);
            if (!desired.equals(net.minecraft.network.chat.Component.Serializer.toJson(weapon.getHoverName()))
                    || !title.equals(tag.getString(marker))) {
                weapon.setHoverName(name);
                tag.putString(marker, title);
            }
        }
    }

    public static String describe(Perk perk) {
        if (com.mcstudio.weaponspirit.util.WsText.current() == com.mcstudio.weaponspirit.util.WsText.Lang.EN) {
            return switch (perk) {
                case VIRTUE_CHASTITY -> "Owner-bound; main-hand charge grants up to +150% damage over 30 seconds";
                case VIRTUE_TEMPERANCE -> "67% refund for offhand consumables and Totems; shared 7-second cooldown";
                case VIRTUE_CHARITY -> "50% base bonus reduction; Strength and Absorption for allies and pets within 15 blocks, level 255 at 1,000,000 kills";
                case VIRTUE_DILIGENCE -> "No durability consumption; dropped weapon survives lava and the void";
                case VIRTUE_KINDNESS -> "Main hand: heal 3% maximum health each second, rounded up, minimum 1";
                case VIRTUE_PATIENCE -> "Nonlethal first ordinary hit and sword wave (except Pride true damage and forced executions); each later hit adds 20% of base damage, up to 777%; resets after a 5-second gap";
                case VIRTUE_HUMILITY -> "Each other enabled Virtue independently multiplies damage by 1.7";
                default -> "";
            };
        }
        return switch (perk) {
            case VIRTUE_CHASTITY -> "绑定主人；主手握持30秒线性获得最高+150%伤害";
            case VIRTUE_TEMPERANCE -> "副手消耗品及图腾67%不消耗；冷却7秒";
            case VIRTUE_CHARITY -> "基础加成降低50%；15格内队友和宠物获得力量与生命吸收，100万杀达255级";
            case VIRTUE_DILIGENCE -> "不消耗耐久；掉落物免疫熔岩与虚空摧毁";
            case VIRTUE_KINDNESS -> "主手持有每秒恢复最大生命3%，向上取整，至少1点";
            case VIRTUE_PATIENCE -> "普通攻击及剑气首击不杀（傲慢真伤、强制处决除外）；后续每击增加初始伤害的20%，最高777%，间隔超过5秒重置";
            case VIRTUE_HUMILITY -> "每个其他已启用美德独立乘算增加70%伤害";
            default -> "";
        };
    }
}
