package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public class RadioaktivnyDebuff extends Debuff {

    private static final int INTERVAL = 100; // 5 seconds

    public RadioaktivnyDebuff() {
        super("radioaktivnyy", "Radioactive",
                "Deals damage to everyone nearby every 5 seconds",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.setGlowing(player, true);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.setGlowing(player, false);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % 20 == 0) {
            com.mixaold.burmalda.util.BurmaldaCompat.setGlowing(player, true);
        }
        if (ticksActive % INTERVAL != 0) return;

        AABB box = com.mixaold.burmalda.util.BurmaldaCompat.aabbOfSize(com.mixaold.burmalda.util.BurmaldaCompat.pos(player), 8, 6, 8);
        List<LivingEntity> nearby = com.mixaold.burmalda.util.BurmaldaCompat.world(player).getEntitiesOfClass(
                LivingEntity.class, box, e -> e.isAlive() && e != player);

        for (LivingEntity entity : nearby) {
            com.mixaold.burmalda.util.BurmaldaCompat.damage(entity, BurmaldaCompat.genericDamage(com.mixaold.burmalda.util.BurmaldaCompat.world(player)), 1.0f);
        }
    }
}
