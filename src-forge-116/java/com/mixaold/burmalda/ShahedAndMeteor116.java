package com.mixaold.burmalda;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Explosion;
import net.minecraft.world.server.ServerWorld;

import java.util.*;

public final class ShahedAndMeteor116 {
    private static final Random R = new Random();

    public static ArmorStandEntity spawnStand(ServerWorld w, double x, double y, double z, Block block) {
        ArmorStandEntity stand = new ArmorStandEntity(EntityType.ARMOR_STAND, w);
        stand.setPos(x, y, z);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.setInvulnerable(true);
        stand.setSilent(true);
        CompoundNBT tag = new CompoundNBT();
        stand.addAdditionalSaveData(tag);
        tag.putBoolean("Marker", true);
        tag.putBoolean("Small", true);
        stand.readAdditionalSaveData(tag);
        stand.setItemSlot(EquipmentSlotType.HEAD, new ItemStack(block));
        w.addFreshEntity(stand);
        return stand;
    }

    public static final class Shakhed116 extends Debuff116 {
        private static final class Drone {
            final UUID owner;
            final ArmorStandEntity carrier;
            final List<ArmorStandEntity> parts = new ArrayList<>();
            final boolean fake;
            int age;
            Drone(UUID owner, ArmorStandEntity carrier, boolean fake) {
                this.owner = owner; this.carrier = carrier; this.fake = fake;
            }
            void kill() {
                if (!carrier.removed) carrier.remove();
                for (ArmorStandEntity p : parts) if (!p.removed) p.remove();
                parts.clear();
            }
        }
        private final List<Drone> drones = new ArrayList<>();
        public Shakhed116() { super("shakhed", "Shahed", "Homing quadcopter drones hunt you down", false); }

