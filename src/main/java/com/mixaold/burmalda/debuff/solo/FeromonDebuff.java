package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.levelgen.Heightmap;

public class FeromonDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 200; // every 10 seconds
    private static final int TNT_PER_WAVE = 3;
    private static final int FUSE = 60; // 3 seconds to fall

    public FeromonDebuff() {
        super("dozhdDinamita", "Dynamite Rain",
                "Every 10 sec TNT falls from the sky straight at you",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dozhd_dinamita.start", "§c[💣 Dynamite] §fFirst quiet... then boom."), false);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        int px = (int) player.getX();
        int pz = (int) player.getZ();

        // Determine if player is underground: compare player Y to world surface Y
        int surfaceY = world.getHeight(Heightmap.Types.WORLD_SURFACE, px, pz);
        boolean underground = player.blockPosition().getY() < surfaceY - 5;

        for (int i = 0; i < TNT_PER_WAVE; i++) {
            double ox = (RANDOM.nextDouble() - 0.5) * 6;
            double oz = (RANDOM.nextDouble() - 0.5) * 6;
            double spawnX = player.getX() + ox;
            double spawnZ = player.getZ() + oz;
            double spawnY;

            if (underground) {
                // Find ceiling just above player
                int ceiling = player.blockPosition().getY() + 2;
                BlockPos checkPos = BurmaldaCompat.blockPos(spawnX, ceiling, spawnZ);
                while (ceiling < BurmaldaCompat.minBuildY(world) + world.getHeight() && world.isEmptyBlock(checkPos)) {
                    ceiling++;
                    checkPos = BurmaldaCompat.blockPos(spawnX, ceiling, spawnZ);
                }
                spawnY = ceiling + 1;
            } else {
                // Spawn well above surface so it has time to fall
                spawnY = Math.max(surfaceY + 20, player.getY() + 20);
            }

            PrimedTnt tnt = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.TNT, world);
            if (tnt == null) continue;
            tnt.setPos(spawnX, spawnY, spawnZ);
            tnt.setFuse(FUSE);
            world.addFreshEntity(tnt);
        }

        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dozhd_dinamita.incoming", "§c[💣 Dynamite] §fParcel from the sky — accept delivery"), true);
    }
}
