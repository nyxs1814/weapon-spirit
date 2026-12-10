package com.mcstudio.weaponspirit.net;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 只服务一个用途：把“哪把武器替你挡了刀”告诉客户端，让客户端把不死图腾动画换成这把武器。
 */
public final class LifeNetwork {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(LifeEnchant.MOD_ID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    private LifeNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(GuardPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(GuardPacket::encode)
                .decoder(GuardPacket::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        if (FMLEnvironment.dist.isClient()) {
                            // 只在客户端走这条分支，服务端不会加载这个类
                            com.mcstudio.weaponspirit.client.LifeClientOverlay.onGuard(msg);
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();

        CHANNEL.messageBuilder(UltimateRequest.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UltimateRequest::encode)
                .decoder(UltimateRequest::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.evolution.UltimateManager.trigger(
                                    player, player.getMainHandItem());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();

        CHANNEL.messageBuilder(ChatMultPacket.class, 13, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ChatMultPacket::encode)
                .decoder(ChatMultPacket::decode)
                .consumerMainThread((packet, context) -> {
                    var player = context.get().getSender();
                    if (player != null) {
                        com.mcstudio.weaponspirit.util.LifeHelper.setChatMultiplier(player, packet.value());
                        com.mcstudio.weaponspirit.event.LifePanel.send(player);
                    }
                })
                .add();
        CHANNEL.messageBuilder(TogglePacket.class, 2, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TogglePacket::encode)
                .decoder(TogglePacket::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.event.LifeEvents.applyToggle(player, msg.key());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(HoldPacket.class, 3, NetworkDirection.PLAY_TO_SERVER)
                .encoder(HoldPacket::encode)
                .decoder(HoldPacket::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.event.LifeEvents.applyAttackHold(player, msg.held());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(SwingPacket.class, 14, NetworkDirection.PLAY_TO_SERVER)
                .encoder((packet, buffer) -> { })
                .decoder(buffer -> new SwingPacket())
                .consumerMainThread((packet, context) -> {
                    var player = context.get().getSender();
                    if (player != null) {
                        // 空挥：客户端打不到实体时才会发这个包（“剑气”词条靠它触发）
                        // 怠惰：挥空同样算一次出手；近战武器把蓄势化成十字剑气（弓箭走拉弓路径）
                        var swingWeapon = player.getMainHandItem();
                        if (com.mcstudio.weaponspirit.util.LifeHelper.isLifeWeapon(swingWeapon)) {
                            double slothBonus = com.mcstudio.weaponspirit.evolution.SevenSins.currentSlothBonus(player);
                            int slothTier = com.mcstudio.weaponspirit.evolution.SevenSins.consumeSloth(player);
                            if (slothTier > 0 && !(swingWeapon.getItem() instanceof net.minecraft.world.item.BowItem)) {
                                com.mcstudio.weaponspirit.evolution.PerkEffects.sinSwordWave(player,
                                        slothTier == 2 ? 10.0D : 5.0D, slothBonus);
                            }
                            com.mcstudio.weaponspirit.evolution.PerkEffects.airSwordWave(player);
                        }
                        context.get().setPacketHandled(true);
                    }
                })
                .add();
        CHANNEL.messageBuilder(PanelRequest.class, 5, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PanelRequest::encode)
                .decoder(PanelRequest::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.event.LifePanel.send(player);
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(PanelData.class, 6, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PanelData::encode)
                .decoder(PanelData::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        // 面板是纯客户端的东西，服务端不该碰；由客户端在启动时注册回调
                        if (panelOpener != null) {
                            panelOpener.accept(msg);
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();

        // 客户端把自己的界面语言报给服务端：重生会换新的 ServerPlayer，getLanguage() 会变回默认值，
        // 所以语言必须由客户端主动说、服务端自己存。
        CHANNEL.messageBuilder(LangPacket.class, 22, NetworkDirection.PLAY_TO_SERVER)
                .encoder(LangPacket::encode)
                .decoder(LangPacket::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.util.WsText.rememberLanguage(player, msg.code());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();

        CHANNEL.messageBuilder(SwordWaveFx.class, 21, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SwordWaveFx::encode)
                .decoder(SwordWaveFx::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        if (FMLEnvironment.dist.isClient()) {
                            com.mcstudio.weaponspirit.client.LifeClientSwordWave.add(
                                    msg.x(), msg.y(), msg.z(),
                                    msg.dirX(), msg.dirY(), msg.dirZ(),
                                    msg.fromRight(), msg.persona(), msg.length(), msg.cross());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();

        CHANNEL.messageBuilder(StopUsePacket.class, 20, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StopUsePacket::encode)
                .decoder(StopUsePacket::decode)
                .consumerMainThread((packet, context) -> {
                    var mc = net.minecraft.client.Minecraft.getInstance();
                    if (mc.player != null) {
                        mc.player.stopUsingItem();
                    }
                })
                .add();
        CHANNEL.messageBuilder(PerkToggle.class, 7, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PerkToggle::encode)
                .decoder(PerkToggle::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.event.LifePanel.toggle(player, msg.perkId());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(EvoPick.class, 8, NetworkDirection.PLAY_TO_SERVER)
                .encoder(EvoPick::encode)
                .decoder(EvoPick::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.event.LifePanel.pick(player, msg.index());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(EvoReroll.class, 9, NetworkDirection.PLAY_TO_SERVER)
                .encoder(EvoReroll::encode)
                .decoder(EvoReroll::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.event.LifePanel.reroll(player);
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();        CHANNEL.messageBuilder(BlackHoleFx.class, 12, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(BlackHoleFx::encode)
                .decoder(BlackHoleFx::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        if (FMLEnvironment.dist.isClient()) {
                            com.mcstudio.weaponspirit.client.LifeClientBlackHole.spawn(
                                    msg.x(), msg.y(), msg.z(), msg.durationTicks());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(PanelFlag.class, 11, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PanelFlag::encode)
                .decoder(PanelFlag::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        var player = ctx.get().getSender();
                        if (player != null) {
                            com.mcstudio.weaponspirit.event.LifePanel.toggleFlag(player, msg.key());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();
        CHANNEL.messageBuilder(UltimateFxPacket.class, 4, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(UltimateFxPacket::encode)
                .decoder(UltimateFxPacket::decode)
                .consumerMainThread((msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        if (FMLEnvironment.dist.isClient()) {
                            // 第 4 期：屏幕柔光层（LifeClientGlow）已删除 —— 它每次大招都铺一层
                            // 全屏填充 + α0.55 的四边色带，是“画面晃眼、糊成一片”的主因。
                            // 现在视觉全部交给世界里的 3D 几何 + 轻微边缘分级（LifeClientScreenFx）。
                            com.mcstudio.weaponspirit.client.LifeClientWorldFx.start(
                                    msg.personaOrdinal(), msg.x(), msg.y(), msg.z(), msg.durationTicks(),
                                    msg.casterId());
                            com.mcstudio.weaponspirit.client.LifeClientScreenFx.start(
                                    msg.personaOrdinal(), msg.durationTicks());
                            // 3D 实体特效（光柱 / 浮游炮 / 空间裂隙 / 日轮模型）
                            com.mcstudio.weaponspirit.client.LifeClientUltimate3D.start(
                                    msg.personaOrdinal(), msg.bow(), msg.durationTicks(), msg.x(), msg.y(),
                                    msg.z(), msg.casterId(), msg.stage(), msg.pillars(), msg.funnelCount(),
                                    msg.dirX(), msg.dirY(), msg.dirZ(), msg.lifeTicks(), msg.anchored());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                })
                .add();
    }

    /**
     * 大招领域：把“谁开的领域、开多久、长什么样”告诉附近客户端。
     *
     * 第 4 期加了三个字段：阶段、光柱计划（相对施法者的偏移 + 半径 + 落下的延迟 tick）、浮游炮数量。
     * 客户端不需要再猜“特效该长多大”，直接按服务端算好的形状画。
     *
     * 第 5 期（修正）再加三个：**施法瞬间的位置与朝向**、**特效存活 tick** 和 **是否锚定在世界坐标**。
     * 单次爆发（傲娇 / 病娇）是“一刀劈出去”的一次性演出：
     *  - 必须锚在**施法时**的位置，不能每帧跟着玩家走（否则玩家一转身，裂缝就跟着漂）；
     *  - 沿施法方向**迅速推进**，lifeTicks 用完立刻消失。
     */
    public record UltimateFxPacket(int personaOrdinal, boolean bow, int durationTicks,
                                   double x, double y, double z, int casterId,
                                   int stage, java.util.List<com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan> pillars,
                                   int funnelCount,
                                   float dirX, float dirY, float dirZ, int lifeTicks, boolean anchored) {
        public static void encode(UltimateFxPacket packet, FriendlyByteBuf buffer) {
            buffer.writeByte(packet.personaOrdinal);
            buffer.writeBoolean(packet.bow);
            buffer.writeVarInt(packet.durationTicks);
            buffer.writeDouble(packet.x());
            buffer.writeDouble(packet.y());
            buffer.writeDouble(packet.z());
            buffer.writeVarInt(packet.casterId());
            buffer.writeVarInt(packet.stage());
            buffer.writeVarInt(packet.funnelCount());
            buffer.writeVarInt(packet.pillars().size());
            for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan pillar : packet.pillars()) {
                buffer.writeFloat((float) pillar.dx());
                buffer.writeFloat((float) pillar.dy());
                buffer.writeFloat((float) pillar.dz());
                buffer.writeFloat((float) pillar.radius());
                buffer.writeVarInt(pillar.delayTicks());
            }
            buffer.writeFloat(packet.dirX());
            buffer.writeFloat(packet.dirY());
            buffer.writeFloat(packet.dirZ());
            buffer.writeVarInt(packet.lifeTicks());
            buffer.writeBoolean(packet.anchored());
        }

        public static UltimateFxPacket decode(FriendlyByteBuf buffer) {
            int personaOrdinal = buffer.readByte();
            boolean bow = buffer.readBoolean();
            int durationTicks = buffer.readVarInt();
            double x = buffer.readDouble();
            double y = buffer.readDouble();
            double z = buffer.readDouble();
            int casterId = buffer.readVarInt();
            int stage = buffer.readVarInt();
            int funnelCount = buffer.readVarInt();
            int pillarCount = buffer.readVarInt();
            java.util.List<com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan> pillars =
                    new java.util.ArrayList<>(pillarCount);
            for (int i = 0; i < pillarCount; i++) {
                pillars.add(new com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan(
                        buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                        buffer.readFloat(), buffer.readVarInt()));
            }
            return new UltimateFxPacket(personaOrdinal, bow, durationTicks, x, y, z, casterId,
                    stage, java.util.List.copyOf(pillars), funnelCount,
                    buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readVarInt(), buffer.readBoolean());
        }
    }

    /** 发给领域周围 128 格内的玩家（远处玩家看不到也就不用渲染）。 */
    public static void sendUltimateFx(ServerPlayer caster, com.mcstudio.weaponspirit.util.LifePersona persona,
                                      boolean bow, int durationTicks) {
        sendUltimateFx(caster, persona, bow, durationTicks, 0, java.util.List.of(), 0,
                0.0F, 0.0F, 1.0F, durationTicks, false);
    }

    /** 带形状信息的版本：光柱计划 + 浮游炮数量 + 阶段。 */
    public static void sendUltimateFx(ServerPlayer caster, com.mcstudio.weaponspirit.util.LifePersona persona,
                                      boolean bow, int durationTicks, int stage,
                                      java.util.List<com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan> pillars,
                                      int funnelCount) {
        sendUltimateFx(caster, persona, bow, durationTicks, stage, pillars, funnelCount,
                0.0F, 0.0F, 1.0F, durationTicks, false);
    }

    /** 完整版本：额外带施法朝向、特效存活 tick 与是否锚定世界坐标。 */
    public static void sendUltimateFx(ServerPlayer caster, com.mcstudio.weaponspirit.util.LifePersona persona,
                                      boolean bow, int durationTicks, int stage,
                                      java.util.List<com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan> pillars,
                                      int funnelCount, float dirX, float dirY, float dirZ,
                                      int lifeTicks, boolean anchored) {
        var packet = new UltimateFxPacket(persona.ordinal(), bow, durationTicks,
                caster.getX(), caster.getY(), caster.getZ(), caster.getId(),
                stage, java.util.List.copyOf(pillars), funnelCount,
                dirX, dirY, dirZ, lifeTicks, anchored);
        for (ServerPlayer target : caster.server.getPlayerList().getPlayers()) {
            if (target.level() == caster.level() && target.distanceTo(caster) <= 128.0D) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> target), packet);
            }
        }
    }
    /** 客户端告诉我们“左键是否按住”——服务端读不到按键，只能靠它。 */
    public record HoldPacket(boolean held) {
        public static void encode(HoldPacket packet, FriendlyByteBuf buffer) {
            buffer.writeBoolean(packet.held);
        }

        public static HoldPacket decode(FriendlyByteBuf buffer) {
            return new HoldPacket(buffer.readBoolean());
        }
    }

    public static void sendHold(boolean held) {
        CHANNEL.sendToServer(new HoldPacket(held));
    }

    /** 客户端空挥（左键没打到实体）→ 服务端结算「剑气」词条。 */
    public static void sendSwing() {
        CHANNEL.sendToServer(new SwingPacket());
    }

    /** 空挥包（无载荷，只表示“我挥了一下”）。 */
    public record SwingPacket() {
        public static void encode(SwingPacket packet, FriendlyByteBuf buffer) {
        }

        public static SwingPacket decode(FriendlyByteBuf buffer) {
            return new SwingPacket();
        }
    }

    public static void sendUltimateRequest() {
        CHANNEL.sendToServer(new UltimateRequest());
    }

    public static void sendChatMult(float value) {
        CHANNEL.sendToServer(new ChatMultPacket(value));
    }

    /** 面板里的「发言频率」滑条。 */
    public record ChatMultPacket(float value) {
        public static void encode(ChatMultPacket packet, FriendlyByteBuf buffer) {
            buffer.writeFloat(packet.value());
        }

        public static ChatMultPacket decode(FriendlyByteBuf buffer) {
            return new ChatMultPacket(buffer.readFloat());
        }
    }

    public static void sendToggle(String key) {
        CHANNEL.sendToServer(new TogglePacket(key));
    }

    /** 开关类按键（自动连击）走这个包。 */
    public record TogglePacket(String key) {
        public static void encode(TogglePacket packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.key, 16);
        }

        public static TogglePacket decode(FriendlyByteBuf buffer) {
            return new TogglePacket(buffer.readUtf(16));
        }
    }

    /** 客户端按下大招键 → 服务端结算（按键可在游戏里改）。 */
    public record UltimateRequest() {
        public static void encode(UltimateRequest packet, FriendlyByteBuf buffer) {
        }

        public static UltimateRequest decode(FriendlyByteBuf buffer) {
            return new UltimateRequest();
        }
    }


    // ------------------------------------------------------------------ 词条面板

    public record PanelRequest() {
        public static void encode(PanelRequest packet, FriendlyByteBuf buffer) {
        }

        public static PanelRequest decode(FriendlyByteBuf buffer) {
            return new PanelRequest();
        }
    }

    public record PerkToggle(String perkId) {
        public static void encode(PerkToggle packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.perkId, 32);
        }

        public static PerkToggle decode(FriendlyByteBuf buffer) {
            return new PerkToggle(buffer.readUtf(32));
        }
    }

    public record EvoPick(int index) {
        public static void encode(EvoPick packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.index);
        }

        public static EvoPick decode(FriendlyByteBuf buffer) {
            return new EvoPick(buffer.readVarInt());
        }
    }

    public record EvoReroll() {
        public static void encode(EvoReroll packet, FriendlyByteBuf buffer) {
        }

        public static EvoReroll decode(FriendlyByteBuf buffer) {
            return new EvoReroll();
        }
    }

    /** 面板数据（服务端 → 客户端）。 */
    public record PanelData(int kills, int stage, String stageName, int level, double points, int tokens,
                            int personaOrdinal, boolean terrainOn,
                            float chatMult, boolean screenFxOn, boolean bloodFxOn,
                            java.util.List<PerkRow> perks, java.util.List<OfferRow> offers) {

        /** rarity = Perk.Rarity.ordinal()，客户端据此上色。 */
        public record PerkRow(String id, String name, String value, int stacks, boolean enabled, int rarity) {
        }

        public record OfferRow(String name, String detail, int rarity) {
        }

        public static void encode(PanelData packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.kills());
            buffer.writeVarInt(packet.stage());
            buffer.writeUtf(packet.stageName(), 48);
            buffer.writeVarInt(packet.level());
            buffer.writeDouble(packet.points());
            buffer.writeVarInt(packet.tokens());
            buffer.writeVarInt(packet.personaOrdinal());
            buffer.writeBoolean(packet.terrainOn());
            buffer.writeFloat(packet.chatMult());
            buffer.writeBoolean(packet.screenFxOn());
            buffer.writeBoolean(packet.bloodFxOn());
            buffer.writeVarInt(packet.perks().size());
            for (PerkRow row : packet.perks()) {
                buffer.writeUtf(row.id(), 32);
                buffer.writeUtf(row.name(), 48);
                buffer.writeUtf(row.value(), 96);
                buffer.writeVarInt(row.stacks());
                buffer.writeBoolean(row.enabled());
                buffer.writeVarInt(row.rarity());
            }
            buffer.writeVarInt(packet.offers().size());
            for (OfferRow row : packet.offers()) {
                buffer.writeUtf(row.name(), 48);
                buffer.writeUtf(row.detail(), 160);
                buffer.writeVarInt(row.rarity());
            }
        }

        public static PanelData decode(FriendlyByteBuf buffer) {
            int kills = buffer.readVarInt();
            int stage = buffer.readVarInt();
            String stageName = buffer.readUtf(48);
            int level = buffer.readVarInt();
            double points = buffer.readDouble();
            int tokens = buffer.readVarInt();
            int personaOrdinal = buffer.readVarInt();
            boolean terrainOn = buffer.readBoolean();
            float chatMult = buffer.readFloat();
            boolean screenFxOn = buffer.readBoolean();
            boolean bloodFxOn = buffer.readBoolean();
            int perkCount = buffer.readVarInt();
            java.util.List<PerkRow> perks = new java.util.ArrayList<>(perkCount);
            for (int i = 0; i < perkCount; i++) {
                perks.add(new PerkRow(buffer.readUtf(32), buffer.readUtf(48), buffer.readUtf(96),
                        buffer.readVarInt(), buffer.readBoolean(), buffer.readVarInt()));
            }
            int offerCount = buffer.readVarInt();
            java.util.List<OfferRow> offers = new java.util.ArrayList<>(offerCount);
            for (int i = 0; i < offerCount; i++) {
                offers.add(new OfferRow(buffer.readUtf(48), buffer.readUtf(160), buffer.readVarInt()));
            }
            return new PanelData(kills, stage, stageName, level, points, tokens, personaOrdinal,
                    terrainOn, chatMult, screenFxOn, bloodFxOn, perks, offers);
        }
    }

    /** 服务端替玩家放箭后，让客户端同步「松手」，避免客户端本地再生成一支幽灵箭。 */
    public static void sendStopUse(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new StopUsePacket());
    }

    /** 客户端收到后停止使用物品（拉弓状态）。 */
    public record StopUsePacket() {
        public static void encode(StopUsePacket packet, FriendlyByteBuf buffer) {
        }

        public static StopUsePacket decode(FriendlyByteBuf buffer) {
            return new StopUsePacket();
        }
    }

    /** 客户端启动时注入「打开面板」的回调，服务端永远不会加载到 Screen 类。 */
    public static java.util.function.Consumer<PanelData> panelOpener;

    public record BlackHoleFx(double x, double y, double z, int durationTicks) {
        public static void encode(BlackHoleFx packet, FriendlyByteBuf buffer) {
            buffer.writeDouble(packet.x());
            buffer.writeDouble(packet.y());
            buffer.writeDouble(packet.z());
            buffer.writeVarInt(packet.durationTicks());
        }

        public static BlackHoleFx decode(FriendlyByteBuf buffer) {
            return new BlackHoleFx(buffer.readDouble(), buffer.readDouble(), buffer.readDouble(),
                    buffer.readVarInt());
        }
    }

    /**
     * 一道剑气：起点、朝向、从哪一侧挥出、性格（上色）、长度。
     *
     * <p>左右交替由服务端决定并随包下发，这样同一个玩家的剑气在所有客户端看到的
     * 方向是一致的，不会各算各的。</p>
     */
    public record SwordWaveFx(double x, double y, double z,
                              float dirX, float dirY, float dirZ,
                              boolean fromRight, int persona, float length, boolean cross) {
        public static void encode(SwordWaveFx packet, FriendlyByteBuf buffer) {
            buffer.writeDouble(packet.x());
            buffer.writeDouble(packet.y());
            buffer.writeDouble(packet.z());
            buffer.writeFloat(packet.dirX());
            buffer.writeFloat(packet.dirY());
            buffer.writeFloat(packet.dirZ());
            buffer.writeBoolean(packet.fromRight());
            buffer.writeVarInt(packet.persona());
            buffer.writeFloat(packet.length());
            buffer.writeBoolean(packet.cross());
        }

        public static SwordWaveFx decode(FriendlyByteBuf buffer) {
            return new SwordWaveFx(buffer.readDouble(), buffer.readDouble(), buffer.readDouble(),
                    buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readBoolean(), buffer.readVarInt(), buffer.readFloat(), buffer.readBoolean());
        }
    }

    /** 把一道剑气广播给附近客户端（含自己）。 */
    public static void sendSwordWave(ServerPlayer caster, double x, double y, double z,
                                     float dirX, float dirY, float dirZ, boolean cross,
                                     boolean fromRight, int persona, float length) {
        var packet = new SwordWaveFx(x, y, z, dirX, dirY, dirZ, fromRight, persona, length, cross);
        for (ServerPlayer target : caster.server.getPlayerList().getPlayers()) {
            if (target.level() == caster.level() && target.distanceTo(caster) <= 48.0D) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> target), packet);
            }
        }
    }

    /** 把黑洞位置广播给附近客户端渲染。 */
    public static void sendBlackHole(ServerPlayer caster, double x, double y, double z, int durationTicks) {
        var packet = new BlackHoleFx(x, y, z, durationTicks);
        for (ServerPlayer target : caster.server.getPlayerList().getPlayers()) {
            if (target.level() == caster.level() && target.distanceTo(caster) <= 64.0D) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> target), packet);
            }
        }
    }

    /** 客户端上报界面语言（进服 / 改语言后各发一次）。 */
    public static void sendLanguage(String code) {
        CHANNEL.sendToServer(new LangPacket(code));
    }

    public record LangPacket(String code) {
        public static void encode(LangPacket packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.code(), 16);
        }

        public static LangPacket decode(FriendlyByteBuf buffer) {
            return new LangPacket(buffer.readUtf(16));
        }
    }

    public static void sendPanelRequest() {
        CHANNEL.sendToServer(new PanelRequest());
    }

    public static void sendPerkToggle(String perkId) {
        CHANNEL.sendToServer(new PerkToggle(perkId));
    }

    public static void sendEvoPick(int index) {
        CHANNEL.sendToServer(new EvoPick(index));
    }

    public static void sendEvoReroll() {
        CHANNEL.sendToServer(new EvoReroll());
    }

    public record PanelFlag(String key) {
        public static void encode(PanelFlag packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.key, 16);
        }

        public static PanelFlag decode(FriendlyByteBuf buffer) {
            return new PanelFlag(buffer.readUtf(16));
        }
    }

    public static void sendPanelFlag(String key) {
        CHANNEL.sendToServer(new PanelFlag(key));
    }

    public static void sendPanel(ServerPlayer player, PanelData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), data);
    }
    public static void sendGuard(ServerPlayer player, ItemStack weapon, boolean destroyed) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new GuardPacket(weapon.copy(), destroyed));
    }

    public record GuardPacket(ItemStack weapon, boolean destroyed) {

        public static void encode(GuardPacket packet, FriendlyByteBuf buffer) {
            buffer.writeItem(packet.weapon);
            buffer.writeBoolean(packet.destroyed);
        }

        public static GuardPacket decode(FriendlyByteBuf buffer) {
            return new GuardPacket(buffer.readItem(), buffer.readBoolean());
        }
    }
}
