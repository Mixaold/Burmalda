package com.mixaold.burmalda;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class BurmaldaNetwork112 {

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

    public static final byte C2S_CASINO_SPIN        = 1;
    public static final byte C2S_GUIDE_READY        = 2;
    public static final byte C2S_GUIDE_CANCEL       = 3;
    public static final byte C2S_MENU_ACTION        = 4;
    public static final byte C2S_WHITELIST_EDIT     = 5;
    public static final byte C2S_MENU_TRIGGER       = 6;

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("burmalda");

    private static Consumer<S2CPacket> clientHandler;
    private static BiConsumer<EntityPlayerMP, C2SPacket> serverHandler;

    public static void setClientHandler(Consumer<S2CPacket> h) { clientHandler = h; }
    public static void setServerHandler(BiConsumer<EntityPlayerMP, C2SPacket> h) { serverHandler = h; }

    public static void register() {
        CHANNEL.registerMessage(S2CHandler.class, S2CPacket.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(C2SHandler.class, C2SPacket.class, 1, Side.SERVER);
    }

    public static void sendTo(EntityPlayerMP player, S2CPacket pkt) {
        if (player != null) CHANNEL.sendTo(pkt, player);
    }

    public static void sendToServer(C2SPacket pkt) {
        CHANNEL.sendToServer(pkt);
    }

    public static void sendDebuffAssigned(EntityPlayerMP p, String id, String name, String desc) {
        sendTo(p, new S2CPacket(S2C_DEBUFF_ASSIGNED, id, name, desc, "", 0, 0, false));
    }
    public static void sendDebuffCleared(EntityPlayerMP p) {
        sendTo(p, new S2CPacket(S2C_DEBUFF_CLEARED, "", "", "", "", 0, 0, false));
    }
    public static void sendGroupDebuffStart(EntityPlayerMP p, String id, String name, String desc) {
        sendTo(p, new S2CPacket(S2C_GROUP_START, id, name, desc, "", 0, 0, false));
    }
    public static void sendGroupDebuffEnded(EntityPlayerMP p) {
        sendTo(p, new S2CPacket(S2C_GROUP_ENDED, "", "", "", "", 0, 0, false));
    }
    public static void sendGroupDebuffDone(EntityPlayerMP p) {
        sendTo(p, new S2CPacket(S2C_GROUP_DONE, "", "", "", "", 0, 0, false));
    }
    public static void sendTimerSync(EntityPlayerMP p, int ticks) {
        sendTo(p, new S2CPacket(S2C_TIMER_SYNC, "", "", "", "", ticks, 0, false));
    }
    public static void sendAnnouncement(EntityPlayerMP p, String title, String body, boolean group) {
        sendTo(p, new S2CPacket(S2C_ANNOUNCEMENT, title, body, "", "", 0, 0, group));
    }
    public static void sendDebuffFailed(EntityPlayerMP p) {
        sendTo(p, new S2CPacket(S2C_DEBUFF_FAILED, "", "", "", "", 0, 0, false));
    }
    public static void sendWheelSkip(EntityPlayerMP p) {
        sendTo(p, new S2CPacket(S2C_WHEEL_SKIP, "", "", "", "", 0, 0, false));
    }
    public static void sendCasinoOpen(EntityPlayerMP p, String g1Id, String g1Name, String g2Id, String g2Name) {
        sendTo(p, new S2CPacket(S2C_CASINO_OPEN, g1Id, g1Name, g2Id, g2Name, 0, 0, false));
    }
    public static void sendCasinoResult(EntityPlayerMP p, int sec) {
        sendTo(p, new S2CPacket(S2C_CASINO_RESULT, "", "", "", "", sec, 0, false));
    }
    public static void sendCasinoTimeout(EntityPlayerMP p) {
        sendTo(p, new S2CPacket(S2C_CASINO_TIMEOUT, "", "", "", "", 0, 0, false));
    }
    public static void sendGuideOpen(EntityPlayerMP p, boolean solo, String playersCsv) {
        sendTo(p, new S2CPacket(S2C_GUIDE_OPEN, playersCsv, "", "", "", 0, 0, solo));
    }
    public static void sendReadyUpdate(EntityPlayerMP p, String readyCsv) {
        sendTo(p, new S2CPacket(S2C_READY_UPDATE, readyCsv, "", "", "", 0, 0, false));
    }
    public static void sendStartCountdown(EntityPlayerMP p) {
        sendTo(p, new S2CPacket(S2C_START_COUNTDOWN, "", "", "", "", 0, 0, false));
    }
    public static void sendGuideCancelled(EntityPlayerMP p) {
        sendTo(p, new S2CPacket(S2C_GUIDE_CANCELLED, "", "", "", "", 0, 0, false));
    }
    public static void sendOpenMenu(EntityPlayerMP p, boolean isOwner, String wlCsv) {
        sendTo(p, new S2CPacket(S2C_OPEN_MENU, wlCsv, "", "", "", 0, 0, isOwner));
    }
    public static void sendWhitelistSync(EntityPlayerMP p, String wlCsv) {
        sendTo(p, new S2CPacket(S2C_WHITELIST_SYNC, wlCsv, "", "", "", 0, 0, false));
    }
    public static void sendEventTimer(EntityPlayerMP p, String payload) {
        sendTo(p, new S2CPacket(S2C_EVENT_TIMER, payload, "", "", "", 0, 0, false));
    }

    public static final class S2CPacket implements IMessage {
        public byte op;
        public String a = "", b = "", c = "", d = "";
        public int i1, i2;
        public boolean flag;

        public S2CPacket() {}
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

        @Override public void toBytes(ByteBuf buf) {
            buf.writeByte(op);
            ByteBufUtils.writeUTF8String(buf, a);
            ByteBufUtils.writeUTF8String(buf, b);
            ByteBufUtils.writeUTF8String(buf, c);
            ByteBufUtils.writeUTF8String(buf, d);
            buf.writeInt(i1);
            buf.writeInt(i2);
            buf.writeBoolean(flag);
        }

        @Override public void fromBytes(ByteBuf buf) {
            op = buf.readByte();
            a = ByteBufUtils.readUTF8String(buf);
            b = ByteBufUtils.readUTF8String(buf);
            c = ByteBufUtils.readUTF8String(buf);
            d = ByteBufUtils.readUTF8String(buf);
            i1 = buf.readInt();
            i2 = buf.readInt();
            flag = buf.readBoolean();
        }
    }

    public static final class C2SPacket implements IMessage {
        public byte op;
        public String a = "", b = "";
        public boolean flag;

        public C2SPacket() {}
        public C2SPacket(byte op, String a, String b, boolean flag) {
            this.op = op;
            this.a = a == null ? "" : a;
            this.b = b == null ? "" : b;
            this.flag = flag;
        }

        @Override public void toBytes(ByteBuf buf) {
            buf.writeByte(op);
            ByteBufUtils.writeUTF8String(buf, a);
            ByteBufUtils.writeUTF8String(buf, b);
            buf.writeBoolean(flag);
        }

        @Override public void fromBytes(ByteBuf buf) {
            op = buf.readByte();
            a = ByteBufUtils.readUTF8String(buf);
            b = ByteBufUtils.readUTF8String(buf);
            flag = buf.readBoolean();
        }
    }

    public static final class S2CHandler implements IMessageHandler<S2CPacket, IMessage> {
        @Override
        public IMessage onMessage(S2CPacket msg, MessageContext ctx) {
            Consumer<S2CPacket> h = clientHandler;
            if (h != null) h.accept(msg);
            return null;
        }
    }

    public static final class C2SHandler implements IMessageHandler<C2SPacket, IMessage> {
        @Override
        public IMessage onMessage(C2SPacket msg, MessageContext ctx) {
            EntityPlayerMP sp = ctx.getServerHandler().player;
            if (sp != null && sp.getServerWorld() != null) {
                sp.getServerWorld().addScheduledTask(() -> {
                    BiConsumer<EntityPlayerMP, C2SPacket> h = serverHandler;
                    if (h != null) h.accept(sp, msg);
                });
            }
            return null;
        }
    }
}
