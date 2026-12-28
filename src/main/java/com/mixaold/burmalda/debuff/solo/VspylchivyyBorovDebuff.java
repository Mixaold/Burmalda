package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class VspylchivyyBorovDebuff extends Debuff {

    private boolean exploding = false;
    private int cooldown = 0;

    public VspylchivyyBorovDebuff() {
        super("vspylchivyy_borov", "Explosive Boar",
                "Took damage — explosion. Bystanders weren't asked",
                DebuffType.SOLO);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        exploding = false;
        cooldown = 0;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (cooldown > 0) cooldown--;
    }

    @Override
    public boolean onDamage(ServerPlayer player, float amount) {
        if (exploding || cooldown > 0) return false;
        exploding = true;
        cooldown = 25; // 1.25s cooldown to prevent chain explosions
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        BurmaldaCompat.explode(world, null,
                player.getX(), player.getY(), player.getZ(),
                3.0f, true);
        exploding = false;
        return false;
    }
}
