package com.mixaold.burmalda;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.WorldServer;

import java.util.*;

/**
 * 1.12.2 implementations of Shahed drone (with ArmorStand head-block quadcopter visual + pitched buzz)
 * and Meteorite Storm (falling ArmorStand magma/netherrack meteors with craters & fire).
 */
public final class ShahedAndMeteor112 {

    private static final Random RANDOM = new Random();

    public static EntityArmorStand spawnVisualStand(WorldServer w, double x, double y, double z, Block block, int meta) {
        EntityArmorStand stand = new EntityArmorStand(w, x, y, z);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.setEntityInvulnerable(true);
        stand.setSilent(true);
        NBTTagCompound tag = new NBTTagCompound();
        stand.writeEntityToNBT(tag);
        tag.setBoolean("Marker", true);
        tag.setBoolean("Small", true);
        stand.readEntityFromNBT(tag);
        stand.setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(block, 1, meta));
        w.spawnEntity(stand);
        return stand;
    }

    public static final class ShakhedDebuff112 extends Debuff112 {
        private static final double SPEED = 0.65;
        private static final int LIFETIME = 360;
        private static final int SPAWN_INTERVAL = 500;

        private static final class Drone {
            final UUID owner;
            final EntityArmorStand carrier;
            final List<EntityArmorStand> parts = new ArrayList<>();
            final boolean fake;
            int age;
            Drone(UUID owner, EntityArmorStand carrier, boolean fake) {
                this.owner = owner; this.carrier = carrier; this.fake = fake;
            }
            void kill() {
                if (!carrier.isDead) carrier.setDead();
                for (EntityArmorStand p : parts) if (!p.isDead) p.setDead();
                parts.clear();
            }
        }

        private final List<Drone> drones = new ArrayList<>();

        public ShakhedDebuff112() {
            super("shakhed", "Shahed", "Homing quadcopter drones hunt you down", false);
        }

        @Override
        public void onStart(EntityPlayerMP player) {
            spawnDrone(player);
        }

        @Override
        public void onEnd(EntityPlayerMP player) {
            Iterator<Drone> it = drones.iterator();
            while (it.hasNext()) {
                Drone d = it.next();
                if (d.owner.equals(player.getUniqueID())) {
                    d.kill();
                    it.remove();
                }
            }
        }

        @Override
        public void onPlayerTick(EntityPlayerMP player, int ticksActive) {
            if (ticksActive > 0 && ticksActive % SPAWN_INTERVAL == 0) {
                spawnDrone(player);
            }
            WorldServer w = player.getServerWorld();
            Iterator<Drone> it = drones.iterator();
            while (it.hasNext()) {
                Drone d = it.next();
                if (!d.owner.equals(player.getUniqueID())) continue;
                d.age++;
                if (d.carrier.isDead || d.age > LIFETIME) {
                    d.kill();
                    it.remove();
                    continue;
                }
                Vec3d cur = new Vec3d(d.carrier.posX, d.carrier.posY, d.carrier.posZ);
                Vec3d target = new Vec3d(player.posX, player.posY + player.getEyeHeight() * 0.6, player.posZ);
                double dist = cur.distanceTo(target);
                if (dist < 1.6) {
                    detonate(w, d, player);
                    it.remove();
                    continue;
                }
                Vec3d dir = target.subtract(cur).normalize();
                Vec3d next = cur.add(dir.scale(SPEED));
                float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
                d.carrier.setPositionAndRotation(next.x, next.y, next.z, yaw, 0f);

                // Update quadcopter body + 4 rotor arms around carrier
                double rad = Math.toRadians(yaw);
                double cos = Math.cos(rad), sin = Math.sin(rad);
                double[][] offs = {
                    {0.0, -0.35, 0.0},
                    {0.65, -0.25, 0.65},
                    {-0.65, -0.25, 0.65},
                    {0.65, -0.25, -0.65},
                    {-0.65, -0.25, -0.65}
                };
                for (int i = 0; i < d.parts.size() && i < offs.length; i++) {
                    EntityArmorStand part = d.parts.get(i);
                    double ox = offs[i][0] * cos - offs[i][2] * sin;
                    double oz = offs[i][0] * sin + offs[i][2] * cos;
                    float rot = i == 0 ? yaw : (yaw + ticksActive * 45f) % 360f;
                    part.setPositionAndRotation(next.x + ox, next.y + offs[i][1], next.z + oz, rot, 0f);
                }

                // Pitched motor buzz (1.12.2 adaptation for BEE_LOOP_AGGRESSIVE)
                int sndInt = dist < 6 ? 4 : (dist < 14 ? 5 : 7);
                if (ticksActive % sndInt == 0) {
                    float pitch = (float) Math.max(0.55, Math.min(1.15, 1.2 - dist * 0.035));
                    w.playSound(null, next.x, next.y, next.z, SoundEvents.ENTITY_BLAZE_AMBIENT, SoundCategory.HOSTILE, 0.65f, pitch);
                    w.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, next.x, next.y + 0.2, next.z, 2, 0.1, 0.1, 0.1, 0.01);
                }

                // Hit solid block check for real drones
                if (!d.fake) {
                    BlockPos bp = new BlockPos(next.x, next.y, next.z);
                    if (w.isBlockLoaded(bp) && !w.isAirBlock(bp) && w.getBlockState(bp).getMaterial().isSolid()) {
                        detonate(w, d, player);
                        it.remove();
                    }
                }
            }
        }

        private void spawnDrone(EntityPlayerMP player) {
            WorldServer w = player.getServerWorld();
            double angle = RANDOM.nextDouble() * Math.PI * 2.0;
            double x = player.posX + Math.cos(angle) * 42.0;
            double y = player.posY + 14.0 + RANDOM.nextDouble() * 8.0;
            double z = player.posZ + Math.sin(angle) * 42.0;
            boolean fake = RANDOM.nextInt(4) == 0;

            EntityArmorStand carrier = spawnVisualStand(w, x, y, z, Blocks.OBSIDIAN, 0);
            carrier.setCustomNameTag(fake ? "\u00a7a[FAKE] SHAHED" : "\u00a7c\u2622 SHAHED");
            carrier.setAlwaysRenderNameTag(true);

            Drone d = new Drone(player.getUniqueID(), carrier, fake);
            d.parts.add(spawnVisualStand(w, x, y - 0.35, z, Blocks.REDSTONE_BLOCK, 0));
            for (int i = 0; i < 4; i++) {
                d.parts.add(spawnVisualStand(w, x, y - 0.25, z, Blocks.CONCRETE, 15));
            }
            drones.add(d);
            player.sendStatusMessage(new TextComponentTranslation("burmalda.chat.shakhed.detected"), true);
        }

        private void detonate(WorldServer w, Drone d, EntityPlayerMP player) {
            double x = d.carrier.posX, y = d.carrier.posY, z = d.carrier.posZ;
            d.kill();
            if (d.fake) {
                w.playSound(null, x, y, z, SoundEvents.ENTITY_FIREWORK_BLAST, SoundCategory.HOSTILE, 1.4f, 1.3f);
                w.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK, x, y, z, 28, 0.6, 0.6, 0.6, 0.12);
                player.sendStatusMessage(new TextComponentTranslation("burmalda.chat.shakhed.fake"), true);
            } else {
                w.createExplosion(null, x, y, z, 3.2f, true);
                w.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, x, y, z, 1, 0.0, 0.0, 0.0, 0.0, new int[0]);
            }
        }
    }

    public static final class MeteoroitnyStormDebuff112 extends Debuff112 {
        private static final int SPAWN_INTERVAL = 45;

        private static final class Meteor {
            final WorldServer w;
            final List<EntityArmorStand> parts = new ArrayList<>();
            double x, y, z;
            final double vx, vy, vz;
            int age;
            Meteor(WorldServer w, double x, double y, double z, double vx, double vy, double vz) {
                this.w = w; this.x = x; this.y = y; this.z = z;
                this.vx = vx; this.vy = vy; this.vz = vz;
            }
            void kill() {
                for (EntityArmorStand p : parts) if (!p.isDead) p.setDead();
                parts.clear();
            }
        }

        private final List<Meteor> meteors = new ArrayList<>();

        public MeteoroitnyStormDebuff112() {
            super("meteorit_shtorm", "Meteor Storm", "Blazing meteors rain from the sky", true);
        }

        @Override
        public void onGroupStart(MinecraftServer server) {
            BurmaldaMod112.broadcast(server, new TextComponentTranslation("burmalda.chat.meteorit_shtorm.incoming"));
        }

        @Override
        public void onGroupEnd(MinecraftServer server) {
            for (Meteor m : meteors) m.kill();
            meteors.clear();
        }

        @Override
        public void onGroupTick(MinecraftServer server, int ticksActive) {
            List<EntityPlayerMP> players = server.getPlayerList().getPlayers();
            if (ticksActive % SPAWN_INTERVAL == 0 && !players.isEmpty()) {
                EntityPlayerMP target = players.get(RANDOM.nextInt(players.size()));
                spawnMeteor(target);
            }
            Iterator<Meteor> it = meteors.iterator();
            while (it.hasNext()) {
                Meteor m = it.next();
                m.age++;
                m.x += m.vx;
                m.y += m.vy;
                m.z += m.vz;
                if (m.age > 240 || m.y < 2) {
                    m.kill();
                    it.remove();
                    continue;
                }
                double[][] offs = {{0, 0, 0}, {0.5, 0.3, 0}, {-0.5, 0.2, 0.4}, {0, -0.4, -0.4}};
                for (int i = 0; i < m.parts.size() && i < offs.length; i++) {
                    EntityArmorStand p = m.parts.get(i);
                    p.setPositionAndRotation(m.x + offs[i][0], m.y + offs[i][1], m.z + offs[i][2], (m.age * 18f) % 360f, 0f);
                }
                if (m.age % 2 == 0) {
                    m.w.spawnParticle(EnumParticleTypes.FLAME, m.x, m.y + 0.5, m.z, 6, 0.4, 0.4, 0.4, 0.04);
                    m.w.spawnParticle(EnumParticleTypes.SMOKE_LARGE, m.x, m.y + 0.8, m.z, 4, 0.3, 0.3, 0.3, 0.02);
                }
                BlockPos bp = new BlockPos(m.x, m.y, m.z);
                if (m.w.isBlockLoaded(bp) && !m.w.isAirBlock(bp) && m.w.getBlockState(bp).getMaterial().isSolid()) {
                    impact(m);
                    it.remove();
                }
            }
        }

        private void spawnMeteor(EntityPlayerMP player) {
            WorldServer w = player.getServerWorld();
            double tx = player.posX + (RANDOM.nextDouble() - 0.5) * 30.0;
            double tz = player.posZ + (RANDOM.nextDouble() - 0.5) * 30.0;
            double sx = tx + (RANDOM.nextDouble() - 0.5) * 24.0;
            double sy = player.posY + 42.0;
            double sz = tz + (RANDOM.nextDouble() - 0.5) * 24.0;
            double dx = tx - sx, dy = player.posY - sy, dz = tz - sz;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double spd = 1.15;
            Meteor m = new Meteor(w, sx, sy, sz, dx / len * spd, dy / len * spd, dz / len * spd);
            m.parts.add(spawnVisualStand(w, sx, sy, sz, Blocks.MAGMA, 0));
            m.parts.add(spawnVisualStand(w, sx, sy, sz, Blocks.NETHERRACK, 0));
            m.parts.add(spawnVisualStand(w, sx, sy, sz, Blocks.OBSIDIAN, 0));
            m.parts.add(spawnVisualStand(w, sx, sy, sz, Blocks.MAGMA, 0));
            meteors.add(m);
            w.playSound(null, sx, sy, sz, SoundEvents.ENTITY_GHAST_SHOOT, SoundCategory.HOSTILE, 2.0f, 0.5f);
        }

        private void impact(Meteor m) {
            double x = m.x, y = m.y, z = m.z;
            m.kill();
            m.w.createExplosion(null, x, y, z, 3.5f, true);
            m.w.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, x, y, z, 2, 0.8, 0.8, 0.8, 0.0, new int[0]);
            BlockPos c = new BlockPos(x, y, z);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx * dx + dz * dz <= 4 && RANDOM.nextInt(3) == 0) {
                        BlockPos p = c.add(dx, -1, dz);
                        if (m.w.isBlockLoaded(p) && m.w.getBlockState(p).getBlock() != Blocks.BEDROCK) {
                            m.w.setBlockState(p, Blocks.MAGMA.getDefaultState(), 2);
                        }
                    }
                }
            }
            AxisAlignedBB box = new AxisAlignedBB(x - 5, y - 5, z - 5, x + 5, y + 5, z + 5);
            for (EntityLivingBase e : m.w.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
                e.setFire(4);
            }
        }
    }
}
