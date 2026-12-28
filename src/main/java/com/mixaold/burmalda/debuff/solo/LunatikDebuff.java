package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class LunatikDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final double LAUNCH_FORCE = 2.0;
    private int nextLaunch = 0;

    public LunatikDebuff() {
        super("lunatik", "Sleepwalker",
                "Every 5-6 seconds you get launched forward",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        nextLaunch = 80 + RANDOM.nextInt(40);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.lunatik.start", "§b[Sleepwalker] §fHere we go. Literally."), false);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        nextLaunch = 0;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive < nextLaunch) return;
        nextLaunch = ticksActive + 100 + RANDOM.nextInt(40); // 5-7 sec

        Vec3 look = player.getLookAngle();
        double hLen = Math.sqrt(look.x * look.x + look.z * look.z);
        Vec3 horiz;
        if (hLen > 0.001) {
            horiz = new Vec3(look.x / hLen, 0, look.z / hLen);
        } else {
            double yaw = Math.toRadians(com.mixaold.burmalda.util.BurmaldaCompat.yBodyRot(player));
            horiz = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
        }

        player.setDeltaMovement(horiz.scale(LAUNCH_FORCE).add(0, 0.25, 0));
        com.mixaold.burmalda.util.BurmaldaCompat.markVelocityDirty(player);
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.lunatik.launch", "§b[Sleepwalker] §fOff they go."), true);
    }
}
