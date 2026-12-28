package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ShakhedDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int SPAWN_INTERVAL = 600;   // 30 sec
    private static final int MAX_LIFETIME   = 500;   // 25 sec to reach player
    private static final float FAKE_CHANCE  = 0.05f; // 5% fake
    private static final double SPEED             = 0.75; // fast enough to be hard to outrun
    private static final double EXPLODE_DIST      = 1.8;
    private static final double FAKE_VANISH_DIST  = 3.0;

    private static final class Entry {
        final int entityId;
        final boolean fake;
        final int spawnedAt;
        Entry(int entityId, boolean fake, int spawnedAt) { this.entityId = entityId; this.fake = fake; this.spawnedAt = spawnedAt; }
        int entityId() { return entityId; }
        boolean fake() { return fake; }
        int spawnedAt() { return spawnedAt; }
    }
    // Per-player active drones — this debuff is a shared singleton, so all live state must be keyed by player.
    private final java.util.Map<java.util.UUID, List<Entry>> activeByPlayer = new java.util.HashMap<>();
    // Consecutive real strikes survived without a direct hit, per player → «Уворот года» at 5.
    private final java.util.Map<java.util.UUID, Integer> dodgeStreak = new java.util.HashMap<>();

    private List<Entry> activeFor(ServerPlayer player) {
        return activeByPlayer.computeIfAbsent(player.getUUID(), k -> new ArrayList<>());
    }

    public ShakhedDebuff() {
        super("shakhed", "Shahed",
                "Every 30 seconds — TNT flies at you like a drone",
                DebuffType.SOLO);
    }

    /** A real strike resolved without a direct hit — count it toward «Уворот года». */
    private void registerDodge(ServerPlayer player) {
        int s = dodgeStreak.merge(player.getUUID(), 1, Integer::sum);
        if (s >= 5) BurmaldaAdvancements.trigger(player, BurmaldaAdvancements.SHAHED_ACE);
    }

    @Override
    public void onStart(ServerPlayer player) {
        activeByPlayer.put(player.getUUID(), new ArrayList<>());
        dodgeStreak.remove(player.getUUID());
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.shakhed.start", "§c[☢ SHAHED] §fPilot is airborne. Hide."), false);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        for (Entry e : activeFor(player)) {
            Entity entity = world.getEntity(e.entityId());
            if (entity != null) BurmaldaCompat.discard(entity);
            com.mixaold.burmalda.entity.ShahedDroneVisual.remove(world, e.entityId());
        }
        activeByPlayer.remove(player.getUUID());
        if (player.isAlive()) {
            BurmaldaAdvancements.trigger(player, BurmaldaAdvancements.SHAHED_SURVIVED);
        }
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % SPAWN_INTERVAL == 0) {
            spawnShahed(player, ticksActive);
        }
        updateActive(player, ticksActive);
    }

    private void spawnShahed(ServerPlayer player, int tick) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        boolean fake = RANDOM.nextFloat() < FAKE_CHANCE;

        double angle = RANDOM.nextDouble() * Math.PI * 2;
        double x = player.getX() + Math.cos(angle) * 55;             // farther away
        double y = player.getY() + 20 + RANDOM.nextDouble() * 12;    // higher up (+20..+32)
        double z = player.getZ() + Math.sin(angle) * 55;

        // Invisible armor-stand carrier (NOT a phantom) — it only provides position + a hitbox for
        // collision; the visible drone is the block quadcopter built by ShahedDroneVisual.
        net.minecraft.world.entity.decoration.ArmorStand drone =
                com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.ARMOR_STAND, world);
        if (drone == null) return;
        drone.setPos(x, y, z);
        drone.setNoGravity(true);
        com.mixaold.burmalda.util.BurmaldaCompat.setInvulnerable(drone, true);
        drone.setSilent(true);
        drone.setInvisible(true); // carrier is fully hidden — armor stands vanish completely when invisible
        drone.setCustomName(BurmaldaCompat.lit(fake ? "§a[FAKE] SHAHED" : "§c☢ SHAHED"));
        drone.setCustomNameVisible(true);
        world.addFreshEntity(drone);
        com.mixaold.burmalda.entity.ShahedDroneVisual.spawn(world, drone);

        activeFor(player).add(new Entry(drone.getId(), fake, tick));
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.shakhed.detected", "§c[☢ SHAHED] §fTarget acquired. Incoming."), true);
    }

    private void updateActive(ServerPlayer player, int ticksActive) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        List<Entry> active = activeFor(player);
        List<Entry> toRemove = new ArrayList<>();

        for (Entry entry : active) {
            Entity entity = world.getEntity(entry.entityId());
            if (entity == null) { toRemove.add(entry); continue; }

            // Max lifetime check
            if (ticksActive - entry.spawnedAt() > MAX_LIFETIME) {
                if (!entry.fake()) detonate(world, entity, player);
                else BurmaldaCompat.discard(entity);
                toRemove.add(entry);
                continue;
            }

            // Water soaks the fuse — drone is dead, no boom
            if (entity.isInWater()) {
                BurmaldaCompat.discard(entity);
                toRemove.add(entry);
                registerDodge(player); // neutralized the strike = a dodge
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.shakhed.drowned",
                        "§a[☢ SHAHED] §fDrone hit the water. Fuse soaked, threat neutralized."), true);
                continue;
            }

            Vec3 entityPos = com.mixaold.burmalda.util.BurmaldaCompat.pos(entity);
            Vec3 target    = com.mixaold.burmalda.util.BurmaldaCompat.eyePos(player);
            double dist     = entityPos.distanceTo(target);

            // Fake: vanish and taunt when close
            if (entry.fake() && dist < FAKE_VANISH_DIST) {
                BurmaldaCompat.discard(entity);
                toRemove.add(entry);
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.shakhed.fake", "§a[SHAHED] §fFAKE. Lucky you."), true);
                continue;
            }

            // Real: explode on player contact
            if (!entry.fake() && dist < EXPLODE_DIST) {
                detonate(world, entity, player);
                toRemove.add(entry);
                continue;
            }

            // Real: explode on block contact — expand box outward so touching a face counts
            if (!entry.fake()) {
                boolean hitBlock = BlockPos.betweenClosedStream(entity.getBoundingBox().inflate(0.1))
                        .anyMatch(pos -> {
                            net.minecraft.world.level.block.state.BlockState bs = world.getBlockState(pos);
                            return !bs.isAir() && bs.getFluidState().isEmpty();
                        });
                if (hitBlock) {
                    detonate(world, entity, player);
                    toRemove.add(entry);
                    continue;
                }
                // Also explode on mob contact
                boolean hitMob = !world.getEntitiesOfClass(LivingEntity.class,
                        entity.getBoundingBox().inflate(0.6),
                        e -> e.isAlive() && e != player && e != entity).isEmpty();
                if (hitMob) {
                    detonate(world, entity, player);
                    toRemove.add(entry);
                    continue;
                }
            }

            // Steer toward player — constant speed. The drone is a (mob) LivingEntity, so we drive
            // it by setting position directly each tick (velocity-only gets damped by mob physics);
            // the client interpolates between the synced positions, so it still looks smooth.
            Vec3 dir   = target.subtract(entityPos).normalize();
            Vec3 step  = dir.scale(SPEED);
            entity.setDeltaMovement(Vec3.ZERO);
            Vec3 nextPos = entityPos.add(step);
            entity.setPos(nextPos.x, nextPos.y, nextPos.z);
            float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
            com.mixaold.burmalda.util.BurmaldaCompat.setYRot(entity, yaw);

            // Drive the block quadcopter to follow + spin its rotors
            com.mixaold.burmalda.entity.ShahedDroneVisual.update(world, entity, ticksActive);

            // Drone buzz — a pitched-down aggressive bee loop reads as an angry quadcopter motor.
            // Played as rapid short one-shots (not a looping instance) so it cuts out within ~1s of
            // detonation instead of droning on. Pitch rises a touch as it closes in.
            int soundInterval = dist < 6 ? 4 : dist < 14 ? 5 : 7;
            float pitch = (float) Math.max(0.55, Math.min(1.05, 1.15 - dist * 0.035));
            if (ticksActive % soundInterval == 0) {
                // High volume → big audible radius (range ≈ 16 × volume), so you hear it coming from afar.
                world.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.BEE_LOOP_AGGRESSIVE,
                        SoundSource.HOSTILE, 6.0f, pitch);
            }
        }

        // Tear down the block quadcopter for any carrier that died/detonated this tick
        for (Entry e : toRemove) com.mixaold.burmalda.entity.ShahedDroneVisual.remove(world, e.entityId());
        active.removeAll(toRemove);
    }

    private void detonate(ServerLevel world, Entity entity, ServerPlayer player) {
        // Cut the buzz the instant it blows up — one-shot sounds can't be stopped, so without this
        // the aggressive-bee loop keeps droning 2-3s after the explosion. StopSound kills it now.
        //? if >=1.21.11 {
        /*net.minecraft.resources.Identifier buzz = BurmaldaCompat.id("minecraft", "entity.bee.loop_aggressive");
        *///? } else {
        net.minecraft.resources.ResourceLocation buzz = BurmaldaCompat.id("minecraft", "entity.bee.loop_aggressive");
        //? }
        for (ServerPlayer p : com.mixaold.burmalda.util.BurmaldaCompat.server(player).getPlayerList().getPlayers()) {
            if (com.mixaold.burmalda.util.BurmaldaCompat.world(p) == world
                    && p.distanceToSqr(entity.getX(), entity.getY(), entity.getZ()) < 130 * 130) {
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(buzz, SoundSource.HOSTILE));
            }
        }

        double dist = com.mixaold.burmalda.util.BurmaldaCompat.pos(entity).distanceTo(com.mixaold.burmalda.util.BurmaldaCompat.pos(player));
        BurmaldaCompat.explode(world, null,
                entity.getX(), entity.getY(), entity.getZ(),
                4.5f, true);
        BurmaldaCompat.discard(entity);
        if (dist < 6.0) {
            dodgeStreak.put(player.getUUID(), 0); // direct hit breaks the streak
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.shakhed.hit", "§c[☢ SHAHED] §fDIRECT HIT. Called it."), true);
        } else {
            registerDodge(player); // dodged the strike
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.shakhed.miss", "§c[☢ SHAHED] §fMissed. This time."), true);
        }
    }
}
