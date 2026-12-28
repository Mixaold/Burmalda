package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.monster.zombie.Zombie;
*///? } else {
import net.minecraft.world.entity.monster.Zombie;
//? }
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class MassovoeVoskresenieDebuff extends Debuff {

    private static final Random RANDOM = new Random();

    private final List<UUID> spawnedZombies = new ArrayList<>();
    private boolean done = false;

    public MassovoeVoskresenieDebuff() {
        super("massovoe_voskreseniye", "Mass Resurrection",
                "Zombie hordes rise around every player",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        spawnedZombies.clear();
        done = false;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
            int count = 5 + RANDOM.nextInt(6);
            for (int i = 0; i < count; i++) {
                Zombie zombie = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.ZOMBIE, world);
                if (zombie == null) continue;
                double ox = (RANDOM.nextDouble() - 0.5) * 16;
                double oz = (RANDOM.nextDouble() - 0.5) * 16;
                zombie.setPos(player.getX() + ox, player.getY(), player.getZ() + oz);
                zombie.setTarget(player);
                zombie.setPersistenceRequired();
                world.addFreshEntity(zombie);
                spawnedZombies.add(zombie.getUUID());
            }
        }
        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.massovoe_voskreseniye.start",
                        "§4[Массовое воскрешение] §fМёртвые снова ходят."), false);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (done || spawnedZombies.isEmpty()) return;
        if (ticksActive % 20 != 0) return;

        for (UUID uuid : spawnedZombies) {
            boolean found = false;
            for (ServerLevel world : server.getAllLevels()) {
                Entity e = world.getEntity(uuid);
                if (e != null && e.isAlive()) {
                    found = true;
                    break;
                }
            }
            if (found) return; // at least one zombie still alive
        }

        // All zombies dead or removed
        done = true;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            BurmaldaNetwork.sendGroupDebuffDone(player);
        }
        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.massovoe_voskreseniye.done",
                        "§a[Mass Resurrection] §fAll the dead have been put to rest."), false);
    }
}
