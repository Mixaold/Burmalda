package com.mixaold.burmalda.network;

import com.mixaold.burmalda.chat.ActivationHandler;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffManager;
import com.mixaold.burmalda.debuff.DebuffRegistry;
import com.mixaold.burmalda.debuff.solo.KolesoUdachiDebuff;
import com.mixaold.burmalda.menu.MenuWhitelist;
import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Compact 2-packet (S2C + C2S) networking layer spanning Fabric, Forge, and NeoForge across MC 1.16.5 - 26.4.1.
 * All 27 legacy helper methods remain source-compatible across every debuff and screen.
 */
public final class BurmaldaNetwork {

    // ---- S2C opcodes ----
    public static final byte S2C_DEBUFF_ASSIGNED    = 1;
    public static final byte S2C_DEBUFF_CLEARED     = 2;
    public static final byte S2C_GROUP_START        = 3;
    public static final byte S2C_GROUP_ENDED        = 4;
    public static final byte S2C_GROUP_DONE         = 5;
    public static final byte S2C_TIMER_SYNC         = 6;
    public static final byte S2C_MOD_ACTIVATED      = 7;
    public static final byte S2C_OBSHCHAGA_LINK     = 8;
    public static final byte S2C_ANNOUNCEMENT       = 9;
    public static final byte S2C_DEBUFF_FAILED      = 10;
    public static final byte S2C_WHEEL_SKIP         = 11;
    public static final byte S2C_CASINO_OPEN        = 12;
    public static final byte S2C_CASINO_RESULT      = 13;
    public static final byte S2C_CASINO_TIMEOUT     = 14;
    public static final byte S2C_GUIDE_OPEN         = 15;
    public static final byte S2C_READY_UPDATE       = 16;
    public static final byte S2C_START_COUNTDOWN    = 17;
    public static final byte S2C_GUIDE_CANCELLED    = 18;
    public static final byte S2C_OPEN_MENU          = 19;
    public static final byte S2C_WHITELIST_SYNC     = 20;
    public static final byte S2C_EVENT_TIMER        = 21;

    // ---- C2S opcodes ----
    public static final byte C2S_CASINO_SPIN        = 1;
    public static final byte C2S_PLAYER_READY       = 2;
    public static final byte C2S_PLAYER_CANCEL      = 3;
    public static final byte C2S_ASSIGN_DEBUFF      = 4;
    public static final byte C2S_WHITELIST_TOGGLE   = 5;
    public static final byte C2S_CLEAR_DEBUFFS      = 6;

    private static volatile Consumer<S2CPacket> clientHandler;

    public static void setClientHandler(Consumer<S2CPacket> handler) {
        clientHandler = handler;
    }

    public static void handleS2COnClient(S2CPacket pkt) {
        Consumer<S2CPacket> h = clientHandler;
        if (h != null) h.accept(pkt);
    }

    // ---- Packet classes ----

    public static final class S2CPacket
            //? if (fabric || neoforge) && >=1.21 {
            implements net.minecraft.network.protocol.common.custom.CustomPacketPayload
            //? } elif neoforge {
            /*implements net.minecraft.network.protocol.common.custom.CustomPacketPayload
            *///? }
    {
        //? if (fabric || neoforge) && >=1.21 {
        public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<S2CPacket> TYPE =
                new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(BurmaldaCompat.id("burmalda", "s2c"));
        public static final net.minecraft.network.codec.StreamCodec<FriendlyByteBuf, S2CPacket> STREAM_CODEC =
                net.minecraft.network.codec.StreamCodec.of(S2CPacket::writeBuf, S2CPacket::readBuf);
        @Override
        public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
            return TYPE;
        }
        //? } elif neoforge {
        /*public static final net.minecraft.resources.ResourceLocation ID = BurmaldaCompat.id("burmalda", "s2c");
        @Override public void write(FriendlyByteBuf buf) { writeBuf(buf, this); }
        @Override public net.minecraft.resources.ResourceLocation id() { return ID; }
        *///? } elif fabric {
        /*public static final net.minecraft.resources.ResourceLocation ID = BurmaldaCompat.id("burmalda", "s2c");
        *///? }

