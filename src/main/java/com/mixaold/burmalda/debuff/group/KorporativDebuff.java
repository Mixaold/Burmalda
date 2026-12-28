package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class KorporativDebuff extends Debuff {

    public KorporativDebuff() {
        super("korporativ", "Office Party",
                "Nausea + speed + jump boost + slowness",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        applyEffects(server);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % 200 == 0) applyEffects(server);
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.removeEffect(com.mixaold.burmalda.util.BurmaldaCompat.effNausea());
            p.removeEffect(com.mixaold.burmalda.util.BurmaldaCompat.effSpeed());
            p.removeEffect(com.mixaold.burmalda.util.BurmaldaCompat.effJumpBoost());
            p.removeEffect(com.mixaold.burmalda.util.BurmaldaCompat.effSlowness());
        }
    }

    private void applyEffects(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effNausea(), 250, 0, false, true));
            p.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effSpeed(), 250, 1, false, true));
            p.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effJumpBoost(), 250, 2, false, true));
            p.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effSlowness(), 250, 1, false, true));
        }
    }
}
