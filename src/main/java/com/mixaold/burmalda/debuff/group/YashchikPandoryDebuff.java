package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.monster.zombie.Zombie;
*///? } else {
import net.minecraft.world.entity.monster.Zombie;
//? }
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Pandora's Box — a big GROUP location event (~50 blocks across). A themed temple holds a LOCKED
 * treasure chest; the key is a lever hidden in one of several detailed huts scattered around the
 * site. Armoured guardians and a captain defend it, environmental traps line the way, a boss-bar
 * counts down, and the temple slowly crumbles as time runs out. Open the chest before the timer.
 */
public class YashchikPandoryDebuff extends Debuff {

    private static final int DEADLINE   = 900;  // 45 seconds
    private static final int BASE_HALF  = 5;    // temple base 11×11
    private static final int TIERS      = 5;
    private static final Random RANDOM  = new Random();

    private static YashchikPandoryDebuff ACTIVE;

    private ServerLevel world;
    private BlockPos chestPos, basePos, leverPos;
    private int cx, cy, cz;            // temple centre / ground
    private UUID hologramUuid;
    private boolean resolved, unlocked;
    private Theme theme;

    private static final class Theme {
        final Component name;
        final Block main, accent, alt, plank, log, light;
        Theme(Component name, Block main, Block accent, Block alt, Block plank, Block log, Block light) {
            this.name = name; this.main = main; this.accent = accent; this.alt = alt;
            this.plank = plank; this.log = log; this.light = light;
        }
        Component name() { return name; }
        Block main() { return main; }
        Block accent() { return accent; }
        Block alt() { return alt; }
        Block plank() { return plank; }
        Block log() { return log; }
        Block light() { return light; }
    }
    private static final Theme[] THEMES = {
        new Theme(BurmaldaCompat.tr("burmalda.chat.yashchik_pandory.theme_ancient_temple", "Ancient Temple"),   Blocks.STONE_BRICKS,     Blocks.CHISELED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.OAK_PLANKS,    Blocks.OAK_LOG,          Blocks.LANTERN),
        new Theme(BurmaldaCompat.tr("burmalda.chat.yashchik_pandory.theme_desert_pyramid", "Desert Pyramid"), Blocks.SANDSTONE,    Blocks.CHISELED_SANDSTONE,    Blocks.CUT_SANDSTONE,      Blocks.SMOOTH_SANDSTONE, Blocks.STRIPPED_OAK_LOG, Blocks.LANTERN),
        new Theme(BurmaldaCompat.tr("burmalda.chat.yashchik_pandory.theme_jungle_ruins", "Jungle Ruins"), Blocks.MOSSY_COBBLESTONE,Blocks.COBBLESTONE,           Blocks.MOSSY_STONE_BRICKS, Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_LOG,       Blocks.LANTERN),
        new Theme(BurmaldaCompat.tr("burmalda.chat.yashchik_pandory.theme_ice_altar", "Ice Altar"), Blocks.PACKED_ICE,       Blocks.BLUE_ICE,              Blocks.SNOW_BLOCK,         Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG,       Blocks.SEA_LANTERN),
    };

    public YashchikPandoryDebuff() {
        super("yashchik_pandory", "Pandora's Box",
                "Find the key, fight to the temple and open the treasure chest before time runs out",
                DebuffType.GROUP);
    }

