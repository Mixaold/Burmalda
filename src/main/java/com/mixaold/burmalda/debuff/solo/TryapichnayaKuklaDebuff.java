package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Knockback multiplier: handled by PlayerEntityMixin via DebuffManager check. */
public class TryapichnayaKuklaDebuff extends Debuff {

    public TryapichnayaKuklaDebuff() {
        super("tryapichnaya_kukla", "Ragdoll",
                "Knockback from any damage is 10x stronger",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.tryapichnaya_kukla.start", "§6[Ragdoll] §fYour body is like a ragdoll now."), false);
    }
}
