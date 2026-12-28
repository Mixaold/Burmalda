package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import java.util.Random;

public class ApokalipsisDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 200; // every 10 seconds

    public ApokalipsisDebuff() {
        super("apokalipsis", "Apocalypse",
                "Lightning strikes randomly near players",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
            if (world.dimension() != net.minecraft.world.level.Level.OVERWORLD) continue;
            double ox = (RANDOM.nextDouble() - 0.5) * 60;
            double oz = (RANDOM.nextDouble() - 0.5) * 60;

            LightningBolt lightning = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.LIGHTNING_BOLT, world);
            if (lightning != null) {
                lightning.setPos(player.getX() + ox, player.getY(), player.getZ() + oz);
                world.addFreshEntity(lightning);
            }
        }
    }
}
