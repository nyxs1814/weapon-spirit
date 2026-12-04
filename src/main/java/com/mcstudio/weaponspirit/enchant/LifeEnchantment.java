package com.mcstudio.weaponspirit.enchant;

import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 「生命」附魔。
 *
 * 只能附在剑、弓与三叉戟上（M1 的“武器”范围按用户原文收窄到剑 + 弓）。
 * 获取途径（M4 用户定制）：附魔台永远刷不出；只能来自图书管理员的低概率交易，
 * 以及末地城 / 猪灵堡垒宝箱的中概率掉落。
 */
public class LifeEnchantment extends Enchantment {

    public LifeEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }

    @Override
    public int getMinCost(int level) {
        return 20 + (level - 1) * 30;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 45;
    }

    /** 剑与弓都能吃这个附魔；铁砧/指令走这条。 */
    @Override
    public boolean canEnchant(ItemStack stack) {
        return LifeHelper.isAllowedWeapon(stack);
    }

    /** 附魔台永不出现（M4）。 */
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isTradeable() {
        return true;
    }

    @Override
    public boolean isDiscoverable() {
        return true;
    }

    @Override
    public boolean isCurse() {
        return false;
    }
}
