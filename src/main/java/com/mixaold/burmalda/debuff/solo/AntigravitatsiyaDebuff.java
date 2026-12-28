package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class AntigravitatsiyaDebuff extends Debuff {

    private static final int INTERVAL = 500; // 25 seconds

    public AntigravitatsiyaDebuff() {
        super("antigravitatsiya", "Anti-Gravity",
                "Launched upward every 25 seconds, sky is the limit",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;
        // Launch player upward
        player.setDeltaMovement(player.getDeltaMovement().x, 2.8, player.getDeltaMovement().z);
        com.mixaold.burmalda.util.BurmaldaCompat.markVelocityDirty(player);
        BurmaldaAdvancements.trigger(player, BurmaldaAdvancements.ANTIGRAVITY_LAUNCH);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.antigravity.liftoff", "§b[Anti-Gravity] §fLIFT OFF!"), true);
    }
}
