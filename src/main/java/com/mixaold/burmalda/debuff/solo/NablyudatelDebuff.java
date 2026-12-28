package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NablyudatelDebuff extends Debuff {

    public NablyudatelDebuff() {
        super("nablyudatel", "Observer Effect",
                "While anyone — player or mob — watches you, you stand frozen",
                DebuffType.SOLO);
    }

    // Where each watched player was frozen — used to snap them back if they try to jump/drift away.
    private final java.util.Map<java.util.UUID, Vec3> lockPos = new java.util.HashMap<>();

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        java.util.UUID id = player.getUUID();
        if (!isBeingWatched(player)) { lockPos.remove(id); return; }

        Vec3 lock = lockPos.get(id);
        if (lock == null) { lock = com.mixaold.burmalda.util.BurmaldaCompat.pos(player); lockPos.put(id, lock); }

        // TOTAL freeze: Slowness 127 kills walking, velocity is fully zeroed, and if they manage to
        // jump/drift off the spot we teleport them straight back — no escaping while watched.
        player.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effSlowness(), 5, 127, false, false, false));
        player.setDeltaMovement(0, 0, 0);
        com.mixaold.burmalda.util.BurmaldaCompat.markVelocityDirty(player);

        Vec3 cur = com.mixaold.burmalda.util.BurmaldaCompat.pos(player);
        if (cur.distanceTo(lock) > 0.08) {
            // keep their look direction (so they can still glance around), just yank position back
            com.mixaold.burmalda.util.BurmaldaCompat.teleport(player,
                    com.mixaold.burmalda.util.BurmaldaCompat.world(player),
                    lock.x, lock.y, lock.z, com.mixaold.burmalda.util.BurmaldaCompat.yRot(player), com.mixaold.burmalda.util.BurmaldaCompat.xRot(player));
        }

        if (ticksActive % 20 == 0) {
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.nablyudatel.watched",
                    "§c[Observer Effect] §fYou're being watched!"), true);
        }
    }

    private boolean isBeingWatched(ServerPlayer target) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(target);
        // Other players looking at you
        List<ServerPlayer> others = com.mixaold.burmalda.util.BurmaldaCompat.server(target).getPlayerList().getPlayers();
        for (ServerPlayer observer : others) {
            if (observer.getUUID().equals(target.getUUID())) continue;
            if (watches(observer, target, world)) return true;
        }
        // Any mob looking at you
        Vec3 tp = com.mixaold.burmalda.util.BurmaldaCompat.pos(target);
        for (Mob mob : world.getEntitiesOfClass(Mob.class, com.mixaold.burmalda.util.BurmaldaCompat.aabbOfSize(tp, 64, 48, 64), m -> m.isAlive())) {
            if (watches(mob, target, world)) return true;
        }
        return false;
    }

    private boolean watches(LivingEntity observer, ServerPlayer target, ServerLevel world) {
        double dist = observer.distanceTo(target);
        if (dist > 30) return false;
        Vec3 look = observer.getViewVector(1.0f).normalize();
        Vec3 toTarget = com.mixaold.burmalda.util.BurmaldaCompat.eyePos(target).subtract(com.mixaold.burmalda.util.BurmaldaCompat.eyePos(observer)).normalize();
        if (look.dot(toTarget) <= 0.5) return false;
        // Blocks break the gaze — require an unobstructed line of sight, eye to eye.
        return hasLineOfSight(observer, target, world);
    }

    private boolean hasLineOfSight(LivingEntity observer, ServerPlayer target, ServerLevel world) {
        net.minecraft.world.phys.BlockHitResult hit = world.clip(new net.minecraft.world.level.ClipContext(
                com.mixaold.burmalda.util.BurmaldaCompat.eyePos(observer), com.mixaold.burmalda.util.BurmaldaCompat.eyePos(target),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,
                observer));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }
}
