package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.ArrayDeque;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class DezhaVuDebuff extends Debuff {

    private static final int SNAPSHOT_INTERVAL = 20;
    private static final int MAX_HISTORY = 20;
    // Random 15–30 s between rollbacks so the player gets a real window to actually move
    private static final int MIN_INTERVAL = 300;
    private static final int MAX_INTERVAL = 600;
    private static final java.util.Random RANDOM = new java.util.Random();

    private final ArrayDeque<Vec3> history = new ArrayDeque<>();
    private int nextRollbackTick = 0;

    public DezhaVuDebuff() {
        super("dezhavu", "Déjà Vu",
                "Every 15-30 seconds you're rolled back in time",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        history.clear();
        nextRollbackTick = MIN_INTERVAL + RANDOM.nextInt(MAX_INTERVAL - MIN_INTERVAL + 1);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        history.clear();
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % SNAPSHOT_INTERVAL == 0) {
            history.addLast(com.mixaold.burmalda.util.BurmaldaCompat.pos(player));
            while (history.size() > MAX_HISTORY) {
                history.pollFirst();
            }
        }

        if (ticksActive >= nextRollbackTick && !history.isEmpty()) {
            nextRollbackTick = ticksActive + MIN_INTERVAL + RANDOM.nextInt(MAX_INTERVAL - MIN_INTERVAL + 1);
            Vec3 target = history.pollFirst();
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
            com.mixaold.burmalda.util.BurmaldaCompat.teleport(player, world, target.x, target.y, target.z,
                    com.mixaold.burmalda.util.BurmaldaCompat.yRot(player), com.mixaold.burmalda.util.BurmaldaCompat.xRot(player));
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dezhavu.rollback", "§b[Déjà Vu] §fRolled back."), false);
        }
    }
}
