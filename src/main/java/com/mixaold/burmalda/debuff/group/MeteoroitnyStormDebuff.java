package com.mixaold.burmalda.debuff.group;

//? if >=1.20.1 {
import com.mixaold.burmalda.mixin.DisplayTransformInvoker;
//? }

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
//? if >=1.20.1 {
import com.mixaold.burmalda.mixin.BlockDisplayStateInvoker;
import net.minecraft.world.entity.Display;
//? } else {
/*import com.mixaold.burmalda.mixin.ArmorStandMarkerInvoker;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
*///? }
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MeteoroitnyStormDebuff extends Debuff {

    private static final int SPAWN_INTERVAL = 600;
    private static final int FALL_TICKS     = 27;   // a bit faster descent
    private static final int STEAM_TICKS    = 200;
    private static final int SPAWN_HEIGHT   = 70;
    private static final Random RANDOM      = new Random();

    // Flattened visual sphere: bottom cut at dy=-1, slightly squashed
    private static final int[][] SPHERE_OFFSETS = buildSphereOffsets();

    private static class PendingMeteor {
        final int   impactTick;
        final int   steamEndTick;
        final double x, z;
        final double spawnX, spawnZ;
        final int   groundY;
        final ServerLevel world;
        final List<Entity> entities;
        boolean impacted = false;

        PendingMeteor(int impactTick, int steamEndTick,
                      double x, int groundY, double z,
                      double spawnX, double spawnZ,
                      ServerLevel world, List<Entity> entities) {
            this.impactTick   = impactTick;
            this.steamEndTick = steamEndTick;
            this.x = x; this.groundY = groundY; this.z = z;
            this.spawnX = spawnX; this.spawnZ = spawnZ;
            this.world    = world;
            this.entities = entities;
        }
    }

    private final List<PendingMeteor> pending = new ArrayList<>();

    public MeteoroitnyStormDebuff() {
        super("meteorit_shtorm", "Meteor Storm",
                "NASA didn't warn you. Expect impacts.",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive == 0) {
            pending.clear();
            return;
        }

        if (ticksActive % SPAWN_INTERVAL == 0) {
            List<ServerPlayer> eligible = new ArrayList<>();
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (BurmaldaCompat.world(p).dimension() == Level.OVERWORLD) eligible.add(p);
            }
            if (!eligible.isEmpty()) {
                ServerPlayer target = eligible.get(RANDOM.nextInt(eligible.size()));
                scheduleMeteor(server, target, ticksActive);
            }
        }

        List<PendingMeteor> toRemove = new ArrayList<>();
        for (PendingMeteor pm : pending) {
            if (!pm.impacted) {
                int remaining = pm.impactTick - ticksActive;
                if (remaining > 0) {
                    double progress = 1.0 - (double) remaining / FALL_TICKS;
                    double curX = pm.spawnX + (pm.x - pm.spawnX) * progress;
                    double curZ = pm.spawnZ + (pm.z - pm.spawnZ) * progress;
                    double curY = pm.groundY + SPAWN_HEIGHT * (1.0 - progress);
                    moveSphere(pm, curX, curY, curZ);
                    spawnTrail(pm.world, curX, curY, curZ, remaining);
                } else {
                    pm.impacted = true;
                    removeSphere(pm);
                    impact(pm);
                }
            } else {
                if (ticksActive <= pm.steamEndTick) {
                    if (ticksActive % 4 == 0) {
                        spawnSteam(pm.world, pm.x, pm.groundY, pm.z);
                    }
                } else {
                    toRemove.add(pm);
                }
            }
        }
        pending.removeAll(toRemove);
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        for (PendingMeteor pm : new ArrayList<>(pending)) {
            if (!pm.impacted) {
                removeSphere(pm);
            }
        }
        pending.clear();
    }

    // ─── Планирование ────────────────────────────────────────────────────────────

    private void scheduleMeteor(MinecraftServer server, ServerPlayer target, int ticksActive) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(target);

        double tx, tz;
        if (RANDOM.nextBoolean()) {
            tx = target.getX() + RANDOM.nextInt(17) - 8;
            tz = target.getZ() + RANDOM.nextInt(17) - 8;
        } else {
            double angle = RANDOM.nextDouble() * Math.PI * 2;
            double dist  = 20 + RANDOM.nextInt(21);
            tx = target.getX() + Math.cos(angle) * dist;
            tz = target.getZ() + Math.sin(angle) * dist;
        }
        int ix = (int) Math.floor(tx);
        int iz = (int) Math.floor(tz);

        // Target the actual ground (under leaves) so the meteor craters the ground — the tree/leaves it
        // fell through are cleared at impact (clearColumnAbove), so it punches straight through, not stops.
        int groundY = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ix, iz);
        if (groundY < BurmaldaCompat.minBuildY(world) + 5) return;

        int spawnHeight = SPAWN_HEIGHT;

        double spawnX = tx, spawnZ = tz;
        if (RANDOM.nextBoolean()) {
            double angle = RANDOM.nextDouble() * Math.PI * 2;
            double drift = 6 + RANDOM.nextInt(10);
            spawnX = tx + Math.cos(angle) * drift;
            spawnZ = tz + Math.sin(angle) * drift;
        }
        double spawnY = groundY + spawnHeight;

        List<Entity> entities = new ArrayList<>(SPHERE_OFFSETS.length);
        //? if >=1.20.1 {
        for (int[] off : SPHERE_OFFSETS) {
            Display.BlockDisplay de = new Display.BlockDisplay(com.mixaold.burmalda.util.BurmaldaEntities.BLOCK_DISPLAY, world);
            de.setPos(spawnX + off[0] - 0.5, spawnY + off[1] - 0.5, spawnZ + off[2] - 0.5);
            ((BlockDisplayStateInvoker) de).burmalda$setBlockState(pickBlock());
            ((DisplayTransformInvoker) de).burmalda$setViewRange(64.0f);
            world.addFreshEntity(de);
            entities.add(de);
        }
        //? } else {
        /*for (int[] off : SPHERE_OFFSETS) {
            ArmorStand stand = new ArmorStand(world, spawnX + off[0] - 0.5, spawnY + off[1] - 1.9, spawnZ + off[2] - 0.5);
            stand.setNoGravity(true);
            com.mixaold.burmalda.util.BurmaldaCompat.setInvulnerable(stand, true);
            stand.setSilent(true);
            stand.setInvisible(true);
            ((ArmorStandMarkerInvoker) stand).burmalda$setMarker(true);
            stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(pickBlock().getBlock()));
            world.addFreshEntity(stand);
            entities.add(stand);
        }
        *///? }

        pending.add(new PendingMeteor(
                ticksActive + FALL_TICKS,
                ticksActive + FALL_TICKS + STEAM_TICKS,
                tx, groundY, tz,
                spawnX, spawnZ,
                world, entities));

        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.meteorit_shtorm.incoming", "§c[☄ Meteor Storm] §fIncoming."), false);

        world.playSound(null, spawnX, spawnY, spawnZ,
                SoundEvents.WITHER_AMBIENT, SoundSource.AMBIENT, 3.0f, 0.4f);
    }

    // ─── Перемещение/удаление сферы DisplayEntity ────────────────────────────────

    private void moveSphere(PendingMeteor pm, double cx, double cy, double cz) {
        //? if >=1.20.1 {
        double yOff = -0.5;
        //? } else {
        /*double yOff = -1.9;
        *///? }
        for (int i = 0; i < pm.entities.size(); i++) {
            Entity e = pm.entities.get(i);
            if (!BurmaldaCompat.isRemoved(e)) {
                int[] off = SPHERE_OFFSETS[i];
                e.setPos(cx + off[0] - 0.5, cy + off[1] + yOff, cz + off[2] - 0.5);
            }
        }
    }

    private void removeSphere(PendingMeteor pm) {
        for (Entity e : pm.entities) {
            if (!BurmaldaCompat.isRemoved(e)) BurmaldaCompat.discard(e);
        }
    }

    // ─── Хвост во время падения ───────────────────────────────────────────────

    private void spawnTrail(ServerLevel world, double x, double y, double z, int remaining) {
        for (int seg = 0; seg < 10; seg++) {
            double ty      = y + seg * 2.5;
            int    count   = Math.max(1, 8 - seg);
            double spread  = 0.15 + seg * 0.08;

            for (ServerPlayer sp : world.players()) {
                com.mixaold.burmalda.util.BurmaldaCompat.spawnParticles(world, sp, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true,
                        x, ty, z, count, spread, 0.05, spread, 0.008);
                if (seg < 4) {
                    com.mixaold.burmalda.util.BurmaldaCompat.spawnParticles(world, sp, ParticleTypes.LARGE_SMOKE, true,
                            x, ty, z, Math.max(1, 5 - seg), spread * 0.7, 0.05, spread * 0.7, 0.0);
                }
            }
        }

        if (remaining % 5 == 0) {
            world.playSound(null, x, y, z,
                    SoundEvents.WITHER_AMBIENT, SoundSource.AMBIENT,
                    1.5f, 0.5f + RANDOM.nextFloat() * 0.3f);
        }
    }

    // ─── Удар ────────────────────────────────────────────────────────────────────

    private void impact(PendingMeteor pm) {
        ServerLevel world = pm.world;
        int ix = (int) Math.floor(pm.x);
        int iz = (int) Math.floor(pm.z);
        double cx = pm.x, cz = pm.z;
        int groundY = pm.groundY;

        if (isBuilding(world, ix, groundY, iz)) {
            punchThroughBuilding(world, ix, groundY, iz);
        } else {
            createNaturalCrater(world, ix, groundY, iz);
        }

        // Clear the tree/leaves the meteor fell through, so it punches straight to the ground
        // instead of getting "stuck" on the canopy or leaving foliage floating overhead.
        clearColumnAbove(world, ix, groundY, iz);

        BurmaldaCompat.explode(world, null, cx, groundY, cz, 3.0f, false);

        world.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                cx, groundY, cz, 3, 1.5, 1.5, 1.5, 0.0);
        world.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
                cx, groundY + 1, cz, 30, 2.0, 0.5, 2.0, 0.08);
        world.sendParticles(ParticleTypes.LARGE_SMOKE,
                cx, groundY + 1, cz, 20, 2.5, 1.0, 2.5, 0.04);

        world.playSound(null, cx, groundY, cz,
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 3.0f, 0.7f);
    }

    // ─── Умное пробивание ─────────────────────────────────────────────────────────

    /** Blow away the tree/foliage column the meteor fell through (radius 1, up to 30 blocks). */
    private void clearColumnAbove(ServerLevel world, int ix, int groundY, int iz) {
        for (int dy = 1; dy <= 30; dy++)
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = new BlockPos(ix + dx, groundY + dy, iz + dz);
                    BlockState s = world.getBlockState(p);
                    if (s.isAir()) continue;
                    if (s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS)
                            || BurmaldaCompat.isFlower(s) || s.getBlock() == Blocks.VINE)
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                }
    }

    /** True если в колонне 3×3 под точкой удара есть не-природные блоки (здание). */
    private boolean isBuilding(ServerLevel world, int ix, int groundY, int iz) {
        for (int dy = 0; dy >= -8; dy--)
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++)
                    if (!isNaturalBlock(world.getBlockState(new BlockPos(ix + dx, groundY + dy, iz + dz))))
                        return true;
        return false;
    }

    private boolean isNaturalBlock(BlockState state) {
        if (state.isAir()) return true;
        Block b = state.getBlock();
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
            || com.mixaold.burmalda.util.BurmaldaCompat.isDirtBlock(state)
            || state.is(BlockTags.SAND)
            || state.is(BlockTags.LOGS)
            || state.is(BlockTags.LEAVES)
            || com.mixaold.burmalda.util.BurmaldaCompat.isCoalOre(state)
            || com.mixaold.burmalda.util.BurmaldaCompat.isIronOre(state)
            || state.is(BlockTags.GOLD_ORES)
            || com.mixaold.burmalda.util.BurmaldaCompat.isDiamondOre(state)
            || b == Blocks.GRAVEL     || b == Blocks.CLAY
            || b == Blocks.GRASS_BLOCK || b == Blocks.SNOW_BLOCK
            || b == Blocks.ICE        || b == Blocks.PACKED_ICE || b == Blocks.BLUE_ICE
            || b == Blocks.WATER      || b == Blocks.LAVA
            || b == Blocks.SANDSTONE  || b == Blocks.RED_SANDSTONE
            || b == Blocks.NETHERRACK || b == Blocks.BASALT
            || b == com.mixaold.burmalda.util.BurmaldaCompat.calcite()    || b == com.mixaold.burmalda.util.BurmaldaCompat.tuff()
            || b == Blocks.BEDROCK    || b == com.mixaold.burmalda.util.BurmaldaCompat.mossOrGreenWool()
            || b == Blocks.TERRACOTTA || b == com.mixaold.burmalda.util.BurmaldaCompat.terracotta(net.minecraft.world.item.DyeColor.WHITE)
            || b == com.mixaold.burmalda.util.BurmaldaCompat.terracotta(net.minecraft.world.item.DyeColor.BROWN) || b == Blocks.BLACKSTONE;
    }

    /**
     * Пробивает здание насквозь: чистит шахту 3×3 вниз через все
     * искусственные блоки и воздух, останавливается только когда
     * встречает реальный грунт (камень/земля) — не воздух внутри!
     */
    private void punchThroughBuilding(ServerLevel world, int ix, int groundY, int iz) {
        int bottomY = groundY - 20; // fallback
        for (int dy = -1; dy >= -40; dy--) {
            BlockState center = world.getBlockState(new BlockPos(ix, groundY + dy, iz));

            // Нашли реальный грунт ниже здания — останавливаемся
            if (isActualGround(center) && dy <= -3) {
                bottomY = groundY + dy + 1;
                break;
            }

            // Чистим все не-природные блоки на этом уровне (воздух = пропускаем)
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = new BlockPos(ix + dx, groundY + dy, iz + dz);
                    BlockState state = world.getBlockState(p);
                    if (!state.isAir() && !isNaturalBlock(state)) {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
        }
        placeMeteoriteMass(world, ix, bottomY, iz);
    }

    /** Настоящий грунт — не воздух, не постройка. Камень, земля, песок, гравий. */
    private boolean isActualGround(BlockState state) {
        if (state.isAir()) return false;
        Block b = state.getBlock();
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
            || com.mixaold.burmalda.util.BurmaldaCompat.isDirtBlock(state)
            || b == Blocks.GRASS_BLOCK || b == Blocks.GRAVEL
            || b == Blocks.SAND       || b == Blocks.RED_SAND
            || b == Blocks.BEDROCK    || b == Blocks.CLAY;
    }

    /** Кратер в природном рельефе: чаша max 5 блоков вглубь. */
    private void createNaturalCrater(ServerLevel world, int ix, int groundY, int iz) {
        // Эллипсоид: широкий XZ (R=3.5), мелкий Y (R=2.5), только нижняя половина
        for (int dx = -4; dx <= 4; dx++)
            for (int dy = -5; dy <= 0; dy++)
                for (int dz = -4; dz <= 4; dz++) {
                    double nx = dx / 3.5, ny = dy / 2.5, nz = dz / 3.5;
                    if (nx * nx + ny * ny + nz * nz <= 1.0) {
                        BlockPos p = new BlockPos(ix + dx, groundY + dy, iz + dz);
                        if (BurmaldaCompat.isInBuildBounds(world, p))
                            world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
        placeMeteoriteMass(world, ix, groundY - 4, iz);
    }

    /** Сплющенная масса метеорита: широкая и плоская, как камень что врезался. */
    private void placeMeteoriteMass(ServerLevel world, int cx, int cy, int cz) {
        // Приплюснутый эллипсоид: R_XZ=3, R_bottom=1, R_top=2
        for (int dx = -3; dx <= 3; dx++)
            for (int dy = -1; dy <= 2; dy++)
                for (int dz = -3; dz <= 3; dz++) {
                    double rx = dx / 3.0;
                    double ry = dy < 0 ? dy / 1.2 : dy / 2.0;
                    double rz = dz / 3.0;
                    if (rx * rx + ry * ry + rz * rz <= 1.0) {
                        BlockPos p = new BlockPos(cx + dx, cy + dy, cz + dz);
                        if (BurmaldaCompat.isInBuildBounds(world, p))
                            world.setBlock(p, pickBlock(), 2);
                    }
                }
    }

    // ─── Пар после удара ─────────────────────────────────────────────────────────

    private void spawnSteam(ServerLevel world, double cx, int groundY, double cz) {
        world.sendParticles(ParticleTypes.CLOUD,
                cx + RANDOM.nextDouble() * 4 - 2,
                groundY + RANDOM.nextDouble() * 2,
                cz + RANDOM.nextDouble() * 4 - 2,
                1, 0.15, 0.05, 0.15, 0.02);
        world.sendParticles(ParticleTypes.SMOKE,
                cx + RANDOM.nextDouble() * 3 - 1.5,
                groundY + RANDOM.nextDouble() * 1.5,
                cz + RANDOM.nextDouble() * 3 - 1.5,
                1, 0.1, 0.1, 0.1, 0.0);
    }

    // ─── Блоки ───────────────────────────────────────────────────────────────────

    private BlockState pickBlock() {
        int r = RANDOM.nextInt(10);
        if (r <= 4) return com.mixaold.burmalda.util.BurmaldaCompat.terracotta(net.minecraft.world.item.DyeColor.BROWN).defaultBlockState();
        if (r <= 6) return Blocks.TERRACOTTA.defaultBlockState();
        if (r <= 8) return Blocks.BLACKSTONE.defaultBlockState();
        return Blocks.GRAVEL.defaultBlockState();
    }

    // ─── Формы ───────────────────────────────────────────────────────────────────

    /**
     * Сплющенная визуальная сфера: низ обрезан на dy=-1,
     * нижняя часть слегка сжата — метеорит выглядит как летящий камень, а не шар.
     */
    private static int[][] buildSphereOffsets() {
        List<int[]> list = new ArrayList<>();
        for (int dx = -2; dx <= 2; dx++)
            for (int dy = -1; dy <= 2; dy++)
                for (int dz = -2; dz <= 2; dz++) {
                    double fy = dy < 0 ? dy * 1.6 : dy;
                    if (dx * dx + fy * fy + dz * dz <= 4.5)
                        list.add(new int[]{dx, dy, dz});
                }
        return list.toArray(new int[0][]);
    }

}
