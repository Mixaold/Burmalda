package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class TeleportRuletkaDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 600; // 30 seconds

    public TeleportRuletkaDebuff() {
        super("teleport_ruletka", "Teleport Roulette",
                "Players swap positions every 30 seconds",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        List<ServerPlayer> players = new ArrayList<>(server.getPlayerList().getPlayers());
        if (players.size() < 2) return;

        // Save positions
        List<Vec3> positions = new ArrayList<>();
        List<Float> yaws = new ArrayList<>();
        for (ServerPlayer p : players) {
            positions.add(com.mixaold.burmalda.util.BurmaldaCompat.pos(p));
            yaws.add(com.mixaold.burmalda.util.BurmaldaCompat.yRot(p));
        }

        // Rotate positions (each player goes to next player's spot)
        Collections.rotate(positions, 1);

        for (int i = 0; i < players.size(); i++) {
            Vec3 pos = positions.get(i);
            com.mixaold.burmalda.util.BurmaldaCompat.teleport(players.get(i),
                    com.mixaold.burmalda.util.BurmaldaCompat.server(players.get(i)).getLevel(com.mixaold.burmalda.util.BurmaldaCompat.entityWorld(players.get(i)).dimension()),
                    pos.x, pos.y, pos.z, yaws.get(i), BurmaldaCompat.xRot(players.get(i)));
        }

        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.teleport_ruletka.swap", "§b[Teleport Roulette] §fEveryone swapped positions!"), false);
    }
}
