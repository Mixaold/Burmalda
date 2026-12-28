package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ZooparkDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int MOBS_ON_START   = 8;
    private static final int RESPAWN_INTERVAL = 600;  // 30 sec
    private static final int MOBS_ON_RESPAWN  = 5;
    private static final double WITHER_LEASH_DIST = 300.0; // kill wither if all players farther

    private static final List<EntityType<? extends Mob>> TYPES = java.util.Arrays.asList(
            com.mixaold.burmalda.util.BurmaldaEntities.ZOMBIE, com.mixaold.burmalda.util.BurmaldaEntities.SKELETON, com.mixaold.burmalda.util.BurmaldaEntities.CAVE_SPIDER,
            com.mixaold.burmalda.util.BurmaldaEntities.PILLAGER, com.mixaold.burmalda.util.BurmaldaEntities.VINDICATOR, com.mixaold.burmalda.util.BurmaldaEntities.RAVAGER,
            com.mixaold.burmalda.util.BurmaldaEntities.WITCH, com.mixaold.burmalda.util.BurmaldaEntities.DROWNED, com.mixaold.burmalda.util.BurmaldaEntities.WITHER_SKELETON
    );

    // Wither tracking: entity IDs of active withers
    private final List<Integer> witherIds = new ArrayList<>();
    private boolean witherEverSpawned = false;
    private int witherSpawnCount = 0; // max 2 per debuff cycle

    public ZooparkDebuff() {
        super("zoopark", "Zoo",
                "Mob waves keep coming",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        witherIds.clear();
        witherEverSpawned = false;
        witherSpawnCount  = 0;
        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.zoopark.start", "§6[Zoo] §fThe cage doors are open. Not a metaphor."), false);
        spawnWave(server, MOBS_ON_START);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        // Spawn mob waves
        if (ticksActive % RESPAWN_INTERVAL == 0) {
            spawnWave(server, MOBS_ON_RESPAWN);
        }

        // Check Wither leash: kill any Wither that strays >300 blocks from all players
        if (ticksActive % 40 == 0 && !witherIds.isEmpty()) {
            List<ServerPlayer> players = server.getPlayerList().getPlayers();
            List<Integer> dead = new ArrayList<>();
            for (int wid : witherIds) {
                Entity entity = findEntity(server, wid);
                if (entity == null) { dead.add(wid); continue; }
                double minDist = Double.MAX_VALUE;
                for (ServerPlayer p : players) {
                    double d = entity.distanceToSqr(p);
                    if (d < minDist) minDist = d;
                }
                if (minDist > WITHER_LEASH_DIST * WITHER_LEASH_DIST) {
                    BurmaldaCompat.discard(entity);
                    dead.add(wid);
                    BurmaldaCompat.broadcast(server, 
                            BurmaldaCompat.tr("burmalda.chat.zoopark.wither_gone", "§8[Zoo] §7Wither dissolved. Smart."), false);
                }
            }
            witherIds.removeAll(dead);
        }
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        // Clean up remaining withers (DISCARDED — no drops)
        for (int wid : witherIds) {
            Entity entity = findEntity(server, wid);
            if (entity != null) BurmaldaCompat.discard(entity);
        }
        witherIds.clear();

        // Achievement: survived Зоопарк when a Wither was present
        if (witherEverSpawned) {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.isAlive()) {
                    BurmaldaAdvancements.trigger(p, BurmaldaAdvancements.ZOOPARK_WITHER_SURVIVED);
                }
            }
        }
        witherEverSpawned = false;
    }

    private Entity findEntity(MinecraftServer server, int id) {
        for (ServerLevel w : server.getAllLevels()) {
            Entity e = w.getEntity(id);
            if (e != null) return e;
        }
        return null;
    }

    private void spawnWave(MinecraftServer server, int count) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
            for (int i = 0; i < count; i++) {
                EntityType<? extends Mob> type = TYPES.get(RANDOM.nextInt(TYPES.size()));
                Mob mob = com.mixaold.burmalda.util.BurmaldaCompat.create(type, world);
                if (mob == null) continue;
                double ox = (RANDOM.nextDouble() - 0.5) * 10;
                double oz = (RANDOM.nextDouble() - 0.5) * 10;
                mob.setPos(player.getX() + ox, player.getY(), player.getZ() + oz);
                mob.setTarget(player);
                world.addFreshEntity(mob);
            }

            // 10% chance to spawn a Wither per player per wave
            if (RANDOM.nextFloat() < 0.10f) {
                spawnWither(world, player);
            }
        }
    }

    private void spawnWither(ServerLevel world, ServerPlayer player) {
        if (witherSpawnCount >= 2) return;

        WitherBoss wither = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.WITHER, world);
        if (wither == null) return;
        double ox = (RANDOM.nextDouble() - 0.5) * 14;
        double oz = (RANDOM.nextDouble() - 0.5) * 14;
        wither.setPos(player.getX() + ox, player.getY() + 3, player.getZ() + oz);
        wither.setTarget(player);
        wither.setPersistenceRequired();
        world.addFreshEntity(wither);
        witherIds.add(wither.getId());
        witherEverSpawned = true;
        witherSpawnCount++;

        net.minecraft.network.chat.Component witherMsg = witherSpawnCount == 2
                ? BurmaldaCompat.tr("burmalda.chat.zoopark.wither2", "§4[Zoo] §cWHAT?? ANOTHER ONE?!??!?!?")
                : BurmaldaCompat.tr("burmalda.chat.zoopark.wither1", "§4[Zoo] §cWITHER HAS ENTERED THE CHAT. Pray.");
        BurmaldaCompat.broadcast(world.getServer(), witherMsg, false);
    }
}
