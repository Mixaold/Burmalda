package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import java.util.List;

public class GravitatsionnyShormDebuff extends Debuff {

    private static final int INTERVAL = 60; // every 3 seconds

    public GravitatsionnyShormDebuff() {
        super("gravitatsionny_shtorm", "Gravity Storm",
                "All mobs launch into the air",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            AABB box = com.mixaold.burmalda.util.BurmaldaCompat.aabbOfSize(com.mixaold.burmalda.util.BurmaldaCompat.pos(player), 100, 30, 100);
            List<Mob> mobs = com.mixaold.burmalda.util.BurmaldaCompat.world(player).getEntitiesOfClass(
                    Mob.class, box, e -> e.isAlive() && !com.mixaold.burmalda.util.BurmaldaCompat.isRemoved(e));

            for (Mob mob : mobs) {
                mob.setDeltaMovement(mob.getDeltaMovement().x, 2.0, mob.getDeltaMovement().z);
                com.mixaold.burmalda.util.BurmaldaCompat.markVelocityDirty(mob);
            }
        }
    }
}
