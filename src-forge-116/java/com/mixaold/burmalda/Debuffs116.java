package com.mixaold.burmalda;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.item.TNTEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.play.server.SEntityVelocityPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Explosion;
import net.minecraft.world.server.ServerWorld;

import java.util.*;

public final class Debuffs116 {
    private static final Random R = new Random();

    public static void giveOrDrop(ServerPlayerEntity p, ItemStack st) {
        if (!p.inventory.add(st)) {
            p.getLevel().addFreshEntity(new ItemEntity(p.getLevel(), p.getX(), p.getY() + 0.5, p.getZ(), st.copy()));
        }
    }
    public static void pushVel(ServerPlayerEntity p, double vx, double vy, double vz) {
        p.push(vx, vy, vz);
        p.hurtMarked = true;
        p.connection.send(new SEntityVelocityPacket(p));
    }

    public static void registerAll(List<Debuff116> solo, List<Debuff116> group) {
        // 46 Solo
        solo.add(new Obshchaga());
        solo.add(simple("kvantovy_ryukzak", "Quantum Backpack", "Inventory is locked"));
        solo.add(new Antigrav());
        solo.add(new PyanyPilot());
        solo.add(new ShakyHands());
        solo.add(new Magnet());
        solo.add(new Klepto());
        solo.add(new EchoDmg());
        solo.add(new Remontnik());
        solo.add(simple("zerkalnyy_mir", "Mirror World", "Controls are inverted"));
        solo.add(simple("slepoe_doverie", "Blind Trust", "Hotbar is hidden"));
        solo.add(new Bomba());
        solo.add(new Feromon());
        solo.add(new Radioaktivny());
        solo.add(new Telefonist());
        solo.add(simple("obratnaya_zhizn", "Reverse Life", "Health bar is hidden"));
        solo.add(simple("tryapichnaya_kukla", "Ragdoll", "Hits fling you across the room"));
        solo.add(new KotShrodingera());
        solo.add(new HotPotato());
        solo.add(new Motyga());
        solo.add(new Lunatik());
        solo.add(new Dublyor());
        solo.add(new Telekinez());
        solo.add(new ObratnyGolod());
        solo.add(new ShahedAndMeteor116.Shakhed116());
        solo.add(new BlackHole());
        solo.add(new FieryTemper());
        solo.add(new DezhaVu());
        solo.add(new Kollektory());
        solo.add(simple("chuzhie_ruki", "Someone Else's Hands", "Hands feel strange"));
        solo.add(new PlakhayaPamyat());
        solo.add(new Nablyudatel());
        solo.add(new TyotaValya());
        solo.add(simple("net", "NO.", "Jumping is disabled"));
        solo.add(potionSolo("filosof", "Philosopher", "Deep thought slows you down", Effects.MOVEMENT_SLOWDOWN, 0));
        solo.add(new KorpPismo());
        solo.add(potionSolo("ne_glavnyy_geroy", "Not The Main Character", "Weakness and mining fatigue", Effects.WEAKNESS, 0));
        solo.add(new KolesoUdachi());
        solo.add(new SosedSverkhu());
        solo.add(new Tekhpodderzhka());
        solo.add(new PlanovyeRaboty());
        solo.add(new Sobesedovanie());
        solo.add(new EffektDomino());
        solo.add(new Razlomy());
        solo.add(new Slaviki());
        solo.add(new Dopros());

        // 23 Group
        group.add(new GromIzMolniy());
        group.add(new SlepoyAuktion());
        group.add(new DozhdSviney());
        group.add(new NochStrakha());
        group.add(new Kontsert());
        group.add(new Zoopark());
        group.add(new LotereaSmerti());
        group.add(new Konfetti());
        group.add(new KollektivnySon());
        group.add(potionGroup("magazin_zakryt", "Shop Closed", "Mining fatigue for everyone", Effects.DIG_SLOWDOWN, 1));
        group.add(potionGroup("epidemiya", "Epidemic", "Nausea spreads to all", Effects.CONFUSION, 0));
        group.add(simpleGroup("inversiya_khoda", "Reverse Gear", "Inverted controls for all"));
        group.add(potionGroup("korporativ", "Office Party", "Speed boost party", Effects.MOVEMENT_SPEED, 1));
        group.add(potionGroup("chernaya_pyatnitsa", "Black Friday", "Frenzied speed", Effects.MOVEMENT_SPEED, 2));
        group.add(new GravStorm());
        group.add(new MassRes());
        group.add(new Apokalipsis());
        group.add(new TeleportRuletka());
        group.add(new NulevayaGrav());
        group.add(new ShahedAndMeteor116.Meteoroitny116());
        group.add(new VoennayaChast());
        group.add(new DevApocalypse());
        group.add(new YashchikPandory());
    }