    // ── Lifecycle ───────────────────────────────────────────────────────────
    @Override
    public void onGroupStart(MinecraftServer server) {
        resolved = false; unlocked = false;
        chestPos = basePos = leverPos = null; hologramUuid = null;
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;
        ServerPlayer anchor = players.get(RANDOM.nextInt(players.size()));
        world = com.mixaold.burmalda.util.BurmaldaCompat.world(anchor);
        ACTIVE = this;
        theme = THEMES[RANDOM.nextInt(THEMES.length)];

        // Centre the location well away from the anchor so nobody spawns inside it.
        double ang = RANDOM.nextDouble() * Math.PI * 2;
        int dist = 28 + RANDOM.nextInt(8);
        cx = (int) Math.floor(anchor.getX() + Math.cos(ang) * dist);
        cz = (int) Math.floor(anchor.getZ() + Math.sin(ang) * dist);
        cy = groundAt(cx, cz, (int) Math.floor(anchor.getY()));
        basePos = new BlockPos(cx, cy, cz);

        chestPos = buildTemple();
        fillChest();
        buildHuts();          // one hides the lever-key
        buildRuins();
        placeTraps();
        spawnGuardians(server);
        spawnHologram();

        world.playSound(null, cx, cy, cz, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 3f, 0.8f);
        BurmaldaCompat.broadcast(server, BurmaldaCompat.tr(
                "burmalda.chat.yashchik_pandory.start",
                "§e[Pandora's Box] §f%s! Find the §6key lever§f in one of the buildings, "
                + "break through to the temple and open the chest!", theme.name()), false);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (resolved || world == null || chestPos == null) return;

        // Treasure aura orbiting the chest
        if (ticksActive % 4 == 0) {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                for (int k = 0; k < 3; k++) {
                    double a = RANDOM.nextDouble() * Math.PI * 2, r = 1.4 + RANDOM.nextDouble() * 0.6;
                    com.mixaold.burmalda.util.BurmaldaCompat.spawnParticles(world, p,
                            unlocked ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SMOKE, true,
                            chestPos.getX() + 0.5 + Math.cos(a) * r, chestPos.getY() + 0.2 + RANDOM.nextDouble() * 1.8,
                            chestPos.getZ() + 0.5 + Math.sin(a) * r, 1, 0.03, 0.04, 0.03, 0.0);
                }
            }
        }

        // Timer bar above the hotbar (sent to every player)
        if (ticksActive % 4 == 0) {
            int left = Math.max(0, DEADLINE - ticksActive);
            int sec = left / 20;
            String time = (sec / 60) + ":" + String.format("%02d", sec % 60);
            String key = unlocked ? "burmalda.timer.pandora.unlocked" : "burmalda.timer.pandora.locked";
            int color = unlocked ? 0xFF22CC22 : 0xFFCC2222;
            for (ServerPlayer p : server.getPlayerList().getPlayers())
                BurmaldaNetwork.sendEventTimer(p, key, time, left / (float) DEADLINE, color);
        }