        public final byte op;
        public final String a, b, c, d;
        public final int i1, i2;
        public final boolean flag;

        public S2CPacket(byte op, String a, String b, String c, String d, int i1, int i2, boolean flag) {
            this.op = op;
            this.a = a == null ? "" : a;
            this.b = b == null ? "" : b;
            this.c = c == null ? "" : c;
            this.d = d == null ? "" : d;
            this.i1 = i1;
            this.i2 = i2;
            this.flag = flag;
        }

        public static void writeBuf(FriendlyByteBuf buf, S2CPacket p) {
            buf.writeByte(p.op);
            buf.writeUtf(p.a, 32767);
            buf.writeUtf(p.b, 32767);
            buf.writeUtf(p.c, 32767);
            buf.writeUtf(p.d, 32767);
            buf.writeVarInt(p.i1);
            buf.writeVarInt(p.i2);
            buf.writeBoolean(p.flag);
        }

        public static S2CPacket readBuf(FriendlyByteBuf buf) {
            byte op = buf.readByte();
            String a = buf.readUtf(32767);
            String b = buf.readUtf(32767);
            String c = buf.readUtf(32767);
            String d = buf.readUtf(32767);
            int i1 = buf.readVarInt();
            int i2 = buf.readVarInt();
            boolean flag = buf.readBoolean();
            return new S2CPacket(op, a, b, c, d, i1, i2, flag);
        }
    }

    public static final class C2SPacket
            //? if (fabric || neoforge) && >=1.21 {
            implements net.minecraft.network.protocol.common.custom.CustomPacketPayload
            //? } elif neoforge {
            /*implements net.minecraft.network.protocol.common.custom.CustomPacketPayload
            *///? }
    {
        //? if (fabric || neoforge) && >=1.21 {
        public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<C2SPacket> TYPE =
                new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(BurmaldaCompat.id("burmalda", "c2s"));
        public static final net.minecraft.network.codec.StreamCodec<FriendlyByteBuf, C2SPacket> STREAM_CODEC =
                net.minecraft.network.codec.StreamCodec.of(C2SPacket::writeBuf, C2SPacket::readBuf);
        @Override
        public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
            return TYPE;
        }
        //? } elif neoforge {
        /*public static final net.minecraft.resources.ResourceLocation ID = BurmaldaCompat.id("burmalda", "c2s");
        @Override public void write(FriendlyByteBuf buf) { writeBuf(buf, this); }
        @Override public net.minecraft.resources.ResourceLocation id() { return ID; }
        *///? } elif fabric {
        /*public static final net.minecraft.resources.ResourceLocation ID = BurmaldaCompat.id("burmalda", "c2s");
        *///? }

        public final byte op;
        public final String a, b;
        public final boolean flag;

        public C2SPacket(byte op, String a, String b, boolean flag) {
            this.op = op;
            this.a = a == null ? "" : a;
            this.b = b == null ? "" : b;
            this.flag = flag;
        }

        public static void writeBuf(FriendlyByteBuf buf, C2SPacket p) {
            buf.writeByte(p.op);
            buf.writeUtf(p.a, 32767);
            buf.writeUtf(p.b, 32767);
            buf.writeBoolean(p.flag);
        }

        public static C2SPacket readBuf(FriendlyByteBuf buf) {
            byte op = buf.readByte();
            String a = buf.readUtf(32767);
            String b = buf.readUtf(32767);
            boolean flag = buf.readBoolean();
            return new C2SPacket(op, a, b, flag);
        }
    }

    // ---- Transport wiring ----

    //? if forge && >=1.20.4 {
    /*private static net.minecraftforge.network.SimpleChannel FORGE_CHANNEL;
    *///? } elif forge {
    /*private static net.minecraftforge.network.simple.SimpleChannel FORGE_CHANNEL;
    *///? }

    public static void registerServer() {
        //? if fabric && >=1.21 {
        //? if >=26.1 {
        /*net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(S2CPacket.TYPE, S2CPacket.STREAM_CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.serverboundPlay().register(C2SPacket.TYPE, C2SPacket.STREAM_CODEC);
        *///? } else {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(S2CPacket.TYPE, S2CPacket.STREAM_CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playC2S().register(C2SPacket.TYPE, C2SPacket.STREAM_CODEC);
        //? }
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(C2SPacket.TYPE, (pkt, ctx) -> {
            ServerPlayer sp = ctx.player();
            MinecraftServer srv = BurmaldaCompat.server(sp);
            if (srv != null) srv.execute(() -> handleC2S(sp, pkt));
        });
        //? } elif fabric {
        /*net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(C2SPacket.ID, (server, player, handler, buf, sender) -> {
            C2SPacket pkt = C2SPacket.readBuf(buf);
            server.execute(() -> handleC2S(player, pkt));
        });
        *///? } elif forge && >=1.20.4 {
        /*FORGE_CHANNEL = net.minecraftforge.network.ChannelBuilder.named(BurmaldaCompat.id("burmalda", "main"))
                .networkProtocolVersion(1)
                .optional()
                .simpleChannel();
        FORGE_CHANNEL.messageBuilder(S2CPacket.class, 0)
                .encoder((p, b) -> S2CPacket.writeBuf(b, p))
                .decoder(S2CPacket::readBuf)
                .consumerMainThread((p, ctx) -> handleS2COnClient(p))
                .add();
        FORGE_CHANNEL.messageBuilder(C2SPacket.class, 1)
                .encoder((p, b) -> C2SPacket.writeBuf(b, p))
                .decoder(C2SPacket::readBuf)
                .consumerMainThread((p, ctx) -> {
                    ServerPlayer sp = ctx.getSender();
                    if (sp != null) handleC2S(sp, p);
                })
                .add();
        *///? } elif forge {
        /*final String proto = "1";
        FORGE_CHANNEL = net.minecraftforge.network.NetworkRegistry.newSimpleChannel(
                BurmaldaCompat.id("burmalda", "main"),
                () -> proto,
                v -> proto.equals(v) || net.minecraftforge.network.NetworkRegistry.ABSENT.equals(v) || net.minecraftforge.network.NetworkRegistry.ACCEPTVANILLA.equals(v),
                v -> proto.equals(v) || net.minecraftforge.network.NetworkRegistry.ABSENT.equals(v) || net.minecraftforge.network.NetworkRegistry.ACCEPTVANILLA.equals(v));
        //? if >=1.19.2 {
        FORGE_CHANNEL.messageBuilder(S2CPacket.class, 0)
                .encoder((p, b) -> S2CPacket.writeBuf(b, p))
                .decoder(S2CPacket::readBuf)
                .consumerMainThread((p, ctxSup) -> handleS2COnClient(p))
                .add();
        FORGE_CHANNEL.messageBuilder(C2SPacket.class, 1)
                .encoder((p, b) -> C2SPacket.writeBuf(b, p))
                .decoder(C2SPacket::readBuf)
                .consumerMainThread((p, ctxSup) -> {
                    ServerPlayer sp = ctxSup.get().getSender();
                    if (sp != null) handleC2S(sp, p);
                })
                .add();
        //? } else {
        FORGE_CHANNEL.messageBuilder(S2CPacket.class, 0)
                .encoder((p, b) -> S2CPacket.writeBuf(b, p))
                .decoder(S2CPacket::readBuf)
                .consumer((p, ctxSup) -> {
                    ctxSup.get().enqueueWork(() -> handleS2COnClient(p));
                    ctxSup.get().setPacketHandled(true);
                })
                .add();
        FORGE_CHANNEL.messageBuilder(C2SPacket.class, 1)
                .encoder((p, b) -> C2SPacket.writeBuf(b, p))
                .decoder(C2SPacket::readBuf)
                .consumer((p, ctxSup) -> {
                    ServerPlayer sp = ctxSup.get().getSender();
                    ctxSup.get().enqueueWork(() -> { if (sp != null) handleC2S(sp, p); });
                    ctxSup.get().setPacketHandled(true);
                })
                .add();
        //? }
        *///? }
    }

    //? if neoforge && >=1.21 {
    /*public static void registerNeoForge(net.neoforged.bus.api.IEventBus modBus) {
        modBus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) -> {
            net.neoforged.neoforge.network.registration.PayloadRegistrar reg = e.registrar("burmalda").versioned("1").optional();
            reg.playToClient(S2CPacket.TYPE, S2CPacket.STREAM_CODEC, (pkt, ctx) -> ctx.enqueueWork(() -> handleS2COnClient(pkt)));
            reg.playToServer(C2SPacket.TYPE, C2SPacket.STREAM_CODEC, (pkt, ctx) -> ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer) handleC2S((ServerPlayer) ctx.player(), pkt);
            }));
        });
    }
    *///? } elif neoforge {
    /*public static void registerNeoForge(net.neoforged.bus.api.IEventBus modBus) {
        modBus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent e) -> {
            net.neoforged.neoforge.network.registration.IPayloadRegistrar reg = e.registrar("burmalda").versioned("1").optional();
            reg.play(S2CPacket.ID, S2CPacket::readBuf, h -> h.client((pkt, ctx) -> ctx.workHandler().execute(() -> handleS2COnClient(pkt))));
            reg.play(C2SPacket.ID, C2SPacket::readBuf, h -> h.server((pkt, ctx) -> ctx.workHandler().execute(() -> {
                ctx.player().ifPresent(pl -> { if (pl instanceof ServerPlayer) handleC2S((ServerPlayer) pl, pkt); });
            })));
        });
    }
    *///? }

    public static void registerClientReceiver() {
        //? if fabric && >=1.21 {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(S2CPacket.TYPE, (pkt, ctx) ->
                ctx.client().execute(() -> handleS2COnClient(pkt)));
        //? } elif fabric {
        /*net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(S2CPacket.ID, (client, handler, buf, sender) -> {
            S2CPacket pkt = S2CPacket.readBuf(buf);
            client.execute(() -> handleS2COnClient(pkt));
        });
        *///? }
    }

    private static void sendToPlayer(ServerPlayer player, S2CPacket pkt) {
        if (player == null) return;
        //? if fabric && >=1.21 {
        if (net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, S2CPacket.TYPE)) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, pkt);
        }
        //? } elif fabric {
        /*if (net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, S2CPacket.ID)) {
            FriendlyByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
            S2CPacket.writeBuf(buf, pkt);
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, S2CPacket.ID, buf);
        }
        *///? } elif forge && >=1.20.4 {
        /*if (FORGE_CHANNEL != null) FORGE_CHANNEL.send(pkt, net.minecraftforge.network.PacketDistributor.PLAYER.with(player));
        *///? } elif forge {
        /*if (FORGE_CHANNEL != null) FORGE_CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), pkt);
        *///? } elif neoforge && >=1.21 {
        /*net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, pkt);
        *///? } elif neoforge {
        /*net.neoforged.neoforge.network.PacketDistributor.PLAYER.with(player).send(pkt);
        *///? }
    }

    public static void sendToServer(C2SPacket pkt) {
        //? if fabric && >=1.21 {
        if (net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.canSend(C2SPacket.TYPE)) {
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(pkt);
        }
        //? } elif fabric {
        /*if (net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.canSend(C2SPacket.ID)) {
            FriendlyByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
            C2SPacket.writeBuf(buf, pkt);
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(C2SPacket.ID, buf);
        }
        *///? } elif forge && >=1.20.4 {
        /*if (FORGE_CHANNEL != null) FORGE_CHANNEL.send(pkt, net.minecraftforge.network.PacketDistributor.SERVER.noArg());
        *///? } elif forge {
        /*if (FORGE_CHANNEL != null) FORGE_CHANNEL.sendToServer(pkt);
        *///? } elif neoforge && >=1.21.6 {
        /*net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(pkt);
        *///? } elif neoforge && >=1.21 {
        /*net.neoforged.neoforge.network.PacketDistributor.sendToServer(pkt);
        *///? } elif neoforge {
        /*net.neoforged.neoforge.network.PacketDistributor.SERVER.noArg().send(pkt);
        *///? }
    }

    // ---- Server C2S dispatch ----

    private static void handleC2S(ServerPlayer sender, C2SPacket pkt) {
        MinecraftServer server = BurmaldaCompat.server(sender);
        if (server == null) return;
        switch (pkt.op) {
            case C2S_CASINO_SPIN: {
                Debuff d = DebuffManager.getActiveDebuff(sender.getUUID());
                if (d instanceof KolesoUdachiDebuff) {
                    ((KolesoUdachiDebuff) d).onPlayerSpin(sender);
                }
                break;
            }
            case C2S_PLAYER_READY:
                ActivationHandler.onPlayerReady(sender);
                break;
            case C2S_PLAYER_CANCEL:
                ActivationHandler.onPlayerCancel(server);
                break;
            case C2S_ASSIGN_DEBUFF:
                if (!ActivationHandler.canUseMenu(sender)) return;
                if (pkt.flag) {
                    Debuff g = DebuffRegistry.getGroupById(pkt.a);
                    if (g != null) DebuffManager.forceAssignGroup(server, g);
                } else {
                    Debuff d = DebuffRegistry.getSoloById(pkt.a);
                    if (d == null) return;
                    for (String name : pkt.b.split(",")) {
                        String n = name.trim();
                        if (n.isEmpty()) continue;
                        ServerPlayer target = server.getPlayerList().getPlayerByName(n);
                        if (target != null) DebuffManager.forceAssignSolo(server, target, d);
                    }
                }
                break;
            case C2S_WHITELIST_TOGGLE:
                if (!ActivationHandler.canManageWhitelist(sender)) return;
                String n = pkt.a.trim();
                if (!n.isEmpty()) MenuWhitelist.toggle(n);
                sendWhitelistSync(sender, MenuWhitelist.csv());
                break;
            case C2S_CLEAR_DEBUFFS:
                if (!ActivationHandler.canUseMenu(sender)) return;
                List<String> names = new ArrayList<>();
                for (String s : pkt.a.split(",")) {
                    String t = s.trim();
                    if (!t.isEmpty()) names.add(t);
                }
                DebuffManager.clearActive(server, names);
                break;
            default:
                break;
        }
    }

    // ---- S2C send helpers (all 21 preserved) ----

    public static void sendDebuffAssigned(ServerPlayer p, String id, String name, String desc) {
        sendToPlayer(p, new S2CPacket(S2C_DEBUFF_ASSIGNED, id, name, desc, "", 0, 0, false));
    }
    public static void sendDebuffCleared(ServerPlayer p) {
        sendToPlayer(p, new S2CPacket(S2C_DEBUFF_CLEARED, "", "", "", "", 0, 0, false));
    }
    public static void sendGroupDebuffStart(ServerPlayer p, String id, String name, String desc) {
        sendToPlayer(p, new S2CPacket(S2C_GROUP_START, id, name, desc, "", 0, 0, false));
    }
    public static void sendGroupDebuffEnded(ServerPlayer p) {
        sendToPlayer(p, new S2CPacket(S2C_GROUP_ENDED, "", "", "", "", 0, 0, false));
    }
    public static void sendGroupDebuffDone(ServerPlayer p) {
        sendToPlayer(p, new S2CPacket(S2C_GROUP_DONE, "", "", "", "", 0, 0, false));
    }
    public static void sendTimerSync(ServerPlayer p, int ticksRemaining, int cycleCount) {
        sendToPlayer(p, new S2CPacket(S2C_TIMER_SYNC, "", "", "", "", ticksRemaining, cycleCount, false));
    }
    public static void sendModActivated(ServerPlayer p, String activatorName) {
        sendToPlayer(p, new S2CPacket(S2C_MOD_ACTIVATED, activatorName, "", "", "", 0, 0, false));
    }
    public static void sendObshchagaLink(ServerPlayer p, String linkedNames) {
        sendToPlayer(p, new S2CPacket(S2C_OBSHCHAGA_LINK, linkedNames, "", "", "", 0, 0, false));
    }
    public static void sendAnnouncement(ServerPlayer p, String title, String body) {
        sendAnnouncement(p, title, body, false);
    }
    public static void sendAnnouncement(ServerPlayer p, String title, String body, boolean darken) {
        sendToPlayer(p, new S2CPacket(S2C_ANNOUNCEMENT, title, body, "", "", 0, 0, darken));
    }
    public static void sendDebuffFailed(ServerPlayer p) {
        sendToPlayer(p, new S2CPacket(S2C_DEBUFF_FAILED, "", "", "", "", 0, 0, false));
    }
    public static void sendWheelSkip(ServerPlayer p) {
        sendToPlayer(p, new S2CPacket(S2C_WHEEL_SKIP, "", "", "", "", 0, 0, false));
    }
    public static void sendCasinoOpen(ServerPlayer p, String g1Id, String g1Name, String g2Id, String g2Name) {
        sendToPlayer(p, new S2CPacket(S2C_CASINO_OPEN, g1Id, g1Name, g2Id, g2Name, 0, 0, false));
    }
    public static void sendCasinoResult(ServerPlayer p, int section) {
        sendToPlayer(p, new S2CPacket(S2C_CASINO_RESULT, "", "", "", "", section, 0, false));
    }
    public static void sendCasinoTimeout(ServerPlayer p) {
        sendToPlayer(p, new S2CPacket(S2C_CASINO_TIMEOUT, "", "", "", "", 0, 0, false));
    }
    public static void sendGuideOpen(ServerPlayer p, boolean solo, String players) {
        sendToPlayer(p, new S2CPacket(S2C_GUIDE_OPEN, players, "", "", "", 0, 0, solo));
    }
    public static void sendReadyUpdate(ServerPlayer p, String readyNames) {
        sendToPlayer(p, new S2CPacket(S2C_READY_UPDATE, readyNames, "", "", "", 0, 0, false));
    }
    public static void sendStartCountdown(ServerPlayer p) {
        sendToPlayer(p, new S2CPacket(S2C_START_COUNTDOWN, "", "", "", "", 0, 0, false));
    }
    public static void sendGuideCancelled(ServerPlayer p) {
        sendToPlayer(p, new S2CPacket(S2C_GUIDE_CANCELLED, "", "", "", "", 0, 0, false));
    }
    public static void sendOpenMenu(ServerPlayer p, boolean canManage, String whitelistCsv) {
        sendToPlayer(p, new S2CPacket(S2C_OPEN_MENU, whitelistCsv, "", "", "", 0, 0, canManage));
    }
    public static void sendWhitelistSync(ServerPlayer p, String whitelistCsv) {
        sendToPlayer(p, new S2CPacket(S2C_WHITELIST_SYNC, whitelistCsv, "", "", "", 0, 0, false));
    }
    public static void sendEventTimer(ServerPlayer p, String labelKey, String time, float frac, int color) {
        sendToPlayer(p, new S2CPacket(S2C_EVENT_TIMER, labelKey + "|" + time + "|" + frac + "|" + color, "", "", "", 0, 0, false));
    }

    // ---- C2S client send helpers ----

    public static void sendCasinoSpin() { sendToServer(new C2SPacket(C2S_CASINO_SPIN, "", "", false)); }
    public static void sendPlayerReady() { sendToServer(new C2SPacket(C2S_PLAYER_READY, "", "", false)); }
    public static void sendPlayerCancel() { sendToServer(new C2SPacket(C2S_PLAYER_CANCEL, "", "", false)); }
    public static void sendAssignDebuff(String debuffId, boolean group, String targetCsv) {
        sendToServer(new C2SPacket(C2S_ASSIGN_DEBUFF, debuffId, targetCsv, group));
    }
    public static void sendWhitelistToggle(String name) {
        sendToServer(new C2SPacket(C2S_WHITELIST_TOGGLE, name, "", false));
    }
    public static void sendClearDebuffs(String targetCsv) {
        sendToServer(new C2SPacket(C2S_CLEAR_DEBUFFS, targetCsv, "", false));
    }
}