    private static Debuff116 simple(String id, String n, String d) { return new Debuff116(id, n, d, false) {}; }
    private static Debuff116 simpleGroup(String id, String n, String d) { return new Debuff116(id, n, d, true) {}; }
    private static Debuff116 potionSolo(String id, String n, String d, net.minecraft.potion.Effect ef, int amp) {
        return new Debuff116(id, n, d, false) {
            @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t % 40 == 0) p.addEffect(new EffectInstance(ef, 80, amp, false, false)); }
        };
    }
    private static Debuff116 potionGroup(String id, String n, String d, net.minecraft.potion.Effect ef, int amp) {
        return new Debuff116(id, n, d, true) {
            @Override public void onGroupTick(MinecraftServer s, int t) { if (t % 40 == 0) for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) p.addEffect(new EffectInstance(ef, 80, amp, false, false)); }
        };
    }

    private static final class Obshchaga extends Debuff116 {
        Obshchaga() { super("obshchaga", "Dormitory", "Shared hotbar chaos", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t % 60 != 0) return;
            List<ServerPlayerEntity> ps = p.getServer().getPlayerList().getPlayers();
            if (ps.size() < 2) return;
            ServerPlayerEntity o = ps.get((ps.indexOf(p) + 1) % ps.size());
            int s = R.nextInt(9);
            ItemStack a = p.inventory.getItem(s).copy();
            p.inventory.setItem(s, o.inventory.getItem(s).copy());
            o.inventory.setItem(s, a);
        }
    }
    private static final class Antigrav extends Debuff116 {
        Antigrav() { super("antigravitatsiya", "Antigravity", "Launches you skyward", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t > 0 && t % 120 == 0) { pushVel(p, 0, 1.3, 0); p.addEffect(new EffectInstance(Effects.LEVITATION, 30, 1, false, false)); } }
    }
    private static final class PyanyPilot extends Debuff116 {
        PyanyPilot() { super("pyany_pilot", "Drunk Pilot", "Nausea and sideways nudges", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t % 40 == 0) p.addEffect(new EffectInstance(Effects.CONFUSION, 100, 0, false, false));
            if (t % 30 == 0) pushVel(p, (R.nextDouble()-0.5)*0.5, 0, (R.nextDouble()-0.5)*0.5);
        }
    }
    private static final class ShakyHands extends Debuff116 {
        ShakyHands() { super("drozhaschie_ruki", "Shaky Hands", "Drops held items", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t > 0 && t % 80 == 0 && !p.getMainHandItem().isEmpty()) {
                ItemStack st = p.getMainHandItem().split(1);
                p.getLevel().addFreshEntity(new ItemEntity(p.getLevel(), p.getX(), p.getY()+0.5, p.getZ(), st));
            }
        }
    }
    private static final class Magnet extends Debuff116 {
        Magnet() { super("pritiyazhenie", "Magnetic Pull", "Pulls nearby mobs and items", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t % 5 != 0) return;
            for (Entity e : p.getLevel().getEntities(p, p.getBoundingBox().inflate(14))) {
                if (e instanceof LivingEntity || e instanceof ItemEntity) {
                    double dx = p.getX()-e.getX(), dy = p.getY()-e.getY(), dz = p.getZ()-e.getZ();
                    double d = Math.max(1, Math.sqrt(dx*dx+dy*dy+dz*dz));
                    e.push(dx/d*0.14, dy/d*0.08, dz/d*0.14);
                }
            }
        }
    }
    private static final class Klepto extends Debuff116 {
        Klepto() { super("kleptoman", "Kleptomaniac", "Steals from nearby players", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t % 100 != 0) return;
            for (ServerPlayerEntity o : p.getServer().getPlayerList().getPlayers()) {
                if (o != p && o.distanceToSqr(p) < 64) {
                    for (int s = 0; s < 9; s++) if (!o.inventory.getItem(s).isEmpty()) { giveOrDrop(p, o.inventory.getItem(s).split(1)); break; }
                }
            }
        }
    }
    private static final class EchoDmg extends Debuff116 {
        private final Map<UUID, Integer> ticks = new HashMap<>();
        private final Map<UUID, Float> amt = new HashMap<>();
        EchoDmg() { super("ekho_urona", "Damage Echo", "Damage echoes 3s later", false); }
        @Override public void onDamageTaken(ServerPlayerEntity p, float a) { if (a > 0.5f && !ticks.containsKey(p.getUUID())) { ticks.put(p.getUUID(), 60); amt.put(p.getUUID(), Math.min(a*0.5f, 4f)); } }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            Integer r = ticks.get(p.getUUID());
            if (r != null) { if (r <= 1) { ticks.remove(p.getUUID()); Float a = amt.remove(p.getUUID()); if (a != null) p.hurt(DamageSource.MAGIC, a); } else ticks.put(p.getUUID(), r-1); }
        }
    }
    private static final class Remontnik extends Debuff116 {
        Remontnik() { super("remontnik", "Handyman", "Broken blocks regenerate as cobblestone", false); }
        @Override public void onBlockBreak(ServerPlayerEntity p, BlockPos pos, BlockState st) { if (R.nextInt(3) == 0) p.getLevel().setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 2); }
    }
    private static final class Bomba extends Debuff116 {
        private final Map<UUID, double[]> lp = new HashMap<>();
        private final Map<UUID, Integer> st = new HashMap<>();
        Bomba() { super("bomba", "Ticking Bomb", "Stand still and explode", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t % 10 != 0) return;
            double[] prev = lp.put(p.getUUID(), new double[]{p.getX(), p.getZ()});
            if (prev != null && Math.hypot(p.getX()-prev[0], p.getZ()-prev[1]) < 0.15) {
                int c = st.getOrDefault(p.getUUID(), 0) + 1;
                if (c >= 6) { st.put(p.getUUID(), 0); p.getLevel().explode(p, p.getX(), p.getY(), p.getZ(), 2f, Explosion.Mode.NONE); }
                else st.put(p.getUUID(), c);
            } else st.put(p.getUUID(), 0);
        }
    }
    private static final class Feromon extends Debuff116 {
        Feromon() { super("feromon", "Pheromone", "Hostile mobs swarm you", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t % 20 == 0) for (MonsterEntity m : p.getLevel().getEntitiesOfClass(MonsterEntity.class, p.getBoundingBox().inflate(28))) m.setTarget(p); }
    }
    private static final class Radioaktivny extends Debuff116 {
        Radioaktivny() { super("radioaktivny", "Radioactive", "Glow and poison nearby entities", false); }
        @Override public void onStart(ServerPlayerEntity p) { p.setGlowing(true); }
        @Override public void onEnd(ServerPlayerEntity p) { p.setGlowing(false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t % 20 == 0) for (LivingEntity e : p.getLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(5))) if (e != p) e.addEffect(new EffectInstance(Effects.POISON, 60, 0)); }
    }
    private static final class Telefonist extends Debuff116 {
        Telefonist() { super("telefonist", "Operator", "Broadcasts coordinates", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t > 0 && t % 300 == 0) BurmaldaMod116.broadcast(p.getServer(), new StringTextComponent("\u00a7e[Operator] \u00a7f" + p.getName().getString() + " at " + (int)p.getX() + " " + (int)p.getY() + " " + (int)p.getZ())); }
    }
    private static final class KotShrodingera extends Debuff116 {
        KotShrodingera() { super("kot_shrodingera", "Schrodinger's Cat", "Hidden health; random heals/jolts", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t > 0 && t % 160 == 0) { if (R.nextBoolean()) p.heal(2f); else p.hurt(DamageSource.MAGIC, 1.5f); } }
    }
    private static final class HotPotato extends Debuff116 {
        HotPotato() { super("goryachaya_kartoshka", "Hot Potato", "Hot potato burns in hand", false); }
        @Override public void onStart(ServerPlayerEntity p) { ItemStack s = new ItemStack(Items.BAKED_POTATO); s.setHoverName(new StringTextComponent("\u00a7c\u00a7lHOT POTATO")); giveOrDrop(p, s); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t % 40 == 0 && p.getMainHandItem().getItem() == Items.BAKED_POTATO) p.setSecondsOnFire(2); }
    }
    private static final class Motyga extends Debuff116 {
        Motyga() { super("motyga_sudby", "Hoe of Destiny", "Grants a Netherite Hoe of Destiny", false); }
        @Override public void onStart(ServerPlayerEntity p) { ItemStack s = new ItemStack(Items.NETHERITE_HOE); s.setHoverName(new StringTextComponent("\u00a7dHoe of Destiny")); giveOrDrop(p, s); }
    }
    private static final class Lunatik extends Debuff116 {
        Lunatik() { super("lunatik", "Sleepwalker", "Sleepwalks forward", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t % 60 == 0) { double r = Math.toRadians(p.yRot); pushVel(p, -Math.sin(r)*0.45, 0.08, Math.cos(r)*0.45); } }
    }
    private static final class Dublyor extends Debuff116 {
        private final List<ZombieEntity> cs = new ArrayList<>();
        Dublyor() { super("dublyor", "Doppelganger", "Armored zombie clone", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t > 0 && t % 400 == 0) {
                ZombieEntity z = EntityType.ZOMBIE.create(p.getLevel());
                if (z != null) { z.setPos(p.getX()+3, p.getY(), p.getZ()+3); z.setCustomName(new StringTextComponent("\u00a7c"+p.getName().getString()+" (CLONE)")); z.setCustomNameVisible(true); z.setGlowing(true); p.getLevel().addFreshEntity(z); cs.add(z); }
            }
        }
        @Override public void onEnd(ServerPlayerEntity p) { for (ZombieEntity z : cs) if (!z.removed) z.remove(); cs.clear(); }
    }
    private static final class Telekinez extends Debuff116 {
        Telekinez() { super("telekinez", "Telekinesis", "Flings nearby mobs", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t % 30 == 0) for (LivingEntity e : p.getLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(8))) if (e != p) e.push(0, 0.55, 0); }
    }
    private static final class ObratnyGolod extends Debuff116 {
        ObratnyGolod() { super("obratny_golod", "Reverse Hunger", "Sprinting drains hunger", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t % 25 == 0 && p.isSprinting()) p.causeFoodExhaustion(2.5f); }
    }
    private static final class BlackHole extends Debuff116 {
        BlackHole() { super("chernaya_dyra", "Black Hole", "Gravity vortex pulls nearby entities", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t % 6 != 0) return;
            ServerWorld w = p.getLevel();
            double hx = p.getX()+5, hy = p.getY()+2, hz = p.getZ();
            w.sendParticles(ParticleTypes.PORTAL, hx, hy, hz, 16, 0.5, 0.5, 0.5, 0.2);
            for (Entity e : w.getEntitiesOfClass(Entity.class, new net.minecraft.util.math.AxisAlignedBB(hx-10,hy-10,hz-10,hx+10,hy+10,hz+10))) {
                double dx = hx-e.getX(), dy = hy-e.getY(), dz = hz-e.getZ(), d = Math.max(1, Math.sqrt(dx*dx+dy*dy+dz*dz));
                e.push(dx/d*0.16, dy/d*0.12, dz/d*0.16);
                if (e instanceof ServerPlayerEntity) ((ServerPlayerEntity)e).connection.send(new SEntityVelocityPacket(e));
            }
        }
    }
    private static final class FieryTemper extends Debuff116 {
        FieryTemper() { super("vspylchivyy_borov", "Fiery Temper", "Ignites ground beneath feet", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t % 45 == 0 && p.getLevel().isEmptyBlock(p.blockPosition())) p.getLevel().setBlock(p.blockPosition(), Blocks.FIRE.defaultBlockState(), 2); }
    }
    private static final class DezhaVu extends Debuff116 {
        private final Map<UUID, double[]> sn = new HashMap<>();
        DezhaVu() { super("dezha_vu", "Deja Vu", "Rewinds position every 12s", false); }
        @Override public void onStart(ServerPlayerEntity p) { sn.put(p.getUUID(), new double[]{p.getX(), p.getY(), p.getZ()}); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t > 0 && t % 240 == 0) { double[] pr = sn.put(p.getUUID(), new double[]{p.getX(), p.getY(), p.getZ()}); if (pr != null) p.teleportTo(p.getLevel(), pr[0], pr[1], pr[2], p.yRot, p.xRot); } }
    }
    private static final class Kollektory extends Debuff116 {
        private final List<SkeletonEntity> ms = new ArrayList<>();
        Kollektory() { super("kollektory", "Debt Collectors", "Armored skeletons chase you", false); }
        @Override public void onStart(ServerPlayerEntity p) {
            for (int i = 0; i < 3; i++) {
                SkeletonEntity s = EntityType.SKELETON.create(p.getLevel());
                if (s != null) { s.setPos(p.getX()+(R.nextDouble()-0.5)*10, p.getY(), p.getZ()+(R.nextDouble()-0.5)*10); s.setItemSlot(EquipmentSlotType.HEAD, new ItemStack(Items.NETHERITE_HELMET)); s.setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(Items.BOW)); s.setTarget(p); p.getLevel().addFreshEntity(s); ms.add(s); }
            }
        }
        @Override public void onEnd(ServerPlayerEntity p) { for (SkeletonEntity s : ms) if (!s.removed) s.remove(); ms.clear(); }
    }
    private static final class PlakhayaPamyat extends Debuff116 {
        PlakhayaPamyat() { super("plakhaya_pamyat", "Bad Memory", "Shuffles hotbar slots", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t > 0 && t % 120 == 0) { int a = R.nextInt(9), b = R.nextInt(9); ItemStack sa = p.inventory.getItem(a).copy(); p.inventory.setItem(a, p.inventory.getItem(b).copy()); p.inventory.setItem(b, sa); } }
    }
    private static final class Nablyudatel extends Debuff116 {
        Nablyudatel() { super("nablyudatel", "The Watcher", "Eerie stares in the dark", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t > 0 && t % 180 == 0) p.getLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENDERMAN_STARE, SoundCategory.HOSTILE, 0.9f, 0.8f); }
    }
    private static final class TyotaValya extends Debuff116 {
        TyotaValya() { super("tyota_valya", "Aunt Valya", "Feeds you bread", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t > 0 && t % 200 == 0) giveOrDrop(p, new ItemStack(Items.BREAD, 2)); }
    }
    private static final class KorpPismo extends Debuff116 {
        KorpPismo() { super("korp_pismo", "Corporate Email", "HR memos in chat", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) { if (t > 0 && t % 240 == 0) BurmaldaMod116.broadcast(p.getServer(), new StringTextComponent("\u00a77[HR Memo] \u00a7fPer my last email, " + p.getName().getString() + " is overdue.")); }
    }
    public static final class KolesoUdachi extends Debuff116 {
        private static final Map<UUID, String[]> GRPS = new HashMap<>();
        KolesoUdachi() { super("koleso_udachi", "Wheel of Fortune", "Spin the casino wheel!", false); }
        @Override public void onStart(ServerPlayerEntity p) {
            Debuff116 g1 = DebuffManager116.randomGroup(), g2 = DebuffManager116.randomGroup();
            GRPS.put(p.getUUID(), new String[]{g1.id, g2.id});
            BurmaldaNetwork116.sendCasinoOpen(p, g1.id, g1.name, g2.id, g2.name);
        }
        public static void onSpin(ServerPlayerEntity p) {
            int sec = R.nextInt(7);
            BurmaldaNetwork116.sendCasinoResult(p, sec);
            if (sec == 2) {
                p.setItemSlot(EquipmentSlotType.HEAD, new ItemStack(Items.NETHERITE_HELMET));
                p.setItemSlot(EquipmentSlotType.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
                p.setItemSlot(EquipmentSlotType.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
                p.setItemSlot(EquipmentSlotType.FEET, new ItemStack(Items.NETHERITE_BOOTS));
                giveOrDrop(p, new ItemStack(Items.NETHERITE_SWORD));
                giveOrDrop(p, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 16));
            } else if (sec == 3) {
                for (ServerPlayerEntity o : p.getServer().getPlayerList().getPlayers()) o.kill();
            } else if (sec == 4 || sec == 5) {
                String[] gs = GRPS.get(p.getUUID());
                if (gs != null) { Debuff116 g = DebuffManager116.getGroupById(gs[sec == 4 ? 0 : 1]); if (g != null) DebuffManager116.forceGroup(p.getServer(), g); }
            } else if (sec == 6) p.kill();
        }
    }
    private static final class SosedSverkhu extends Debuff116 {
        SosedSverkhu() { super("sosed_sverhu", "Upstairs Neighbor", "Drops gravel, sand, and anvils", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t == 0 || t % 120 != 0) return;
            ServerWorld w = p.getLevel();
            int a = R.nextInt(3);
            BlockState bs = a == 0 ? Blocks.GRAVEL.defaultBlockState() : (a == 1 ? Blocks.SAND.defaultBlockState() : Blocks.ANVIL.defaultBlockState());
            w.addFreshEntity(new FallingBlockEntity(w, p.getX(), p.getY() + 7, p.getZ(), bs));
        }
    }
    private static final class Tekhpodderzhka extends Debuff116 {
        private final Map<UUID, VillagerEntity> sp = new HashMap<>();
        Tekhpodderzhka() { super("tekhpodderzhka", "Tech Support", "Unhelpful specialist follows you", false); }
        @Override public void onStart(ServerPlayerEntity p) { VillagerEntity v = EntityType.VILLAGER.create(p.getLevel()); if (v != null) { v.setPos(p.getX()+1.5, p.getY(), p.getZ()+1.5); v.setCustomName(new StringTextComponent("\u00a7b[TECH SPEC]")); v.setCustomNameVisible(true); p.getLevel().addFreshEntity(v); sp.put(p.getUUID(), v); } }
        @Override public void onEnd(ServerPlayerEntity p) { VillagerEntity v = sp.remove(p.getUUID()); if (v != null && !v.removed) v.remove(); }
    }
    private static final class PlanovyeRaboty extends Debuff116 {
        PlanovyeRaboty() { super("planovye_raboty", "Scheduled Roadworks", "Roadwork zone with lanterns & blackstone", false); }
        @Override public void onStart(ServerPlayerEntity p) {
            BlockPos c = p.blockPosition();
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                BlockPos bp = c.offset(dx, -1, dz);
                if (p.getLevel().getBlockState(bp).getBlock() != Blocks.BEDROCK) p.getLevel().setBlock(bp, Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);
            }
            p.getLevel().setBlock(c.offset(3, 2, 0), Blocks.LANTERN.defaultBlockState(), 2);
        }
    }
    private static final class Sobesedovanie extends Debuff116 {
        Sobesedovanie() { super("sobesedovanie", "Job Interview", "HR quizzes you in chat", false); }
        @Override public void onStart(ServerPlayerEntity p) { p.displayClientMessage(new StringTextComponent("\u00a7e[HR] \u00a7fWelcome to your interview!"), false); }
    }
    private static final class EffektDomino extends Debuff116 {
        EffektDomino() { super("effekt_domino", "Domino Effect", "Chain block breaking", false); }
        @Override public void onBlockBreak(ServerPlayerEntity p, BlockPos pos, BlockState st) {
            for (BlockPos n : new BlockPos[]{pos.north(), pos.south(), pos.east(), pos.west()}) {
                if (p.getLevel().getBlockState(n).getBlock() == st.getBlock() && st.getBlock() != Blocks.BEDROCK) p.getLevel().destroyBlock(n, true);
            }
        }
    }
    private static final class Razlomy extends Debuff116 {
        Razlomy() { super("razlomy", "Tectonic Rifts", "Cracks open nearby", false); }
        @Override public void onPlayerTick(ServerPlayerEntity p, int t) {
            if (t > 0 && t % 180 == 0) {
                BlockPos c = p.blockPosition().offset(R.nextInt(9)-4, -1, R.nextInt(9)-4);
                for (int dy = 0; dy >= -3; dy--) { BlockPos bp = c.above(dy); if (bp.getY() > 2 && p.getLevel().getBlockState(bp).getBlock() != Blocks.BEDROCK) p.getLevel().setBlock(bp, Blocks.AIR.defaultBlockState(), 2); }
            }
        }
    }
    private static final class Slaviki extends Debuff116 {
        private final List<IronGolemEntity> gs = new ArrayList<>();
        Slaviki() { super("slaviki", "Bodyguards", "Iron golems guard you", false); }
        @Override public void onStart(ServerPlayerEntity p) {
            for (int i = 0; i < 2; i++) { IronGolemEntity g = EntityType.IRON_GOLEM.create(p.getLevel()); if (g != null) { g.setPos(p.getX()+(i==0?2:-2), p.getY(), p.getZ()); p.getLevel().addFreshEntity(g); gs.add(g); } }
        }
        @Override public void onEnd(ServerPlayerEntity p) { for (IronGolemEntity g : gs) if (!g.removed) g.remove(); gs.clear(); }
    }
    private static final class Dopros extends Debuff116 {
        Dopros() { super("dopros", "Interrogation", "Sealed interrogation room", false); }
        @Override public void onStart(ServerPlayerEntity p) {
            BlockPos c = p.blockPosition();
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = 0; dy <= 3; dy++) {
                boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == 3;
                BlockPos bp = c.offset(dx, dy, dz);
                if (p.getLevel().getBlockState(bp).getBlock() != Blocks.BEDROCK) p.getLevel().setBlock(bp, wall ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            }
            p.getLevel().setBlock(c.above(2), Blocks.LANTERN.defaultBlockState(), 2);
        }
    }

    // Group debuffs
    private static final class GromIzMolniy extends Debuff116 {
        GromIzMolniy() { super("grom_iz_molniy", "Thunderstorm", "Lightning strikes around everyone", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 50 != 0) return;
            for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) {
                LightningBoltEntity lb = EntityType.LIGHTNING_BOLT.create(p.getLevel());
                if (lb != null) { lb.setPos(p.getX()+(R.nextDouble()-0.5)*16, p.getY(), p.getZ()+(R.nextDouble()-0.5)*16); p.getLevel().addFreshEntity(lb); }
            }
        }
    }
    private static final class SlepoyAuktion extends Debuff116 {
        SlepoyAuktion() { super("slepoy_auktion", "Blind Auction", "Swaps held items", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            List<ServerPlayerEntity> ps = s.getPlayerList().getPlayers();
            if (ps.size() < 2) return;
            List<ItemStack> h = new ArrayList<>();
            for (ServerPlayerEntity p : ps) h.add(p.getMainHandItem().copy());
            Collections.rotate(h, 1);
            for (int i = 0; i < ps.size(); i++) ps.get(i).inventory.setItem(ps.get(i).inventory.selected, h.get(i));
        }
    }
    private static final class DozhdSviney extends Debuff116 {
        DozhdSviney() { super("dozhd_sviney", "Rain of Pigs", "Pigs rain from above", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 40 != 0) return;
            for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) {
                PigEntity pig = EntityType.PIG.create(p.getLevel());
                if (pig != null) { pig.setPos(p.getX()+(R.nextDouble()-0.5)*14, p.getY()+18, p.getZ()+(R.nextDouble()-0.5)*14); p.getLevel().addFreshEntity(pig); }
            }
        }
    }
    private static final class NochStrakha extends Debuff116 {
        NochStrakha() { super("noch_strakha", "Night of Fear", "Mob waves in eternal night", true); }
        @Override public void onGroupStart(MinecraftServer s) { for (ServerWorld w : s.getAllLevels()) w.setDayTime(18000L); spawn(s, 6); }
        @Override public void onGroupTick(MinecraftServer s, int t) { if (t % 40 == 0) for (ServerWorld w : s.getAllLevels()) w.setDayTime(18000L); if (t > 0 && t % 200 == 0) spawn(s, 4); }
        private void spawn(MinecraftServer s, int n) {
            EntityType<?>[] pool = {EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.CREEPER, EntityType.PILLAGER, EntityType.VINDICATOR, EntityType.PHANTOM};
            for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) for (int i = 0; i < n; i++) {
                Entity e = pool[R.nextInt(pool.length)].create(p.getLevel());
                if (e != null) { e.setPos(p.getX()+(R.nextDouble()-0.5)*14, p.getY(), p.getZ()+(R.nextDouble()-0.5)*14); p.getLevel().addFreshEntity(e); }
            }
        }
    }
    private static final class Kontsert extends Debuff116 {
        Kontsert() { super("kontsert", "Concert", "Note block symphony", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) { if (t % 12 == 0) for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) p.getLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_HARP, SoundCategory.RECORDS, 1f, 0.5f+R.nextFloat()*1.5f); }
    }
    private static final class Zoopark extends Debuff116 {
        Zoopark() { super("zoopark", "The Zoo", "Exotic mobs appear", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) {
                Entity rv = EntityType.RAVAGER.create(p.getLevel());
                if (rv != null) { rv.setPos(p.getX()+5, p.getY(), p.getZ()+5); p.getLevel().addFreshEntity(rv); }
            }
        }
    }
    private static final class LotereaSmerti extends Debuff116 {
        LotereaSmerti() { super("loterea_smerti", "Death Lottery", "One unlucky player gets struck", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            List<ServerPlayerEntity> ps = s.getPlayerList().getPlayers();
            if (!ps.isEmpty()) { ServerPlayerEntity p = ps.get(R.nextInt(ps.size())); LightningBoltEntity lb = EntityType.LIGHTNING_BOLT.create(p.getLevel()); if (lb != null) { lb.setPos(p.getX(), p.getY(), p.getZ()); p.getLevel().addFreshEntity(lb); } }
        }
    }
    private static final class Konfetti extends Debuff116 {
        private static final ItemStack[] JUNK = {
            new ItemStack(Items.DIRT, 8), new ItemStack(Items.GRAVEL, 4), new ItemStack(Items.ROTTEN_FLESH, 3),
            new ItemStack(Items.SAND, 6), new ItemStack(Items.COBBLESTONE, 4), new ItemStack(Items.FLINT, 2),
            new ItemStack(Items.DEAD_BUSH), new ItemStack(Items.BONE, 2), new ItemStack(Items.FEATHER, 3), new ItemStack(Items.PAPER, 5)
        };
        Konfetti() { super("konfetti", "Confetti", "Junk fills inventory every 5s", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) { if (t > 0 && t % 100 == 0) for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) giveOrDrop(p, JUNK[R.nextInt(JUNK.length)].copy()); }
    }
    private static final class KollektivnySon extends Debuff116 {
        KollektivnySon() { super("kollektivny_son", "Collective Dream", "Dreamy blindness and slow falling", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) { if (t % 40 == 0) for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) { p.addEffect(new EffectInstance(Effects.BLINDNESS, 80, 0, false, false)); p.addEffect(new EffectInstance(Effects.SLOW_FALLING, 80, 0, false, false)); } }
    }
    private static final class GravStorm extends Debuff116 {
        GravStorm() { super("gravitatsionny_shtorm", "Gravity Storm", "Chaotic gusts fling everyone", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) { if (t % 60 == 0) for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) pushVel(p, (R.nextDouble()-0.5)*0.9, 0.55, (R.nextDouble()-0.5)*0.9); }
    }
    private static final class MassRes extends Debuff116 {
        MassRes() { super("massovoe_voskresenie", "Mass Resurrection", "Zombies rise around everyone", true); }
        @Override public void onGroupStart(MinecraftServer s) { for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) for (int i = 0; i < 4; i++) { ZombieEntity z = EntityType.ZOMBIE.create(p.getLevel()); if (z != null) { z.setPos(p.getX()+(R.nextDouble()-0.5)*10, p.getY(), p.getZ()+(R.nextDouble()-0.5)*10); p.getLevel().addFreshEntity(z); } } }
    }
    private static final class Apokalipsis extends Debuff116 {
        Apokalipsis() { super("apokalipsis", "Apocalypse", "TNT rains from the sky", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) { if (t % 70 == 0) for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) { TNTEntity tnt = new TNTEntity(p.getLevel(), p.getX()+(R.nextDouble()-0.5)*16, p.getY()+14, p.getZ()+(R.nextDouble()-0.5)*16, null); tnt.setFuse(60); p.getLevel().addFreshEntity(tnt); } }
    }
    private static final class TeleportRuletka extends Debuff116 {
        TeleportRuletka() { super("teleport_ruletka", "Teleport Roulette", "Swaps everyone's positions", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t == 0 || t % 300 != 0) return;
            List<ServerPlayerEntity> ps = s.getPlayerList().getPlayers();
            if (ps.size() < 2) return;
            List<double[]> cs = new ArrayList<>();
            for (ServerPlayerEntity p : ps) cs.add(new double[]{p.getX(), p.getY(), p.getZ(), p.yRot, p.xRot});
            Collections.rotate(cs, 1);
            for (int i = 0; i < ps.size(); i++) { double[] c = cs.get(i); ps.get(i).teleportTo(ps.get(i).getLevel(), c[0], c[1], c[2], (float)c[3], (float)c[4]); }
        }
    }
    private static final class NulevayaGrav extends Debuff116 {
        NulevayaGrav() { super("nulevaya_gravit", "Zero Gravity", "Moon gravity — huge jumps & slow fall", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) { if (t % 20 == 0) for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) { p.addEffect(new EffectInstance(Effects.SLOW_FALLING, 60, 0, false, false)); p.addEffect(new EffectInstance(Effects.JUMP, 60, 3, false, false)); } }
    }
    private static final class VoennayaChast extends Debuff116 {
        VoennayaChast() { super("voennaya_chast", "Military Base", "Commander drills the squad!", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            List<ServerPlayerEntity> ps = s.getPlayerList().getPlayers();
            if (ps.isEmpty()) return;
            ServerPlayerEntity p = ps.get(0);
            BlockPos c = p.blockPosition();
            for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) if (p.getLevel().getBlockState(c.offset(dx,-1,dz)).getBlock() != Blocks.BEDROCK) p.getLevel().setBlock(c.offset(dx,-1,dz), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
            VillagerEntity cmd = EntityType.VILLAGER.create(p.getLevel());
            if (cmd != null) { cmd.setPos(c.getX()+0.5, c.getY(), c.getZ()-4.5); cmd.setCustomName(new StringTextComponent("\u00a7c[Commander]")); cmd.setCustomNameVisible(true); p.getLevel().addFreshEntity(cmd); }
        }
    }
    private static final class DevApocalypse extends Debuff116 {
        DevApocalypse() { super("apokalipsis_zastroyshchika", "Developer Apocalypse", "Concrete apartment towers erupt", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            for (ServerPlayerEntity p : s.getPlayerList().getPlayers()) {
                BlockPos b = p.blockPosition().offset(6, 0, 6);
                for (int y = 0; y < 8; y++) for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                    if (Math.abs(dx)==2 || Math.abs(dz)==2 || y==7) p.getLevel().setBlock(b.offset(dx, y, dz), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 2);
            }
        }
    }
    private static final class YashchikPandory extends Debuff116 {
        YashchikPandory() { super("yashchik_pandory", "Pandora's Box", "Guarded chest with Netherite treasure", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            List<ServerPlayerEntity> ps = s.getPlayerList().getPlayers();
            if (ps.isEmpty()) return;
            ServerPlayerEntity p = ps.get(0);
            BlockPos c = p.blockPosition().offset(8, 0, 0);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) p.getLevel().setBlock(c.offset(dx, 0, dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);
            BlockPos cp = c.above();
            p.getLevel().setBlock(cp, Blocks.CHEST.defaultBlockState(), 2);
            p.getLevel().setBlock(c.offset(2, 1, 2), Blocks.LANTERN.defaultBlockState(), 2);
            TileEntity te = p.getLevel().getBlockEntity(cp);
            if (te instanceof ChestTileEntity) {
                ChestTileEntity chest = (ChestTileEntity) te;
                chest.setItem(0, new ItemStack(Items.NETHERITE_INGOT, 3));
                chest.setItem(1, new ItemStack(Items.DIAMOND_SWORD));
                chest.setItem(2, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2));
                chest.setItem(3, new ItemStack(Items.TOTEM_OF_UNDYING));
                chest.setItem(4, new ItemStack(Items.CROSSBOW));
            }
        }
    }
}
