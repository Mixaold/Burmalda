package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import java.util.List;

public class ChernayaPyatnotsaDebuff extends Debuff {

    private static final int   TICK_INTERVAL = 5;    // pull every 5 ticks
    private static final double SEARCH_RADIUS = 64.0; // blocks around each player
    private static final double MIN_DIST      = 1.5;  // stop pulling when this close
    private static final double BASE_SPEED    = 0.4;  // blocks/tick at long range

    public ChernayaPyatnotsaDebuff() {
        super("chernaya_pyatnitsa", "Black Friday",
                "All ground items fly toward players",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.chernaya_pyatnitsa.start", "§6[Black Friday] §fEverything on the ground flies to you. SALES!"), false);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % TICK_INTERVAL != 0) return;

        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        for (ServerLevel world : server.getAllLevels()) {
            for (ServerPlayer player : players) {
                AABB box = com.mixaold.burmalda.util.BurmaldaCompat.aabbOfSize(com.mixaold.burmalda.util.BurmaldaCompat.pos(player), SEARCH_RADIUS * 2, SEARCH_RADIUS, SEARCH_RADIUS * 2);
                List<ItemEntity> items = world.getEntitiesOfClass(ItemEntity.class, box,
                        e -> !com.mixaold.burmalda.util.BurmaldaCompat.isRemoved(e) && com.mixaold.burmalda.util.BurmaldaCompat.entityWorld(e) == world);

                for (ItemEntity item : items) {
                    // Find nearest player to this item
                    ServerPlayer nearest = null;
                    double minDist = Double.MAX_VALUE;
                    for (ServerPlayer p : players) {
                        if (com.mixaold.burmalda.util.BurmaldaCompat.world(p) != world) continue;
                        double d = p.distanceToSqr(item);
                        if (d < minDist) { minDist = d; nearest = p; }
                    }
                    if (nearest == null) continue;
                    minDist = Math.sqrt(minDist);
                    if (minDist < MIN_DIST) continue;

                    double dx = nearest.getX() - item.getX();
                    double dy = nearest.getY() + 0.5 - item.getY();
                    double dz = nearest.getZ() - item.getZ();
                    double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double speed = Math.min(1.0, BASE_SPEED + 2.0 / minDist);

                    item.setDeltaMovement(dx / len * speed, dy / len * speed, dz / len * speed);
                    item.setPickUpDelay(0);
                }
            }
        }
    }
}
