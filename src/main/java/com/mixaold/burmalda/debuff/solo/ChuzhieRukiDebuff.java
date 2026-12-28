package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ChuzhieRukiDebuff extends Debuff {

    public ChuzhieRukiDebuff() {
        super("chuzhie_ruki", "Someone Else's Hands",
                "RMB is LMB, LMB is RMB. Butterfingers",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.chuzhie_ruki.start", "§6[Someone Else's Hands] §fThe rules have changed."), false);
    }
}
