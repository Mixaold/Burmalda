package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.EnumSet;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class PyanyPilotDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private int nextSpin = 0;

    public PyanyPilotDebuff() {
        super("pyany_pilot", "Drunk Pilot",
                "Your head jerks randomly every 20 seconds",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        nextSpin = 400;
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.pyany_pilot.start", "§e[Drunk Pilot] §fBuckle up — your head's leaving."), false);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        nextSpin = 0;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive < nextSpin) return;
        nextSpin = ticksActive + 400; // 20 sec

        float deltaYaw = 80f + RANDOM.nextFloat() * 100f; // 80–180°
        if (RANDOM.nextBoolean()) deltaYaw = -deltaYaw;

        com.mixaold.burmalda.util.BurmaldaCompat.teleport(player, com.mixaold.burmalda.util.BurmaldaCompat.world(player),
                player.getX(), player.getY(), player.getZ(),
                com.mixaold.burmalda.util.BurmaldaCompat.yRot(player) + deltaYaw, com.mixaold.burmalda.util.BurmaldaCompat.xRot(player));
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.pyany_pilot.spin", "§e[Drunk Pilot] §fWatch where you're looking!"), true);
    }
}
