package com.mixaold.burmalda;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class BurmaldaNetwork116 {
    public static final byte S2C_DEBUFF_ASSIGNED = 1;
    public static final byte S2C_DEBUFF_CLEARED  = 2;
    public static final byte S2C_GROUP_START     = 3;
    public static final byte S2C_GROUP_ENDED     = 4;
    public static final byte S2C_GROUP_DONE      = 5;
    public static final byte S2C_TIMER_SYNC      = 6;
    public static final byte S2C_MOD_ACTIVATED   = 7;
    public static final byte S2C_OBSHCHAGA_LINK  = 8;
    public static final byte S2C_ANNOUNCEMENT    = 9;
    public static final byte S2C_DEBUFF_FAILED   = 10;
    public static final byte S2C_WHEEL_SKIP      = 11;
    public static final byte S2C_CASINO_OPEN     = 12;
    public static final byte S2C_CASINO_RESULT   = 13;
    public static final byte S2C_CASINO_TIMEOUT  = 14;
    public static final byte S2C_GUIDE_OPEN      = 15;
    public static final byte S2C_READY_UPDATE    = 16;
    public static final byte S2C_START_COUNTDOWN = 17;
    public static final byte S2C_GUIDE_CANCELLED = 18;
    public static final byte S2C_OPEN_MENU       = 19;
    public static final byte S2C_WHITELIST_SYNC  = 20;
    public static final byte S2C_EVENT_TIMER     = 21;

    public static final byte C2S_CASINO_SPIN     = 1;
    public static final byte C2S_GUIDE_READY     = 2;
    public static final byte C2S_GUIDE_CANCEL    = 3;
    public static final byte C2S_MENU_ACTION     = 4;
    public static final byte C2S_MENU_TRIGGER    = 6;

    private static final String PROTO = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("burmalda", "main"),
            () -> PROTO,
            v -> PROTO.equals(v) || NetworkRegistry.ABSENT.equals(v) || NetworkRegistry.ACCEPTVANILLA.equals(v),
            v -> PROTO.equals(v) || NetworkRegistry.ABSENT.equals(v) || NetworkRegistry.ACCEPTVANILLA.equals(v));

    private static Consumer<S2CPacket> clientHandler;
    private static BiConsumer<ServerPlayerEntity, C2SPacket> serverHandler;

    public static void setClientHandler(Consumer<S2CPacket> h) { clientHandler = h; }
    public static void setServerHandler(BiConsumer<ServerPlayerEntity, C2SPacket> h) { serverHandler = h; }

    public static void register() {
        CHANNEL.messageBuilder(S2CPacket.class, 0)
                .encoder(S2CPacket::encode)
                .decoder(S2CPacket::decode)
                .consumer((p, ctx) -> {
                    ctx.get().enqueueWork(() -> { if (clientHandler != null) clientHandler.accept(p); });
                    ctx.get().setPacketHandled(true);
                }).add();
        CHANNEL.messageBuilder(C2SPacket.class, 1)
                .encoder(C2SPacket::encode)
                .decoder(C2SPacket::decode)
                .consumer((p, ctx) -> {
                    ServerPlayerEntity sp = ctx.get().getSender();
                    ctx.get().enqueueWork(() -> { if (sp != null && serverHandler != null) serverHandler.accept(sp, p); });
                    ctx.get().setPacketHandled(true);
                }).add();
    }

    public static void sendTo(ServerPlayerEntity p, S2CPacket pkt) {
        if (p != null) CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), pkt);
    }

    public static void sendToServer(C2SPacket pkt) {
        CHANNEL.sendToServer(pkt);
    }

    public static void sendDebuffAssigned(ServerPlayerEntity p, String id, String name, String desc) {
        sendTo(p, new S2CPacket(S2C_DEBUFF_ASSIGNED, id, name, desc, "", 0, 0, false));
    }
    public static void sendDebuffCleared(ServerPlayerEntity p) {
        sendTo(p, new S2CPacket(S2C_DEBUFF_CLEARED, "", "", "", "", 0, 0, false));
    }
    public static void sendGroupDebuffStart(ServerPlayerEntity p, String id, String name, String desc) {
        sendTo(p, new S2CPacket(S2C_GROUP_START, id, name, desc, "", 0, 0, false));
    }
    public static void sendGroupDebuffEnded(ServerPlayerEntity p) {
        sendTo(p, new S2CPacket(S2C_GROUP_ENDED, "", "", "", "", 0, 0, false));
    }
    public static void sendTimerSync(ServerPlayerEntity p, int ticks) {
        sendTo(p, new S2CPacket(S2C_TIMER_SYNC, "", "", "", "", ticks, 0, false));
    }
    public static void sendAnnouncement(ServerPlayerEntity p, String title, String body, boolean group) {
        sendTo(p, new S2CPacket(S2C_ANNOUNCEMENT, title, body, "", "", 0, 0, group));
    }
    public static void sendCasinoOpen(ServerPlayerEntity p, String g1Id, String g1Name, String g2Id, String g2Name) {
        sendTo(p, new S2CPacket(S2C_CASINO_OPEN, g1Id, g1Name, g2Id, g2Name, 0, 0, false));
    }
    public static void sendCasinoResult(ServerPlayerEntity p, int sec) {
        sendTo(p, new S2CPacket(S2C_CASINO_RESULT, "", "", "", "", sec, 0, false));
    }
    public static void sendGuideOpen(ServerPlayerEntity p, boolean solo, String playersCsv) {
        sendTo(p, new S2CPacket(S2C_GUIDE_OPEN, playersCsv, "", "", "", 0, 0, solo));
    }
    public static void sendReadyUpdate(ServerPlayerEntity p, String csv) {
        sendTo(p, new S2CPacket(S2C_READY_UPDATE, csv, "", "", "", 0, 0, false));
    }
    public static void sendStartCountdown(ServerPlayerEntity p) {
        sendTo(p, new S2CPacket(S2C_START_COUNTDOWN, "", "", "", "", 0, 0, false));
    }
    public static void sendGuideCancelled(ServerPlayerEntity p) {
        sendTo(p, new S2CPacket(S2C_GUIDE_CANCELLED, "", "", "", "", 0, 0, false));
    }
    public static void sendOpenMenu(ServerPlayerEntity p, boolean isOwner, String wlCsv) {
        sendTo(p, new S2CPacket(S2C_OPEN_MENU, wlCsv, "", "", "", 0, 0, isOwner));
    }

    public static final class S2CPacket {
        public final byte op;
        public final String a, b, c, d;
        public final int i1, i2;
        public final boolean flag;
        public S2CPacket(byte op, String a, String b, String c, String d, int i1, int i2, boolean flag) {
            this.op = op; this.a = a == null ? "" : a; this.b = b == null ? "" : b;
            this.c = c == null ? "" : c; this.d = d == null ? "" : d;
            this.i1 = i1; this.i2 = i2; this.flag = flag;
        }
        public static void encode(S2CPacket p, PacketBuffer buf) {
            buf.writeByte(p.op); buf.writeUtf(p.a, 32767); buf.writeUtf(p.b, 32767);
            buf.writeUtf(p.c, 32767); buf.writeUtf(p.d, 32767);
            buf.writeVarInt(p.i1); buf.writeVarInt(p.i2); buf.writeBoolean(p.flag);
        }
        public static S2CPacket decode(PacketBuffer buf) {
            return new S2CPacket(buf.readByte(), buf.readUtf(32767), buf.readUtf(32767),
                    buf.readUtf(32767), buf.readUtf(32767), buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
        }
    }

    public static final class C2SPacket {
        public final byte op;
        public final String a, b;
        public final boolean flag;
        public C2SPacket(byte op, String a, String b, boolean flag) {
            this.op = op; this.a = a == null ? "" : a; this.b = b == null ? "" : b; this.flag = flag;
        }
        public static void encode(C2SPacket p, PacketBuffer buf) {
            buf.writeByte(p.op); buf.writeUtf(p.a, 32767); buf.writeUtf(p.b, 32767); buf.writeBoolean(p.flag);
        }
        public static C2SPacket decode(PacketBuffer buf) {
            return new C2SPacket(buf.readByte(), buf.readUtf(32767), buf.readUtf(32767), buf.readBoolean());
        }
    }
}