        if (!world.getBlockState(chestPos).is(Blocks.CHEST)) { succeed(server); return; }
        if (ticksActive >= DEADLINE) fail(server);
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        cleanup();
    }

    /** Global use-callback hook. Returns true to CANCEL the interaction (locked chest). */
    public static boolean handleUse(BlockPos pos, ServerPlayer player, MinecraftServer server) {
        YashchikPandoryDebuff a = ACTIVE;
        if (a == null || a.resolved || pos == null) return false;

        if (pos.equals(a.leverPos) && !a.unlocked) {
            a.unlocked = true;
            a.world.playSound(null, pos.getX(), pos.getY(), pos.getZ(),
                    SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1.4f, 0.7f);
            BurmaldaCompat.broadcast(server, BurmaldaCompat.tr(
                    "burmalda.chat.yashchik_pandory.lever_found",
                    "§a[Pandora's Box] §f%s found the key! The chest in the temple is unlocked — run!", player.getName().getString()), false);
            com.mixaold.burmalda.advancement.BurmaldaAdvancements.trigger(player, com.mixaold.burmalda.advancement.BurmaldaAdvancements.PANDORA_OPENED);
            return false;
        }
        if (pos.equals(a.chestPos)) {
            if (!a.unlocked) {
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.yashchik_pandory.locked", "§c[Pandora's Box] §fLocked. Find the §6key lever§f in one of the buildings around here."), true);
                return true; // cancel — don't open
            }
            a.succeed(server);
            return false;
        }
        return false;
    }

    /** Block-break hook. If a player smashes the treasure chest, the loot already dropped — count it as a win. */
    public static void handleBreak(BlockPos pos, ServerPlayer player, MinecraftServer server) {
        YashchikPandoryDebuff a = ACTIVE;
        if (a == null || a.resolved || pos == null) return;
        if (pos.equals(a.chestPos)) {
            com.mixaold.burmalda.advancement.BurmaldaAdvancements.trigger(player, com.mixaold.burmalda.advancement.BurmaldaAdvancements.PANDORA_OPENED);
            a.succeed(server);
        }
    }

    private void succeed(MinecraftServer server) {
        resolved = true;
        if (ACTIVE == this) ACTIVE = null;
        double bx = chestPos.getX() + 0.5, by = chestPos.getY() + 1.0, bz = chestPos.getZ() + 0.5;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            com.mixaold.burmalda.util.BurmaldaCompat.spawnParticles(world, p, ParticleTypes.TOTEM_OF_UNDYING, true, bx, by, bz, 90, 0.7, 0.9, 0.7, 0.45);
            com.mixaold.burmalda.util.BurmaldaCompat.spawnParticles(world, p, ParticleTypes.FIREWORK, true, bx, by + 0.6, bz, 60, 0.9, 0.9, 0.9, 0.18);
        }
        world.playSound(null, chestPos.getX(), chestPos.getY(), chestPos.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.5f, 1.2f);
        world.playSound(null, chestPos.getX(), chestPos.getY(), chestPos.getZ(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 2f, 1.0f);
        BurmaldaCompat.broadcast(server, BurmaldaCompat.tr("burmalda.chat.yashchik_pandory.success", "§a[Pandora's Box] §fThe chest is open! The treasure is yours."), false);
        cleanup();
        strikeThrough(server);
    }

    private void fail(MinecraftServer server) {
        resolved = true;
        if (ACTIVE == this) ACTIVE = null;
        net.minecraft.world.level.block.entity.BlockEntity beFail = world.getBlockEntity(chestPos);
        if (beFail instanceof ChestBlockEntity) ((ChestBlockEntity) beFail).clearContent();

        BlockPos s = basePos != null ? basePos : chestPos;
        for (int i = 0; i < 8; i++) {
            Zombie z = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.ZOMBIE, world);
            if (z == null) continue;
            z.setPos(s.getX() + 0.5 + (RANDOM.nextDouble() - 0.5) * 8, s.getY() + 1, s.getZ() + 0.5 + (RANDOM.nextDouble() - 0.5) * 8);
            equip(z, EquipmentSlot.HEAD, Items.DIAMOND_HELMET); equip(z, EquipmentSlot.MAINHAND, Items.DIAMOND_SWORD);
            z.setPersistenceRequired(); world.addFreshEntity(z);
        }

        // PUNISHMENT — Pandora's box: failing to seal it in time unleashes every evil onto everyone.
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 140, 0));
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,  300, 1));
            p.addEffect(new MobEffectInstance(MobEffects.POISON,    160, 1));
            p.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effSlowness(),  300, 1));
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER,    300, 0));
        }
        world.playSound(null, s.getX(), s.getY(), s.getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5f, 1.4f);
        BurmaldaCompat.broadcast(server, BurmaldaCompat.tr("burmalda.chat.yashchik_pandory.fail", "§4[Pandora's Box] §cTime's up — the reward burned away."), false);
        cleanup();
        strikeThrough(server);
    }

    private void cleanup() {
        removeHologram();
        if (ACTIVE == this) ACTIVE = null;
    }

    private void strikeThrough(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) BurmaldaNetwork.sendGroupDebuffDone(p);
    }

    // ── Build: temple ───────────────────────────────────────────────────────
    private BlockPos buildTemple() {
        Block[] stone = { theme.main(), theme.alt(), theme.accent() };
        // Foundation: fill each base column DOWN to solid ground so it never floats on slopes.
        for (int dx = -BASE_HALF; dx <= BASE_HALF; dx++)
            for (int dz = -BASE_HALF; dz <= BASE_HALF; dz++) {
                Block fb = stone[Math.floorMod(dx + dz, 3)];
                for (int dy = -1; dy >= -18; dy--) {
                    BlockPos p = new BlockPos(cx + dx, cy + dy, cz + dz);
                    BlockState bs = world.getBlockState(p);
                    if (!bs.isAir() && bs.getFluidState().isEmpty()) break; // reached real ground
                    setState(fb.defaultBlockState(), cx + dx, cy + dy, cz + dz);
                }
            }

        int apexY = cy;
        for (int t = 0; t < TIERS; t++) {
            int half = BASE_HALF - t;
            apexY = cy + t;
            for (int dx = -half; dx <= half; dx++)
                for (int dz = -half; dz <= half; dz++)
                    set(stone[Math.floorMod(dx + dz + t, 3)], cx + dx, apexY, cz + dz);
        }

        int sy = apexY + 1;
        for (int sx = -1; sx <= 1; sx += 2)
            for (int sz = -1; sz <= 1; sz += 2)
                for (int h = 0; h < 3; h++) set(theme.log(), cx + sx, sy + h, cz + sz);
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++) set(theme.plank(), cx + dx, sy + 3, cz + dz);
        set(theme.light(), cx, sy + 2, cz);
        set(Blocks.CHEST, cx, sy, cz);

        // Easter egg: a tiny hidden vault buried in the dead centre of the pyramid — dig the core to find it.
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                setState(Blocks.AIR.defaultBlockState(), cx + dx, cy + 1, cz + dz);
        set(Blocks.GLOWSTONE,  cx + 1, cy + 1, cz + 1);
        set(Blocks.GOLD_BLOCK, cx - 1, cy + 1, cz - 1);
        set(Blocks.GOLD_BLOCK, cx - 1, cy + 1, cz + 1);
        // The real reward for digging to the core: a jackpot chest of rare, genuinely useful gear.
        set(Blocks.CHEST, cx, cy + 1, cz);
        net.minecraft.world.level.block.entity.BlockEntity beSecret = world.getBlockEntity(new BlockPos(cx, cy + 1, cz));
        if (beSecret instanceof ChestBlockEntity) {
            ChestBlockEntity secret = (ChestBlockEntity) beSecret;
            ItemStack[] hoard = {
                new ItemStack(Items.ELYTRA),                    new ItemStack(Items.TOTEM_OF_UNDYING, 2),
                new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 3), new ItemStack(Items.NETHERITE_INGOT, 4),
                new ItemStack(Items.NETHER_STAR),               new ItemStack(Items.DIAMOND_BLOCK, 4),
                new ItemStack(Items.EXPERIENCE_BOTTLE, 32),     new ItemStack(Items.NETHERITE_SCRAP, 4)
            };
            for (int i = 0; i < hoard.length; i++) secret.setItem(10 + i, hoard[i]);
        }

        return new BlockPos(cx, sy, cz);
    }

    // ── Build: huts (кибитки), one hides the lever-key ────────────────────────
    private void buildHuts() {
        int huts = 4 + RANDOM.nextInt(2);            // 4-5
        int keyHut = RANDOM.nextInt(huts);
        for (int i = 0; i < huts; i++) {
            double a = (Math.PI * 2 * i / huts) + RANDOM.nextDouble() * 0.6;
            int r = 13 + RANDOM.nextInt(8);
            int hx = cx + (int) Math.round(Math.cos(a) * r);
            int hz = cz + (int) Math.round(Math.sin(a) * r);
            int hy = groundAt(hx, hz, cy);
            buildHut(hx, hy, hz, i == keyHut);
        }
    }

    private void buildHut(int hx, int hy, int hz, boolean hasLever) {
        Block wall = theme.plank(), corner = theme.log();
        // floor
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) set(theme.alt(), hx + dx, hy - 1, hz + dz);
        // walls (3 high) with corner posts, a doorway gap and window panes
        for (int h = 0; h < 3; h++)
            for (int dx = -2; dx <= 2; dx++)
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) != 2 && Math.abs(dz) != 2) continue; // interior
                    boolean post = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                    if (dz == -2 && dx == 0 && h < 2) continue;           // doorway
                    Block b = post ? corner : wall;
                    if (!post && h == 1 && ((Math.abs(dx) == 2 && dz == 0) || (Math.abs(dz) == 2 && dx == 0)))
                        b = Blocks.GLASS_PANE;                            // window
                    set(b, hx + dx, hy + h, hz + dz);
                }
        // stepped roof
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) set(wall, hx + dx, hy + 3, hz + dz);
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++) set(corner, hx + dx, hy + 4, hz + dz);
        set(theme.light(), hx - 1, hy, hz + 1); // interior lantern on the floor corner
        set(theme.light(), hx, hy + 5, hz);     // roof beacon

        if (hasLever) {
            set(theme.accent(), hx, hy, hz);                 // pedestal
            leverPos = new BlockPos(hx, hy + 1, hz);
            setState(Blocks.LEVER.defaultBlockState().setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.FLOOR), hx, hy + 1, hz);
        } else {
            set(Blocks.BARREL, hx, hy, hz);                  // a little extra loot stashed inside
            fillBarrel(hx, hy, hz);
        }
    }

    private static final Loot[] BARREL_POOL = {
        new Loot(Items.IRON_INGOT, 2, 8),   new Loot(Items.GOLD_INGOT, 1, 6),   new Loot(Items.COAL, 4, 16),
        new Loot(Items.BREAD, 2, 6),        new Loot(Items.COOKED_BEEF, 2, 8),  new Loot(Items.ARROW, 8, 24),
        new Loot(Items.REDSTONE, 4, 16),    new Loot(Items.LAPIS_LAZULI, 4, 12),new Loot(Items.EXPERIENCE_BOTTLE, 2, 8),
        new Loot(Items.IRON_PICKAXE, 1, 1), new Loot(Items.GOLDEN_APPLE, 1, 2), new Loot(Items.ENDER_PEARL, 1, 3),
        new Loot(Items.EMERALD, 1, 4),      new Loot(Items.TORCH, 8, 16),       new Loot(Items.STRING, 2, 6)
    };

    private void fillBarrel(int hx, int hy, int hz) {
        net.minecraft.world.level.block.entity.BlockEntity beBarrel = world.getBlockEntity(new BlockPos(hx, hy, hz));
        if (!(beBarrel instanceof BarrelBlockEntity)) return;
        BarrelBlockEntity barrel = (BarrelBlockEntity) beBarrel;
        List<Loot> picks = new ArrayList<>(Arrays.asList(BARREL_POOL));
        Collections.shuffle(picks, RANDOM);
        int n = 2 + RANDOM.nextInt(3); // 2-4 items
        for (int i = 0; i < n && i < picks.size(); i++) {
            Loot l = picks.get(i);
            int c = l.min() + (l.max() > l.min() ? RANDOM.nextInt(l.max() - l.min() + 1) : 0);
            barrel.setItem(RANDOM.nextInt(barrel.getContainerSize()), new ItemStack(l.item(), c));
        }
    }

    // ── Build: ruins + traps ──────────────────────────────────────────────────
    private void buildRuins() {
        Block[] rubble = { theme.main(), theme.alt(), theme.accent(), Blocks.COBBLESTONE, Blocks.ANDESITE };
        int features = 9 + RANDOM.nextInt(5);
        for (int f = 0; f < features; f++) {
            double a = RANDOM.nextDouble() * Math.PI * 2;
            int r = (BASE_HALF + 3) + RANDOM.nextInt(16);
            int x = cx + (int) Math.round(Math.cos(a) * r), z = cz + (int) Math.round(Math.sin(a) * r);
            int gy = groundAt(x, z, cy);
            switch (RANDOM.nextInt(3)) {
                case 0: { int h = 1 + RANDOM.nextInt(4); for (int y = 0; y < h; y++) set(rubble[RANDOM.nextInt(rubble.length)], x, gy + y, z); break; }
                case 1: { int n = 3 + RANDOM.nextInt(4); for (int k = 0; k < n; k++) set(rubble[RANDOM.nextInt(rubble.length)], x + RANDOM.nextInt(3) - 1, gy, z + RANDOM.nextInt(3) - 1); break; }
                default: { int len = 3 + RANDOM.nextInt(4); boolean ax = RANDOM.nextBoolean(); for (int k = 0; k < len; k++) set(rubble[RANDOM.nextInt(rubble.length)], x + (ax ? k : 0), gy, z + (ax ? 0 : k)); break; }
            }
        }
    }

    /** Environmental hazards on the way to the temple — fire, cobwebs, magma. No TNT. */
    private void placeTraps() {
        for (int i = 0; i < 10; i++) {
            double a = RANDOM.nextDouble() * Math.PI * 2;
            int r = 2 + RANDOM.nextInt(BASE_HALF + 4);
            int x = cx + (int) Math.round(Math.cos(a) * r), z = cz + (int) Math.round(Math.sin(a) * r);
            int gy = groundAt(x, z, cy);
            int hr = RANDOM.nextInt(3);
            Block hazard = hr == 0 ? Blocks.FIRE : (hr == 1 ? Blocks.COBWEB : Blocks.MAGMA_BLOCK);
            if (hazard == Blocks.MAGMA_BLOCK) set(hazard, x, gy - 1, z);
            else if (world.isEmptyBlock(new BlockPos(x, gy, z))) set(hazard, x, gy, z);
        }
    }

    // ── Guardians ──────────────────────────────────────────────────────────────
    private void spawnGuardians(MinecraftServer server) {
        // Captain on the apex
        Zombie cap = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.ZOMBIE, world);
        if (cap != null) {
            cap.setPos(cx + 0.5, chestPos.getY(), cz + 2.5);
            equip(cap, EquipmentSlot.HEAD, Items.NETHERITE_HELMET);
            equip(cap, EquipmentSlot.CHEST, Items.NETHERITE_CHESTPLATE);
            equip(cap, EquipmentSlot.MAINHAND, Items.NETHERITE_SWORD);
            cap.setCustomName(BurmaldaCompat.tr("burmalda.yashchik_pandory.guard_name", "§4§lBox Guardian"));
            cap.setCustomNameVisible(true);
            cap.setPersistenceRequired();
            world.addFreshEntity(cap);
        }
        // Grunts around the base
        for (int i = 0; i < 5; i++) {
            boolean archer = RANDOM.nextBoolean();
            Mob m = archer
                    ? com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.SKELETON, world)
                    : com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.ZOMBIE, world);
            if (m == null) continue;
            double a = RANDOM.nextDouble() * Math.PI * 2;
            int r = BASE_HALF + 1 + RANDOM.nextInt(3);
            m.setPos(cx + Math.cos(a) * r, cy + 1, cz + Math.sin(a) * r);
            equip(m, EquipmentSlot.HEAD, Items.IRON_HELMET);
            equip(m, EquipmentSlot.CHEST, Items.IRON_CHESTPLATE);
            equip(m, EquipmentSlot.MAINHAND, archer ? Items.BOW : Items.IRON_SWORD);
            m.setPersistenceRequired();
            world.addFreshEntity(m);
        }
    }

    // ── Loot + helpers ─────────────────────────────────────────────────────────
    private static final class Loot {
        final net.minecraft.world.item.Item item;
        final int min, max;
        Loot(net.minecraft.world.item.Item item, int min, int max) { this.item = item; this.min = min; this.max = max; }
        net.minecraft.world.item.Item item() { return item; }
        int min() { return min; }
        int max() { return max; }
    }
    private static final Loot[] LOOT_POOL = {
        new Loot(Items.DIAMOND, 2, 8),            new Loot(Items.NETHERITE_INGOT, 1, 2),
        new Loot(Items.NETHERITE_SCRAP, 1, 3),    new Loot(Items.IRON_INGOT, 8, 32),
        new Loot(Items.GOLD_INGOT, 6, 24),        new Loot(Items.EMERALD, 4, 16),
        new Loot(Items.DIAMOND_PICKAXE, 1, 1),    new Loot(Items.DIAMOND_SWORD, 1, 1),
        new Loot(Items.DIAMOND_AXE, 1, 1),        new Loot(Items.SHIELD, 1, 1),
        new Loot(Items.CROSSBOW, 1, 1),           new Loot(Items.ENCHANTED_GOLDEN_APPLE, 1, 2),
        new Loot(Items.GOLDEN_APPLE, 2, 5),       new Loot(Items.TOTEM_OF_UNDYING, 1, 1),
        new Loot(Items.GOLDEN_CARROT, 8, 16),     new Loot(Items.COOKED_BEEF, 12, 32),
        new Loot(Items.EXPERIENCE_BOTTLE, 16, 48),new Loot(Items.ENDER_PEARL, 2, 8),
        new Loot(Items.OBSIDIAN, 4, 12),          new Loot(Items.TNT, 2, 6),
        new Loot(Items.FIREWORK_ROCKET, 8, 16),   new Loot(Items.ARROW, 16, 48),
        new Loot(Items.NAME_TAG, 1, 1),           new Loot(Items.SADDLE, 1, 1),
        new Loot(Items.IRON_BLOCK, 2, 6),         new Loot(Items.GOLD_BLOCK, 1, 4),
        new Loot(Items.DIAMOND_BLOCK, 1, 2),      new Loot(Items.ELYTRA, 1, 1),
        new Loot(Items.NETHER_STAR, 1, 1)
    };

    private void fillChest() {
        net.minecraft.world.level.block.entity.BlockEntity beChest = world.getBlockEntity(chestPos);
        if (!(beChest instanceof ChestBlockEntity)) return;
        ChestBlockEntity chest = (ChestBlockEntity) beChest;
        List<Loot> picks = new ArrayList<>(Arrays.asList(LOOT_POOL));
        Collections.shuffle(picks, RANDOM);
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < chest.getContainerSize(); i++) slots.add(i);
        Collections.shuffle(slots, RANDOM);
        int count = 18 + RANDOM.nextInt(8); // 18-25 scattered stacks
        for (int i = 0; i < count && i < picks.size() && i < slots.size(); i++) {
            Loot l = picks.get(i);
            int n = l.min() + (l.max() > l.min() ? RANDOM.nextInt(l.max() - l.min() + 1) : 0);
            chest.setItem(slots.get(i), new ItemStack(l.item(), n));
        }
    }

    private void spawnHologram() {
        ArmorStand holo = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.ARMOR_STAND, world);
        if (holo == null) return;
        holo.setPos(chestPos.getX() + 0.5, chestPos.getY() + 0.7, chestPos.getZ() + 0.5);
        ((com.mixaold.burmalda.mixin.ArmorStandMarkerInvoker) holo).burmalda$setMarker(true);
        holo.setInvisible(true); holo.setNoGravity(true); com.mixaold.burmalda.util.BurmaldaCompat.setInvulnerable(holo, true); holo.setSilent(true);
        holo.setCustomName(BurmaldaCompat.tr("burmalda.yashchik_pandory.holo_name", "§e§lPandora's Box"));
        holo.setCustomNameVisible(true);
        world.addFreshEntity(holo);
        hologramUuid = holo.getUUID();
    }

    private void removeHologram() {
        if (world != null && hologramUuid != null) {
            Entity e = world.getEntity(hologramUuid);
            if (e != null) BurmaldaCompat.discard(e);
            hologramUuid = null;
        }
    }

    private void equip(Mob m, EquipmentSlot slot, net.minecraft.world.item.Item item) {
        m.setItemSlot(slot, new ItemStack(item));
        m.setDropChance(slot, 0f);
    }

    private int groundAt(int x, int z, int fallback) {
        int gy = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        return (gy < 5 || gy > 250) ? fallback : gy;
    }

    private void set(Block b, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        if (BurmaldaCompat.isInBuildBounds(world, p)) world.setBlock(p, b.defaultBlockState(), 2);
    }

    private void setState(BlockState s, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        if (BurmaldaCompat.isInBuildBounds(world, p)) world.setBlock(p, s, 2);
    }
}
