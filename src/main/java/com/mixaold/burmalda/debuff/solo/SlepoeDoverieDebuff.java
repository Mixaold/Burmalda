package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Client-side effect: hotbar and HP hidden via InGameHudMixin reading ClientDebuffState. */
public class SlepoeDoverieDebuff extends Debuff {

    public SlepoeDoverieDebuff() {
        super("slepoe_doverie", "Blind Trust",
                "HP and hotbar hidden — live by feel",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.slepoe_doverie.start", "§7[Blind Trust] §fHotbar and HP hidden. Improvise."), false);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.slepoe_doverie.end", "§7[Blind Trust] §fEverything visible now."), false);
    }
}
