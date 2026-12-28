package com.mixaold.burmalda.timer;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.debuff.DebuffManager;
import com.mixaold.burmalda.state.BurmaldaState;
import com.mixaold.burmalda.util.BurmaldaLogger;
import com.mixaold.burmalda.util.BurmaldaPlatform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class DebuffTimer {

    public static final int CYCLE_TICKS = 3600;
    public static final int GROUP_EVERY_N_CYCLES = 2;

    private static int pendingFirstAssignTicks = 0;

    public static void schedulePendingAssign() {
        pendingFirstAssignTicks = 100;
    }

    public static void register() {
        BurmaldaPlatform.onServerTick(DebuffTimer::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        BurmaldaState state = BurmaldaState.getServerState(server);
        if (!state.modActive) return;

        if (pendingFirstAssignTicks > 0) {
            pendingFirstAssignTicks--;
            if (pendingFirstAssignTicks == 0) {
                DebuffManager.assignSoloDebuffs(server);
            }
            return;
        }

        state.ticksInCycle++;
        state.setDirty();

        if (state.ticksInCycle % 20 == 0) {
            int remaining = CYCLE_TICKS - state.ticksInCycle;
            DebuffManager.broadcastTimerSync(server, remaining, state.cycleCount);
        }

        DebuffManager.tickPlayerDebuffs(server);

        if (state.ticksInCycle % 5 == 0) {
            DebuffManager.tickObshchagaLinks(server);
        }

        if (state.currentGroupDebuffId != null) {
            state.groupDebuffTicks++;
            DebuffManager.tickGroupDebuff(server);

            if (state.groupDebuffTicks >= CYCLE_TICKS) {
                DebuffManager.endGroupDebuff(server);
            }
        }

        if (state.ticksInCycle >= CYCLE_TICKS) {
            state.ticksInCycle = 0;
            state.cycleCount++;
            BurmaldaLogger.info("New debuff cycle #" + state.cycleCount);

            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.isAlive() && p.getHealth() <= p.getMaxHealth() * 0.4f) {
                    BurmaldaAdvancements.trigger(p, BurmaldaAdvancements.CYCLE_SURVIVED);
                }
            }
            DebuffManager.assignSoloDebuffs(server);

            if (state.cycleCount % GROUP_EVERY_N_CYCLES == 0) {
                DebuffManager.assignGroupDebuff(server);
            }

            state.setDirty();
        }
    }
}
