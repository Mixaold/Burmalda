package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.pig.Pig;
*///? } else {
import net.minecraft.world.entity.animal.Pig;
//? }
import java.util.Random;

public class DozhdSvineyDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 300; // 15 seconds

    public DozhdSvineyDebuff() {
        super("dozhd_sviney", "Pig Rain",
                "Pigs fall from the sky onto all players",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
            for (int i = 0; i < 8; i++) {
                double ox = (RANDOM.nextDouble() - 0.5) * 10;
                double oz = (RANDOM.nextDouble() - 0.5) * 10;
                Pig pig = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.PIG, world);
                if (pig == null) continue;
                pig.setPos(player.getX() + ox, player.getY() + 20, player.getZ() + oz);
                world.addFreshEntity(pig);
            }
        }
    }
}
