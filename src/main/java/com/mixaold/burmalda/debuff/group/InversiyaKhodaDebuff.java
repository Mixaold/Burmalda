package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Client-side effect: W/S inversion via KeyboardInputMixin reading ClientDebuffState.invertForwardBackControls() */
public class InversiyaKhodaDebuff extends Debuff {

    public InversiyaKhodaDebuff() {
        super("inversiya_khoda", "Movement Inversion",
                "Forward/back inverted for all",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            com.mixaold.burmalda.util.BurmaldaCompat.msg(p, BurmaldaCompat.tr("burmalda.chat.inversiya_khoda.start", "§d[Movement Inversion] §fW is S. S is W. Forward goes backward."), false);
        }
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            com.mixaold.burmalda.util.BurmaldaCompat.msg(p, BurmaldaCompat.tr("burmalda.chat.inversiya_khoda.end", "§d[Movement Inversion] §fWorld is normal again."), false);
        }
    }
}
