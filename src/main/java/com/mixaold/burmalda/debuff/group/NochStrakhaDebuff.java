package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import java.util.List;
import java.util.Random;

public class NochStrakhaDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int WAVE_INTERVAL = 200; // new wave every 10 seconds
    private static final int MOBS_PER_WAVE = 6;
    private static final int MOBS_ON_START = 10;

    private static final List<EntityType<? extends Mob>> HOSTILE = java.util.Arrays.asList(
            com.mixaold.burmalda.util.BurmaldaEntities.ZOMBIE, com.mixaold.burmalda.util.BurmaldaEntities.SKELETON, com.mixaold.burmalda.util.BurmaldaEntities.SPIDER,
            com.mixaold.burmalda.util.BurmaldaEntities.CREEPER, com.mixaold.burmalda.util.BurmaldaEntities.WITCH, com.mixaold.burmalda.util.BurmaldaEntities.PILLAGER,
            com.mixaold.burmalda.util.BurmaldaEntities.VINDICATOR, com.mixaold.burmalda.util.BurmaldaEntities.HUSK, com.mixaold.burmalda.util.BurmaldaEntities.STRAY,
            com.mixaold.burmalda.util.BurmaldaEntities.PHANTOM
    );

    public NochStrakhaDebuff() {
        super("noch_strakha", "Night of Fear",
                "Mob waves every 10 seconds. No escape.",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        for (ServerLevel world : server.getAllLevels()) {
            com.mixaold.burmalda.util.BurmaldaCompat.setDayTime(world, 18000);
        }
        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.noch_strakha.start", "§4[Night of Fear] §cThey're coming. A lot of them. Sorry."), false);
        spawnWave(server, MOBS_ON_START);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        // Keep it night
        if (ticksActive % 40 == 0) {
            for (ServerLevel world : server.getAllLevels()) {
                long time = BurmaldaCompat.getDayTime(world) % 24000;
                if (time < 13000 || time > 23000) {
                    com.mixaold.burmalda.util.BurmaldaCompat.setDayTime(world, 18000);
                }
            }
        }
        // Spawn a new wave every WAVE_INTERVAL ticks
        if (ticksActive % WAVE_INTERVAL == 0) {
            spawnWave(server, MOBS_PER_WAVE);
        }
    }

    private static void spawnWave(MinecraftServer server, int count) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
            for (int i = 0; i < count; i++) {
                EntityType<? extends Mob> type = HOSTILE.get(RANDOM.nextInt(HOSTILE.size()));
                Mob mob = com.mixaold.burmalda.util.BurmaldaCompat.create(type, world);
                if (mob == null) continue;
                double ox = (RANDOM.nextDouble() - 0.5) * 12;
                double oz = (RANDOM.nextDouble() - 0.5) * 12;
                mob.setPos(player.getX() + ox, player.getY(), player.getZ() + oz);
                BurmaldaCompat.finalizeSpawn(mob, world, mob.blockPosition());
                mob.setTarget(player);
                world.addFreshEntity(mob);
            }
        }
    }
}