        @Override public void onStart(ServerPlayerEntity p) { spawnDrone(p); }
        @Override public void onEnd(ServerPlayerEntity p) {
            Iterator<Drone> it = drones.iterator();
            while (it.hasNext()) { Drone d = it.next(); if (d.owner.equals(p.getUUID())) { d.kill(); it.remove(); } }
        }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t > 0 && t % 500 == 0) spawnDrone(p);
            ServerWorld w = p.getLevel();
            Iterator<Drone> it = drones.iterator();
            while (it.hasNext()) {
                Drone d = it.next();
                if (!d.owner.equals(p.getUUID())) continue;
                d.age++;
                if (d.carrier.removed || d.age > 360) { d.kill(); it.remove(); continue; }
                Vector3d cur = d.carrier.position();
                Vector3d target = new Vector3d(p.getX(), p.getY() + p.getEyeHeight() * 0.6, p.getZ());
                double dist = cur.distanceTo(target);
                if (dist < 1.6) { detonate(w, d, p); it.remove(); continue; }
                Vector3d dir = target.subtract(cur).normalize();
                Vector3d next = cur.add(dir.scale(0.65));
                float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
                d.carrier.setPos(next.x, next.y, next.z);
                d.carrier.yRot = yaw;

                double rad = Math.toRadians(yaw);
                double cos = Math.cos(rad), sin = Math.sin(rad);
                double[][] offs = {{0,-0.35,0},{0.65,-0.25,0.65},{-0.65,-0.25,0.65},{0.65,-0.25,-0.65},{-0.65,-0.25,-0.65}};
                for (int i = 0; i < d.parts.size() && i < offs.length; i++) {
                    ArmorStandEntity pt = d.parts.get(i);
                    double ox = offs[i][0] * cos - offs[i][2] * sin;
                    double oz = offs[i][0] * sin + offs[i][2] * cos;
                    pt.setPos(next.x + ox, next.y + offs[i][1], next.z + oz);
                    pt.yRot = i == 0 ? yaw : (yaw + t * 45f) % 360f;
                }
                int sndInt = dist < 6 ? 4 : (dist < 14 ? 5 : 7);
                if (t % sndInt == 0) {
                    float pitch = (float) Math.max(0.55, Math.min(1.05, 1.15 - dist * 0.035));
                    w.playSound(null, next.x, next.y, next.z, SoundEvents.BEE_LOOP_AGGRESSIVE, SoundCategory.HOSTILE, 0.8f, pitch);
                    w.sendParticles(ParticleTypes.SMOKE, next.x, next.y + 0.2, next.z, 2, 0.1, 0.1, 0.1, 0.01);
                }
                if (!d.fake) {
                    BlockPos bp = new BlockPos(next.x, next.y, next.z);
                    if (!w.isEmptyBlock(bp) && w.getBlockState(bp).getFluidState().isEmpty()) {
                        detonate(w, d, p); it.remove();
                    }
                }
            }
        }
        private void spawnDrone(ServerPlayerEntity p) {
            ServerWorld w = p.getLevel();
            double a = R.nextDouble() * Math.PI * 2;
            double x = p.getX() + Math.cos(a) * 42, y = p.getY() + 14 + R.nextDouble() * 8, z = p.getZ() + Math.sin(a) * 42;
            boolean fake = R.nextInt(4) == 0;
            ArmorStandEntity c = spawnStand(w, x, y, z, Blocks.OBSIDIAN);
            c.setCustomName(new StringTextComponent(fake ? "\u00a7a[FAKE] SHAHED" : "\u00a7c\u2622 SHAHED"));
            c.setCustomNameVisible(true);
            Drone d = new Drone(p.getUUID(), c, fake);
            d.parts.add(spawnStand(w, x, y - 0.35, z, Blocks.REDSTONE_BLOCK));
            for (int i = 0; i < 4; i++) d.parts.add(spawnStand(w, x, y - 0.25, z, Blocks.BLACK_CONCRETE));
            drones.add(d);
            p.displayClientMessage(new TranslationTextComponent("burmalda.chat.shakhed.incoming"), true);
        }
        private void detonate(ServerWorld w, Drone d, ServerPlayerEntity p) {
            double x = d.carrier.getX(), y = d.carrier.getY(), z = d.carrier.getZ();
            d.kill();
            if (d.fake) {
                w.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundCategory.HOSTILE, 1.4f, 1.3f);
                w.sendParticles(ParticleTypes.FIREWORK, x, y, z, 28, 0.6, 0.6, 0.6, 0.12);
            } else {
                w.explode(null, x, y, z, 3.2f, Explosion.Mode.BREAK);
                w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0, 0, 0, 0);
            }
        }
    }

    public static final class Meteoroitny116 extends Debuff116 {
        private static final class Meteor {
            final ServerWorld w;
            final List<ArmorStandEntity> parts = new ArrayList<>();
            double x, y, z;
            final double vx, vy, vz;
            int age;
            Meteor(ServerWorld w, double x, double y, double z, double vx, double vy, double vz) {
                this.w = w; this.x = x; this.y = y; this.z = z; this.vx = vx; this.vy = vy; this.vz = vz;
            }
            void kill() { for (ArmorStandEntity p : parts) if (!p.removed) p.remove(); parts.clear(); }
        }
        private final List<Meteor> meteors = new ArrayList<>();
        public Meteoroitny116() { super("meteorit_shtorm", "Meteor Storm", "Blazing meteors rain from the sky", true); }

        @Override public void onGroupStart(MinecraftServer s) {
            BurmaldaMod116.broadcast(s, new TranslationTextComponent("burmalda.chat.meteoroitny_storm.start"));
        }
        @Override public void onGroupEnd(MinecraftServer s) { for (Meteor m : meteors) m.kill(); meteors.clear(); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            List<ServerPlayerEntity> ps = s.getPlayerList().getPlayers();
            if (t % 45 == 0 && !ps.isEmpty()) spawnMeteor(ps.get(R.nextInt(ps.size())));
            Iterator<Meteor> it = meteors.iterator();
            while (it.hasNext()) {
                Meteor m = it.next();
                m.age++; m.x += m.vx; m.y += m.vy; m.z += m.vz;
                if (m.age > 240 || m.y < 2) { m.kill(); it.remove(); continue; }
                double[][] offs = {{0,0,0},{0.5,0.3,0},{-0.5,0.2,0.4},{0,-0.4,-0.4}};
                for (int i = 0; i < m.parts.size() && i < offs.length; i++) {
                    m.parts.get(i).setPos(m.x + offs[i][0], m.y + offs[i][1], m.z + offs[i][2]);
                    m.parts.get(i).yRot = (m.age * 18f) % 360f;
                }
                if (m.age % 2 == 0) {
                    m.w.sendParticles(ParticleTypes.FLAME, m.x, m.y + 0.5, m.z, 6, 0.4, 0.4, 0.4, 0.04);
                    m.w.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, m.x, m.y + 0.8, m.z, 3, 0.3, 0.3, 0.3, 0.02);
                }
                BlockPos bp = new BlockPos(m.x, m.y, m.z);
                if (!m.w.isEmptyBlock(bp) && m.w.getBlockState(bp).getFluidState().isEmpty()) {
                    impact(m); it.remove();
                }
            }
        }
        private void spawnMeteor(ServerPlayerEntity p) {
            ServerWorld w = p.getLevel();
            double tx = p.getX() + (R.nextDouble() - 0.5) * 30, tz = p.getZ() + (R.nextDouble() - 0.5) * 30;
            double sx = tx + (R.nextDouble() - 0.5) * 24, sy = p.getY() + 42, sz = tz + (R.nextDouble() - 0.5) * 24;
            double dx = tx - sx, dy = p.getY() - sy, dz = tz - sz;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            Meteor m = new Meteor(w, sx, sy, sz, dx / len * 1.15, dy / len * 1.15, dz / len * 1.15);
            m.parts.add(spawnStand(w, sx, sy, sz, Blocks.MAGMA_BLOCK));
            m.parts.add(spawnStand(w, sx, sy, sz, Blocks.NETHERRACK));
            m.parts.add(spawnStand(w, sx, sy, sz, Blocks.BLACKSTONE));
            m.parts.add(spawnStand(w, sx, sy, sz, Blocks.MAGMA_BLOCK));
            meteors.add(m);
            w.playSound(null, sx, sy, sz, SoundEvents.GHAST_SHOOT, SoundCategory.HOSTILE, 2.0f, 0.5f);
        }
        private void impact(Meteor m) {
            double x = m.x, y = m.y, z = m.z;
            m.kill();
            m.w.explode(null, x, y, z, 3.5f, Explosion.Mode.BREAK);
            m.w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 2, 0.8, 0.8, 0.8, 0.0);
            BlockPos c = new BlockPos(x, y, z);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz <= 4 && R.nextInt(3) == 0) {
                    BlockPos p = c.offset(dx, -1, dz);
                    if (m.w.getBlockState(p).getBlock() != Blocks.BEDROCK) m.w.setBlock(p, Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
                }
            }
            for (LivingEntity e : m.w.getEntitiesOfClass(LivingEntity.class, new AxisAlignedBB(x-5,y-5,z-5,x+5,y+5,z+5))) e.setSecondsOnFire(4);
        }
    }
}
