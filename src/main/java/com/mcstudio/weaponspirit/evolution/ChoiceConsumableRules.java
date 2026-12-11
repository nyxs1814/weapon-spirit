package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.TridentItem;
import java.util.*;

/** Server-side eligibility shared by the consumable chooser and confirmation. */
public final class ChoiceConsumableRules {
    private ChoiceConsumableRules() {}
    public static PerkSet.Instance roll(Perk perk, net.minecraft.util.RandomSource random, boolean legendary) {
        if (legendary) return PerkSet.roll(perk, random, false, Perk.Rarity.LEGENDARY);
        double span=perk.max()-perk.min();
        double value=perk.min()+span*(0.70D+random.nextDouble()*0.219D);
        if (perk==Perk.PIERCE) {
            double lower=Math.ceil(perk.min()+span*0.70D);
            double upper=Math.ceil(perk.min()+span*0.92D)-1;
            value=Math.max(lower,Math.min(upper,Math.round(value)));
        }
        return new PerkSet.Instance(perk,value);
    }

    public static List<Perk> eligible(ItemStack weapon, boolean legendary) {
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) return List.of();
        List<Perk> result=new ArrayList<>();
        for (Perk perk:Perk.values()) {
            if ((!legendary && perk.legendary()) || !perk.fits(weapon.getItem() instanceof BowItem)) continue;
            if (!legendary && perk.max() == perk.min()) continue;
            if (perk==Perk.ENDER_HUNTER || perk==Perk.LONGINUS) continue;
            if (weapon.getItem() instanceof TridentItem && perk==Perk.SWEEP) continue;
            if (perk.sin() && (!SevenSins.eligible(weapon) || PerkSet.stacks(weapon,perk)>0)) continue;
            if (perk.virtue() && (!SevenVirtues.eligible(weapon) || PerkSet.stacks(weapon,perk)>0)) continue;
            if ((perk==Perk.ULT_COST || perk==Perk.ULT_CD) && !UltimateManager.unlocked(weapon)) continue;
            result.add(perk);
        }
        return List.copyOf(result);
    }
}
