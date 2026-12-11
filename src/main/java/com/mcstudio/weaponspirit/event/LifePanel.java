package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.evolution.EvolutionManager;
import com.mcstudio.weaponspirit.evolution.Perk;
import com.mcstudio.weaponspirit.evolution.PerkSet;
import com.mcstudio.weaponspirit.net.LifeNetwork;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifeStage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 词条面板的数据组装与服务端动作。 */
public final class LifePanel {

    private LifePanel() {
    }

    /** 读取主手武器，把面板数据推给客户端。 */
    public static void send(ServerPlayer player) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) {
            player.displayClientMessage(net.minecraft.network.chat.Component
                    .literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanel.27.0")), true);
            return;
        }
        // 同名词条合并成一行：数值累计、层数累计、只有一个开关
        List<LifeNetwork.PanelData.PerkRow> rows = new ArrayList<>();
        java.util.LinkedHashSet<Perk> seen = new java.util.LinkedHashSet<>();
        for (PerkSet.Instance instance : PerkSet.list(weapon)) {
            Perk perk = instance.perk();
            if (!seen.add(perk)) {
                continue;
            }
            String value = describe(perk, PerkSet.total(weapon, perk), PerkSet.stacks(weapon, perk));
            rows.add(new LifeNetwork.PanelData.PerkRow(perk.id(),
                    EvolutionManager.PerkText.name(new PerkSet.Instance(perk, instance.value()), weapon),
                    value, PerkSet.stacks(weapon, perk), PerkSet.isEnabled(weapon, perk),
                    PerkSet.rarityOf(perk, PerkSet.total(weapon, perk)).ordinal()));
        }
        List<LifeNetwork.PanelData.OfferRow> offers = new ArrayList<>();
        List<PerkSet.Instance> options = EvolutionManager.currentOptions(player, weapon);
        for (PerkSet.Instance option : options) {
            offers.add(new LifeNetwork.PanelData.OfferRow(
                    EvolutionManager.PerkText.name(option),
                    EvolutionManager.PerkText.describe(option),
                    option.rarity().ordinal()));
        }
        int stage = LifeStage.of(LifeHelper.kills(weapon), LifeHelper.level(weapon));
        LifeNetwork.sendPanel(player, new LifeNetwork.PanelData(
                LifeHelper.kills(weapon), stage,
                LifeStage.label(LifeHelper.personaOrCold(weapon), stage),
                LifeHelper.level(weapon), LifeHelper.points(weapon),
                PerkSet.getInt(weapon, PerkSet.TAG_TOKENS) + PerkSet.getInt(weapon, PerkSet.TAG_EPIC_TOKENS),
                LifeHelper.personaOrCold(weapon).ordinal(),
                !LifeHelper.terrainFxDisabled(player),
                (float) LifeHelper.chatMultiplier(player),
                !LifeHelper.prefFlag(player, "life_no_screenfx"),
                !LifeHelper.bloodFxDisabled(player),
                rows, offers));
    }

    private static String describe(Perk perk, double value, int stacks) {
        if (perk.virtue()) return com.mcstudio.weaponspirit.evolution.SevenVirtues.describe(perk);
        String pct = String.format(Locale.ROOT, "%.1f%%", value * 100.0D);
        String total = stacks > 1 ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanel.68.0") + String.format(Locale.ROOT, "%.1f", value * stacks) + "）" : "";
        return switch (perk) {
            case PIERCE -> String.format(Locale.ROOT, "%.0f 次穿透", value);
            case SOUL_SNATCH -> String.format(Locale.ROOT, "%.1f 秒", value * stacks);
            case BLOCK -> String.format(Locale.ROOT, "%.1f 点减伤", value);
            case FATE -> "下次多一个选项（用后消失）";
            case KILL_AURA -> "自动攻击 / 自动锁头箭";
            default -> pct + total;
        };
    }

    /** 面板里点“开/关”。 */
    public static void toggle(ServerPlayer player, String perkId) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) {
            return;
        }
        Perk perk = Perk.byId(perkId);
        if (perk == null || PerkSet.stacks(weapon, perk) <= 0) {
            return;
        }
        boolean nowEnabled = PerkSet.toggle(weapon, perk);
        com.mcstudio.weaponspirit.evolution.SevenVirtues.syncDiligenceDurability(weapon);
        player.displayClientMessage(net.minecraft.network.chat.Component
                .literal(EvolutionManager.PerkText.name(new PerkSet.Instance(perk, 0.0D), weapon)
                        + "：" + (nowEnabled ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEvents.264.1") : com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.167.0")))
                .withStyle(net.minecraft.ChatFormatting.AQUA), true);
        send(player);
    }

    /** 面板里选词条。 */
    public static void pick(ServerPlayer player, int index) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        if (EvolutionManager.pick(player, index)) {
            send(player);
        }
    }

    /** 面板开关：聊天 / 屏幕特效。 */
    /** 面板里的「发言频率」滑条。 */
    public static void setChatMultiplier(ServerPlayer player, float value) {
        LifeHelper.setChatMultiplier(player, value);
        send(player);
    }

    public static void toggleFlag(ServerPlayer player, String key) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        String tag = switch (key) {
            case "fx" -> "life_no_screenfx";
            case "bloodfx" -> "life_no_bloodfx";
            case "terrain" -> "life_no_terrain";
            default -> "life_no_chat";
        };
        boolean next = !LifeHelper.prefFlag(player, tag);
        LifeHelper.setPrefFlag(player, tag, next);
        player.displayClientMessage(net.minecraft.network.chat.Component
                .literal(switch (key) {
                    case "fx" -> "屏幕特效：";
                    case "bloodfx" -> "血枪粒子：";
                    case "terrain" -> "大招地形破坏：";
                    default -> com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanel.125.0");
                } + (next ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.167.0") : com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEvents.264.1")))
                .withStyle(net.minecraft.ChatFormatting.AQUA), true);
        send(player);
    }

    public static void reroll(ServerPlayer player) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        if (EvolutionManager.reroll(player)) {
            send(player);
        }
    }
}
