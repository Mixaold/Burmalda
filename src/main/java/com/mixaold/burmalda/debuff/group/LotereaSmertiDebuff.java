package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import java.util.Random;

public class LotereaSmertiDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 1200; // every minute

    public LotereaSmertiDebuff() {
        super("lotereya_smerti", "Death Lottery",
                "Random player — 15 damage, others — gain HP",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        runLottery(server);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % INTERVAL == 0) {
            runLottery(server);
        }
    }

    private void runLottery(MinecraftServer server) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        ServerPlayer victim = players.get(RANDOM.nextInt(players.size()));

        for (ServerPlayer p : players) {
            if (p == victim) {
                com.mixaold.burmalda.util.BurmaldaCompat.damage(p, BurmaldaCompat.genericDamage(com.mixaold.burmalda.util.BurmaldaCompat.world(p)), 15f);
                com.mixaold.burmalda.util.BurmaldaCompat.msg(p, BurmaldaCompat.tr("burmalda.chat.lotereya_smerti.loser", "§c[☠ Death Lottery] §fYOU LOST!"), false);
            } else {
                p.setHealth(p.getMaxHealth());
                com.mixaold.burmalda.util.BurmaldaCompat.msg(p, BurmaldaCompat.tr("burmalda.chat.lotereya_smerti.winner", "§a[☠ Death Lottery] §fLucky! Sucker is — §e%s", victim.getName().getString()), false);
            }
        }

        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.lotereya_smerti.broadcast", "§c[Burmalda] ☠ §e%s §fdrew death!", victim.getName().getString()), false);
    }
}
