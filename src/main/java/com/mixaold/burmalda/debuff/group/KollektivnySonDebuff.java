package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public class KollektivnySonDebuff extends Debuff {

    public KollektivnySonDebuff() {
        super("son", "Group Levitation",
                "Everyone — players and mobs — floats in the air",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        applyEffects(server);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        // Re-apply every 10 seconds to keep effects going (and catch newly-spawned mobs)
        if (ticksActive % 200 == 0) applyEffects(server);
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        forEachAffected(server, e -> {
            e.removeEffect(MobEffects.LEVITATION);
            e.removeEffect(MobEffects.SLOW_FALLING);
        });
    }

    private void applyEffects(MinecraftServer server) {
        forEachAffected(server, e -> {
            e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 250, 1, false, true));
            e.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 250, 0, false, true));
        });
    }

    // Players + every living mob around them.
    private void forEachAffected(MinecraftServer server, java.util.function.Consumer<LivingEntity> action) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            action.accept(p);
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(p);
            AABB box = com.mixaold.burmalda.util.BurmaldaCompat.aabbOfSize(com.mixaold.burmalda.util.BurmaldaCompat.pos(p), 96, 64, 96);
            for (LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, box,
                    m -> m.isAlive() && !(m instanceof ServerPlayer))) {
                action.accept(e);
            }
        }
    }
}
