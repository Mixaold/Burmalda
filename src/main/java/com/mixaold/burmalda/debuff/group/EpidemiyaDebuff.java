package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import java.util.*;

public class EpidemiyaDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int  INTERVAL     = 40;   // check every 2 s
    private static final double SPREAD_RANGE = 5.0; // blocks

    private final Set<UUID> infected = new HashSet<>();

    public EpidemiyaDebuff() {
        super("epidemiya", "Epidemic",
                "Infected player spreads effects to nearby players",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        infected.clear();
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        ServerPlayer zero = players.get(RANDOM.nextInt(players.size()));
        infected.add(zero.getUUID());
        applyInfection(zero);

        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.epidemiya.patient_zero", "§2[Epidemic] §e%s §f— patient zero! Stay away!", zero.getName().getString()), false);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        for (UUID uuid : new ArrayList<>(infected)) {
            ServerPlayer src = server.getPlayerList().getPlayer(uuid);
            if (src == null) continue;

            // Keep infection active on already-infected players
            applyInfection(src);

            // Spread to nearby healthy players
            for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                if (infected.contains(other.getUUID())) continue;
                if (src.distanceTo(other) <= SPREAD_RANGE) {
                    infected.add(other.getUUID());
                    applyInfection(other);
                    BurmaldaCompat.broadcast(server, 
                            BurmaldaCompat.tr("burmalda.chat.epidemiya.infected", "§2[Epidemic] §e%s §fis infected!", other.getName().getString()), false);
                    com.mixaold.burmalda.util.BurmaldaCompat.msg(other, 
                            BurmaldaCompat.tr("burmalda.chat.epidemiya.warning", "§2[Epidemic] §cYou got too close to an infected player!"), true);
                }
            }
        }
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        for (UUID uuid : infected) {
            ServerPlayer p = server.getPlayerList().getPlayer(uuid);
            if (p == null) continue;
            p.removeEffect(MobEffects.POISON);
            p.removeEffect(com.mixaold.burmalda.util.BurmaldaCompat.effNausea());
            p.removeEffect(com.mixaold.burmalda.util.BurmaldaCompat.effSlowness());
            p.removeEffect(MobEffects.GLOWING);
        }
        infected.clear();
    }

    private static void applyInfection(ServerPlayer player) {
        // 3 seconds duration, refreshed every 2 s tick → continuous
        player.addEffect(new MobEffectInstance(MobEffects.POISON,   60, 0, false, true));
        player.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effNausea(),   60, 0, false, true));
        player.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effSlowness(), 60, 0, false, true));
        // Glow so others can see infected players through walls
        player.addEffect(new MobEffectInstance(MobEffects.GLOWING,  60, 0, false, false));
    }
}
