package com.mixaold.burmalda;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.WorldServer;

import java.util.*;

/**
 * All 46 solo debuffs for Forge 1.12.2 with all locked 1.12.2 adaptations:
 * - Netherite -> Enchanted Diamond
 * - Pillager/Ravager/Phantom/Drowned -> Vindicator/Evoker/Vex/WitherSkeleton/Guardian
 * - Barrel/Lantern/Blackstone/BlueIce/Deepslate/Dripstone -> Chest/Glowstone/Obsidian/PackedIce/StoneBrick/Flint
 * - Slow Falling -> motionY clamp + fallDistance=0
 * - Shahed drone -> ShahedAndMeteor112.ShakhedDebuff112 (ArmorStand head-block visual + pitched buzz)
 */
public final class SoloDebuffs112 {
    private static final Random R = new Random();

    public static ItemStack ench(Item item, Enchantment e, int lvl) {
        ItemStack st = new ItemStack(item);
        st.addEnchantment(e, lvl);
        return st;
    }

    public static void giveOrDrop(EntityPlayerMP p, ItemStack st) {
        if (!p.inventory.addItemStackToInventory(st)) {
            p.dropItem(st, false);
        }
    }

    public static void pushVel(EntityPlayerMP p, double vx, double vy, double vz) {
        p.motionX += vx; p.motionY += vy; p.motionZ += vz;
        p.velocityChanged = true;
        p.connection.sendPacket(new SPacketEntityVelocity(p));
    }

    public static void registerAll(List<Debuff112> out) {
        out.add(new Obshchaga112());
        out.add(new SimpleSolo("kvantovy_ryukzak", "Quantum Backpack", "Inventory is locked", null, null));
        out.add(new Antigravitatsiya112());
        out.add(new PyanyPilot112());
        out.add(new DrozhaschieRuki112());
        out.add(new Pritiyazhenie112());
        out.add(new Kleptoman112());
        out.add(new EkhoUrona112());
        out.add(new Remontnik112());
        out.add(new SimpleSolo("zerkalnyy_mir", "Mirror World", "Controls are inverted", null, null));
        out.add(new SimpleSolo("slepoe_doverie", "Blind Trust", "Your hotbar is hidden", null, null));
        out.add(new Bomba112());
        out.add(new Feromon112());
        out.add(new Radioaktivny112());
        out.add(new Telefonist112());
        out.add(new SimpleSolo("obratnaya_zhizn", "Reverse Life", "Health bar is hidden; damage heals? No, surprises.", null, null));
        out.add(new SimpleSolo("tryapichnaya_kukla", "Ragdoll", "Every hit launches you across the room", null, null));
        out.add(new KotShrodingera112());
        out.add(new GoryachayaKartoshka112());
        out.add(new MotygaSudby112());
        out.add(new Lunatik112());
        out.add(new Dublyor112());
        out.add(new Telekinez112());
        out.add(new ObratnyGolod112());
        out.add(new ShahedAndMeteor112.ShakhedDebuff112());
        out.add(new ChernayaDyra112());
        out.add(new VspylchivyyBorov112());
        out.add(new DezhaVu112());
        out.add(new Kollektory112());
        out.add(new SimpleSolo("chuzhie_ruki", "Someone Else's Hands", "Left and right mouse clicks are swapped", null, null));
        out.add(new PlakhayaPamyat112());
        out.add(new Nablyudatel112());
        out.add(new TyotaValya112());
        out.add(new SimpleSolo("net", "NO.", "Jumping is disabled", null, null));
        out.add(new Filosof112());
        out.add(new KorpPismo112());
        out.add(new NeGlavnyyGeroy112());
        out.add(new KolesoUdachi112());
        out.add(new SosedSverkhu112());
        out.add(new Tekhpodderzhka112());
        out.add(new PlanovyeRaboty112());
        out.add(new Sobesedovanie112());
        out.add(new EffektDomino112());
        out.add(new Razlomy112());
        out.add(new Slaviki112());
        out.add(new Dopros112());
    }

    private static final class SimpleSolo extends Debuff112 {
        private final Potion potion;
        private final Integer amp;
        SimpleSolo(String id, String name, String desc, Potion potion, Integer amp) {
            super(id, name, desc, false);
            this.potion = potion; this.amp = amp;
        }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (potion != null && t % 20 == 0) p.addPotionEffect(new PotionEffect(potion, 60, amp, false, false));
        }
    }

    private static final class Obshchaga112 extends Debuff112 {
        Obshchaga112() { super("obshchaga", "Dormitory", "You share one inventory with a teammate", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 20 != 0) return;
            List<EntityPlayerMP> all = p.getServer().getPlayerList().getPlayers();
            if (all.size() < 2) return;
            EntityPlayerMP other = all.get((all.indexOf(p) + 1) % all.size());
            if (other != p && R.nextInt(5) == 0) {
                int slot = R.nextInt(9);
                ItemStack a = p.inventory.getStackInSlot(slot).copy();
                ItemStack b = other.inventory.getStackInSlot(slot).copy();
                p.inventory.setInventorySlotContents(slot, b);
                other.inventory.setInventorySlotContents(slot, a);
            }
        }
    }

    private static final class Antigravitatsiya112 extends Debuff112 {
        Antigravitatsiya112() { super("antigravitatsiya", "Antigravity", "Randomly launches you into the sky", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 120 == 0) {
                pushVel(p, (R.nextDouble() - 0.5) * 0.4, 1.35, (R.nextDouble() - 0.5) * 0.4);
                p.addPotionEffect(new PotionEffect(MobEffects.LEVITATION, 30, 1, false, false));
            }
        }
    }

    private static final class PyanyPilot112 extends Debuff112 {
        PyanyPilot112() { super("pyany_pilot", "Drunk Pilot", "Nausea and sudden sideways nudges", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 40 == 0) p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 100, 0, false, false));
            if (t % 30 == 0) pushVel(p, (R.nextDouble() - 0.5) * 0.5, 0, (R.nextDouble() - 0.5) * 0.5);
        }
    }

    private static final class DrozhaschieRuki112 extends Debuff112 {
        DrozhaschieRuki112() { super("drozhaschie_ruki", "Shaky Hands", "Randomly drops held item or switches hotbar slot", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 80 == 0) {
                ItemStack held = p.getHeldItemMainhand();
                if (!held.isEmpty()) {
                    p.dropItem(held.splitStack(1), false);
                    p.inventoryContainer.detectAndSendChanges();
                }
            }
        }
    }

    private static final class Pritiyazhenie112 extends Debuff112 {
        Pritiyazhenie112() { super("pritiyazhenie", "Magnetic Pull", "Nearby mobs and items are pulled towards you", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 5 != 0) return;
            AxisAlignedBB box = p.getEntityBoundingBox().grow(14.0);
            for (Entity e : p.world.getEntitiesWithinAABBExcludingEntity(p, box)) {
                if (e instanceof EntityLivingBase || e instanceof EntityItem) {
                    double dx = p.posX - e.posX, dy = p.posY - e.posY, dz = p.posZ - e.posZ;
                    double d = Math.max(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz));
                    e.motionX += dx / d * 0.14; e.motionY += dy / d * 0.08; e.motionZ += dz / d * 0.14;
                }
            }
        }
    }

    private static final class Kleptoman112 extends Debuff112 {
        Kleptoman112() { super("kleptoman", "Kleptomaniac", "Steals random items from nearby players", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 100 != 0) return;
            for (EntityPlayerMP o : p.getServer().getPlayerList().getPlayers()) {
                if (o != p && o.dimension == p.dimension && o.getDistanceSq(p) < 64.0) {
                    for (int s = 0; s < 9; s++) {
                        ItemStack st = o.inventory.getStackInSlot(s);
                        if (!st.isEmpty()) {
                            ItemStack stolen = st.splitStack(1);
                            giveOrDrop(p, stolen);
                            break;
                        }
                    }
                }
            }
        }
    }

    private static final class EkhoUrona112 extends Debuff112 {
        private final Map<UUID, Integer> echoTicks = new HashMap<>();
        private final Map<UUID, Float> echoAmt = new HashMap<>();
        EkhoUrona112() { super("ekho_urona", "Damage Echo", "Any damage echoes back 3 seconds later", false); }
        @Override public void onDamageTaken(EntityPlayerMP p, float amt) {
            if (amt > 0.5f && !echoTicks.containsKey(p.getUniqueID())) {
                echoTicks.put(p.getUniqueID(), 60);
                echoAmt.put(p.getUniqueID(), Math.min(amt * 0.5f, 4.0f));
            }
        }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            Integer rem = echoTicks.get(p.getUniqueID());
            if (rem != null) {
                if (rem <= 1) {
                    echoTicks.remove(p.getUniqueID());
                    Float a = echoAmt.remove(p.getUniqueID());
                    if (a != null) p.attackEntityFrom(DamageSource.MAGIC, a);
                } else echoTicks.put(p.getUniqueID(), rem - 1);
            }
        }
        @Override public void onEnd(EntityPlayerMP p) { echoTicks.remove(p.getUniqueID()); echoAmt.remove(p.getUniqueID()); }
    }

    private static final class Remontnik112 extends Debuff112 {
        Remontnik112() { super("remontnik", "Handyman", "Mining blocks sometimes places them back or spawns stone", false); }
        @Override public void onBlockBreak(EntityPlayerMP p, BlockPos pos, IBlockState state) {
            if (R.nextInt(3) == 0) p.world.setBlockState(pos, Blocks.COBBLESTONE.getDefaultState(), 2);
        }
    }

    private static final class Bomba112 extends Debuff112 {
        Bomba112() { super("bomba", "Ticking Bomb", "Stand still and you explode", false); }
        private final Map<UUID, double[]> lastPos = new HashMap<>();
        private final Map<UUID, Integer> still = new HashMap<>();
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 10 != 0) return;
            double[] prev = lastPos.get(p.getUniqueID());
            double moved = prev == null ? 1.0 : Math.hypot(p.posX - prev[0], p.posZ - prev[1]);
            lastPos.put(p.getUniqueID(), new double[]{p.posX, p.posZ});
            if (moved < 0.15) {
                int s = still.getOrDefault(p.getUniqueID(), 0) + 1;
                still.put(p.getUniqueID(), s);
                if (s >= 6) {
                    still.put(p.getUniqueID(), 0);
                    p.world.createExplosion(p, p.posX, p.posY, p.posZ, 2.0f, false);
                }
            } else still.put(p.getUniqueID(), 0);
        }
        @Override public void onEnd(EntityPlayerMP p) { lastPos.remove(p.getUniqueID()); still.remove(p.getUniqueID()); }
    }

    private static final class Feromon112 extends Debuff112 {
        Feromon112() { super("feromon", "Pheromone", "Hostile mobs swarm toward your scent", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 20 != 0) return;
            for (EntityMob m : p.world.getEntitiesWithinAABB(EntityMob.class, p.getEntityBoundingBox().grow(28.0))) {
                m.setAttackTarget(p);
            }
        }
    }

    private static final class Radioaktivny112 extends Debuff112 {
        Radioaktivny112() { super("radioaktivny", "Radioactive", "You glow and poison nearby creatures", false); }
        @Override public void onStart(EntityPlayerMP p) { p.setGlowing(true); }
        @Override public void onEnd(EntityPlayerMP p) { p.setGlowing(false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 20 != 0) return;
            p.setGlowing(true);
            for (EntityLivingBase e : p.world.getEntitiesWithinAABB(EntityLivingBase.class, p.getEntityBoundingBox().grow(5.0))) {
                if (e != p) e.addPotionEffect(new PotionEffect(MobEffects.POISON, 60, 0));
            }
        }
    }

    private static final class Telefonist112 extends Debuff112 {
        Telefonist112() { super("telefonist", "Telephone Operator", "Broadcasts your coordinates to chat periodically", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 300 == 0) {
                BurmaldaMod112.broadcast(p.getServer(), new TextComponentString(
                        "\u00a7e[Operator] \u00a7f" + p.getName() + " is at X=" + (int) p.posX + " Y=" + (int) p.posY + " Z=" + (int) p.posZ));
            }
        }
    }

    private static final class KotShrodingera112 extends Debuff112 {
        KotShrodingera112() { super("kot_shrodingera", "Schrodinger's Cat", "Health hidden; random heals or jolts", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 160 == 0) {
                if (R.nextBoolean()) p.heal(2f);
                else p.attackEntityFrom(DamageSource.MAGIC, 1.5f);
            }
        }
    }

    private static final class GoryachayaKartoshka112 extends Debuff112 {
        GoryachayaKartoshka112() { super("goryachaya_kartoshka", "Hot Potato", "Pass the burning potato or get scorched", false); }
        @Override public void onStart(EntityPlayerMP p) {
            ItemStack potato = new ItemStack(Items.BAKED_POTATO);
            potato.setStackDisplayName("\u00a7c\u00a7lHOT POTATO");
            giveOrDrop(p, potato);
        }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 40 == 0 && p.getHeldItemMainhand().getItem() == Items.BAKED_POTATO) {
                p.setFire(2);
            }
        }
    }

    private static final class MotygaSudby112 extends Debuff112 {
        MotygaSudby112() { super("motyga_sudby", "Hoe of Destiny", "Enchanted diamond hoe replaces mainhand when empty", false); }
        @Override public void onStart(EntityPlayerMP p) {
            ItemStack hoe = ench(Items.DIAMOND_HOE, Enchantments.SHARPNESS, 4);
            hoe.setStackDisplayName("\u00a7dHoe of Destiny");
            giveOrDrop(p, hoe);
        }
    }

    private static final class Lunatik112 extends Debuff112 {
        Lunatik112() { super("lunatik", "Sleepwalker", "Randomly sleepwalks forward", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 60 == 0) {
                double rad = Math.toRadians(p.rotationYaw);
                pushVel(p, -Math.sin(rad) * 0.45, 0.08, Math.cos(rad) * 0.45);
            }
        }
    }

    private static final class Dublyor112 extends Debuff112 {
        private final List<EntityZombie> clones = new ArrayList<>();
        Dublyor112() { super("dublyor", "Doppelganger", "Spawns armored zombie clones wearing your gear", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 400 == 0) {
                EntityZombie z = new EntityZombie(p.world);
                z.setPosition(p.posX + (R.nextDouble() - 0.5) * 8, p.posY, p.posZ + (R.nextDouble() - 0.5) * 8);
                z.setCustomNameTag("\u00a7c" + p.getName() + " \u00a77(CLONE)");
                z.setAlwaysRenderNameTag(true);
                z.setGlowing(true);
                for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
                    ItemStack st = p.getItemStackFromSlot(slot);
                    if (!st.isEmpty()) z.setItemStackToSlot(slot, st.copy());
                }
                p.world.spawnEntity(z);
                clones.add(z);
                if (clones.size() > 2) { EntityZombie old = clones.remove(0); if (!old.isDead) old.setDead(); }
            }
        }
        @Override public void onEnd(EntityPlayerMP p) { for (EntityZombie z : clones) if (!z.isDead) z.setDead(); clones.clear(); }
    }

    private static final class Telekinez112 extends Debuff112 {
        Telekinez112() { super("telekinez", "Telekinesis", "Fling nearby mobs into the air", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 30 != 0) return;
            for (EntityLivingBase e : p.world.getEntitiesWithinAABB(EntityLivingBase.class, p.getEntityBoundingBox().grow(8.0))) {
                if (e != p) { e.motionY += 0.55; e.velocityChanged = true; }
            }
        }
    }

    private static final class ObratnyGolod112 extends Debuff112 {
        ObratnyGolod112() { super("obratny_golod", "Reverse Hunger", "Sprinting drains hunger rapidly", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 25 == 0 && p.isSprinting()) p.addExhaustion(2.5f);
        }
    }

    private static final class ChernayaDyra112 extends Debuff112 {
        ChernayaDyra112() { super("chernaya_dyra", "Black Hole", "A gravity vortex pulls entities and eats blocks nearby", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 6 != 0) return;
            WorldServer w = p.getServerWorld();
            double hx = p.posX + 5.0, hy = p.posY + 2.0, hz = p.posZ;
            w.spawnParticle(EnumParticleTypes.PORTAL, hx, hy, hz, 16, 0.5, 0.5, 0.5, 0.2);
            AxisAlignedBB box = new AxisAlignedBB(hx - 10, hy - 10, hz - 10, hx + 10, hy + 10, hz + 10);
            for (Entity e : w.getEntitiesWithinAABB(Entity.class, box)) {
                double dx = hx - e.posX, dy = hy - e.posY, dz = hz - e.posZ;
                double d = Math.max(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz));
                e.motionX += dx / d * 0.16; e.motionY += dy / d * 0.12; e.motionZ += dz / d * 0.16;
                if (e instanceof EntityPlayerMP) ((EntityPlayerMP) e).connection.sendPacket(new SPacketEntityVelocity(e));
            }
        }
    }

    private static final class VspylchivyyBorov112 extends Debuff112 {
        VspylchivyyBorov112() { super("vspylchivyy_borov", "Fiery Temper", "Ignites ground beneath your feet", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 45 == 0 && p.world.isAirBlock(p.getPosition())) {
                p.world.setBlockState(p.getPosition(), Blocks.FIRE.getDefaultState(), 2);
            }
        }
    }

    private static final class DezhaVu112 extends Debuff112 {
        private final Map<UUID, double[]> snap = new HashMap<>();
        DezhaVu112() { super("dezha_vu", "Deja Vu", "Rewinds your position every 12 seconds", false); }
        @Override public void onStart(EntityPlayerMP p) { snap.put(p.getUniqueID(), new double[]{p.posX, p.posY, p.posZ}); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 240 == 0) {
                double[] prev = snap.put(p.getUniqueID(), new double[]{p.posX, p.posY, p.posZ});
                if (prev != null) p.connection.setPlayerLocation(prev[0], prev[1], prev[2], p.rotationYaw, p.rotationPitch);
            }
        }
        @Override public void onEnd(EntityPlayerMP p) { snap.remove(p.getUniqueID()); }
    }

    private static final class Kollektory112 extends Debuff112 {
        private final List<EntitySkeleton> mobList = new ArrayList<>();
        Kollektory112() { super("kollektory", "Debt Collectors", "Armored collectors chase you for emeralds", false); }
        @Override public void onStart(EntityPlayerMP p) {
            for (int i = 0; i < 3; i++) {
                EntitySkeleton sk = new EntitySkeleton(p.world);
                sk.setPosition(p.posX + (R.nextDouble() - 0.5) * 10, p.posY, p.posZ + (R.nextDouble() - 0.5) * 10);
                sk.setItemStackToSlot(EntityEquipmentSlot.HEAD, ench(Items.DIAMOND_HELMET, Enchantments.PROTECTION, 2));
                sk.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, ench(Items.BOW, Enchantments.POWER, 2));
                sk.setCustomNameTag("\u00a7c[Debt Collector]");
                sk.setAlwaysRenderNameTag(true);
                sk.setGlowing(true);
                sk.setAttackTarget(p);
                p.world.spawnEntity(sk);
                mobList.add(sk);
            }
        }
        @Override public void onEnd(EntityPlayerMP p) { for (EntitySkeleton s : mobList) if (!s.isDead) s.setDead(); mobList.clear(); }
    }

    private static final class PlakhayaPamyat112 extends Debuff112 {
        PlakhayaPamyat112() { super("plakhaya_pamyat", "Bad Memory", "Shuffles your hotbar slots periodically", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 120 == 0) {
                int a = R.nextInt(9), b = R.nextInt(9);
                ItemStack sa = p.inventory.getStackInSlot(a).copy();
                p.inventory.setInventorySlotContents(a, p.inventory.getStackInSlot(b).copy());
                p.inventory.setInventorySlotContents(b, sa);
                p.inventoryContainer.detectAndSendChanges();
            }
        }
    }

    private static final class Nablyudatel112 extends Debuff112 {
        Nablyudatel112() { super("nablyudatel", "The Watcher", "Creepy ambient sounds when nobody is looking", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 180 == 0) {
                p.world.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.ENTITY_ENDERMEN_STARE, SoundCategory.HOSTILE, 0.9f, 0.8f);
            }
        }
    }

    private static final class TyotaValya112 extends Debuff112 {
        TyotaValya112() { super("tyota_valya", "Aunt Valya", "Force-feeds you bread and scolds you", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 200 == 0) {
                giveOrDrop(p, new ItemStack(Items.BREAD, 2));
                p.sendStatusMessage(new TextComponentString("\u00a7e[Aunt Valya] \u00a7fEat up, you're all skin and bones!"), true);
            }
        }
    }

    private static final class Filosof112 extends Debuff112 {
        Filosof112() { super("filosof", "Philosopher", "Contemplates existence with slowness", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 40 == 0) p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 60, 0, false, false));
        }
    }

    private static final class KorpPismo112 extends Debuff112 {
        KorpPismo112() { super("korp_pismo", "Corporate Email", "Broadcasts passive-aggressive corporate status updates", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 240 == 0) {
                BurmaldaMod112.broadcast(p.getServer(), new TextComponentString(
                        "\u00a77[HR Memo] \u00a7fPer my last email, " + p.getName() + " is currently engaging in unauthorized survival."));
            }
        }
    }

    private static final class NeGlavnyyGeroy112 extends Debuff112 {
        NeGlavnyyGeroy112() { super("ne_glavnyy_geroy", "Not The Main Character", "Weakness and mining fatigue — you are an NPC", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t % 40 == 0) {
                p.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 80, 0, false, false));
                p.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, 80, 0, false, false));
            }
        }
    }

    public static final class KolesoUdachi112 extends Debuff112 {
        private static final Map<UUID, Integer> PENDING = new HashMap<>();
        private static final Map<UUID, String[]> GROUPS = new HashMap<>();
        KolesoUdachi112() { super("koleso_udachi", "Wheel of Fortune", "Spin the casino wheel — jackpot or doom!", false); }
        @Override public void onStart(EntityPlayerMP p) {
            Debuff112 g1 = DebuffManager112.randomGroup();
            Debuff112 g2 = DebuffManager112.randomGroup();
            GROUPS.put(p.getUniqueID(), new String[]{g1.id, g2.id});
            PENDING.put(p.getUniqueID(), -1);
            BurmaldaNetwork112.sendCasinoOpen(p, g1.id, g1.name, g2.id, g2.name);
        }
        public static void onSpinRequest(EntityPlayerMP p) {
            int sec = R.nextInt(7);
            PENDING.put(p.getUniqueID(), sec);
            BurmaldaNetwork112.sendCasinoResult(p, sec);
            // Apply enchanted diamond jackpot (1.12.2 adaptation for Netherite) or other outcome
            switch (sec) {
                case 0:
                    p.sendMessage(new TextComponentTranslation("burmalda.chat.koleso_udachi.skip_self"));
                    break;
                case 1:
                    BurmaldaMod112.broadcast(p.getServer(), new TextComponentTranslation("burmalda.chat.koleso_udachi.skip_all"));
                    break;
                case 2:
                    p.setItemStackToSlot(EntityEquipmentSlot.HEAD, ench(Items.DIAMOND_HELMET, Enchantments.PROTECTION, 4));
                    p.setItemStackToSlot(EntityEquipmentSlot.CHEST, ench(Items.DIAMOND_CHESTPLATE, Enchantments.PROTECTION, 4));
                    p.setItemStackToSlot(EntityEquipmentSlot.LEGS, ench(Items.DIAMOND_LEGGINGS, Enchantments.PROTECTION, 4));
                    p.setItemStackToSlot(EntityEquipmentSlot.FEET, ench(Items.DIAMOND_BOOTS, Enchantments.PROTECTION, 4));
                    giveOrDrop(p, ench(Items.DIAMOND_SWORD, Enchantments.SHARPNESS, 5));
                    giveOrDrop(p, ench(Items.DIAMOND_PICKAXE, Enchantments.EFFICIENCY, 5));
                    giveOrDrop(p, new ItemStack(Items.GOLDEN_APPLE, 16, 1));
                    p.sendMessage(new TextComponentTranslation("burmalda.chat.koleso_udachi.netherite"));
                    break;
                case 3:
                    for (EntityPlayerMP o : p.getServer().getPlayerList().getPlayers()) o.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
                    break;
                case 4:
                case 5: {
                    String[] gs = GROUPS.get(p.getUniqueID());
                    if (gs != null) {
                        Debuff112 gd = DebuffManager112.getGroupById(gs[sec == 4 ? 0 : 1]);
                        if (gd != null) DebuffManager112.forceGroup(p.getServer(), gd);
                    }
                    break;
                }
                default:
                    p.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
                    break;
            }
        }
    }

    private static final class SosedSverkhu112 extends Debuff112 {
        SosedSverkhu112() { super("sosed_sverhu", "Upstairs Neighbor", "Drops gravel, sand, glass bottles, and anvils on your head", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t == 0 || t % 120 != 0) return;
            WorldServer w = p.getServerWorld();
            int act = R.nextInt(4);
            if (act == 0) {
                EntityFallingBlock fb = new EntityFallingBlock(w, p.posX, p.posY + 6, p.posZ, Blocks.GRAVEL.getDefaultState());
                w.spawnEntity(fb);
            } else if (act == 1) {
                EntityFallingBlock fb = new EntityFallingBlock(w, p.posX, p.posY + 6, p.posZ, Blocks.SAND.getDefaultState());
                w.spawnEntity(fb);
            } else if (act == 2) {
                w.spawnParticle(EnumParticleTypes.VILLAGER_HAPPY, p.posX, p.posY + 5, p.posZ, 16, 1.2, 0.5, 1.2, 0.02);
                w.spawnEntity(new EntityItem(w, p.posX, p.posY + 5, p.posZ, new ItemStack(Items.GLASS_BOTTLE)));
            } else {
                EntityFallingBlock anvil = new EntityFallingBlock(w, p.posX, p.posY + 7, p.posZ, Blocks.ANVIL.getDefaultState());
                w.spawnEntity(anvil);
            }
        }
    }

    private static final class Tekhpodderzhka112 extends Debuff112 {
        private final Map<UUID, EntityVillager> specs = new HashMap<>();
        Tekhpodderzhka112() { super("tekhpodderzhka", "Tech Support", "An unhelpful specialist follows you around", false); }
        @Override public void onStart(EntityPlayerMP p) {
            EntityVillager v = new EntityVillager(p.world);
            v.setPosition(p.posX + 1.5, p.posY, p.posZ + 1.5);
            v.setCustomNameTag("\u00a7b[TECH SPEC]");
            v.setAlwaysRenderNameTag(true);
            p.world.spawnEntity(v);
            specs.put(p.getUniqueID(), v);
        }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            EntityVillager v = specs.get(p.getUniqueID());
            if (v != null && !v.isDead && t % 20 == 0) {
                v.getNavigator().tryMoveToEntityLiving(p, 0.65);
            }
        }
        @Override public void onEnd(EntityPlayerMP p) {
            EntityVillager v = specs.remove(p.getUniqueID());
            if (v != null && !v.isDead) v.setDead();
        }
    }

    private static final class PlanovyeRaboty112 extends Debuff112 {
        PlanovyeRaboty112() { super("planovye_raboty", "Scheduled Roadworks", "Builds an obsidian-and-glowstone roadwork zone around you", false); }
        @Override public void onStart(EntityPlayerMP p) {
            BlockPos c = p.getPosition();
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos floor = c.add(dx, -1, dz);
                    if (p.world.getBlockState(floor).getBlock() != Blocks.BEDROCK) {
                        p.world.setBlockState(floor, Blocks.OBSIDIAN.getDefaultState(), 2);
                    }
                }
            }
            p.world.setBlockState(c.add(3, 2, 0), Blocks.GLOWSTONE.getDefaultState(), 2);
            p.sendStatusMessage(new TextComponentTranslation("burmalda.chat.planovye_raboty.start"), true);
        }
    }

    private static final class Sobesedovanie112 extends Debuff112 {
        Sobesedovanie112() { super("sobesedovanie", "Job Interview", "An HR Villager quizzes you in chat", false); }
        @Override public void onStart(EntityPlayerMP p) {
            EntityVillager hr = new EntityVillager(p.world);
            hr.setPosition(p.posX, p.posY, p.posZ - 3.0);
            hr.setCustomNameTag("\u00a7eHR Manager");
            hr.setAlwaysRenderNameTag(true);
            hr.setNoAI(true);
            p.world.spawnEntity(hr);
            p.sendMessage(new TextComponentString("\u00a7e[HR] \u00a7fWelcome to your interview! Type your best answer in chat."));
        }
        @Override public void onChat(EntityPlayerMP sender, String msg, MinecraftServer server) {
            sender.sendMessage(new TextComponentString("\u00a7e[HR] \u00a7fInteresting... We will call you back."));
        }
    }

    private static final class EffektDomino112 extends Debuff112 {
        EffektDomino112() { super("effekt_domino", "Domino Effect", "Breaking a block triggers chain breaks nearby", false); }
        @Override public void onBlockBreak(EntityPlayerMP p, BlockPos pos, IBlockState state) {
            BlockPos[] adj = { pos.north(), pos.south(), pos.east(), pos.west() };
            for (BlockPos n : adj) {
                IBlockState ns = p.world.getBlockState(n);
                if (ns.getBlock() == state.getBlock() && ns.getBlock() != Blocks.BEDROCK) {
                    p.world.destroyBlock(n, true);
                }
            }
        }
    }

    private static final class Razlomy112 extends Debuff112 {
        Razlomy112() { super("razlomy", "Tectonic Rifts", "Cracks open in the earth around you", false); }
        @Override public void onPlayerTick(EntityPlayerMP p, int t) {
            if (t > 0 && t % 180 == 0) {
                BlockPos c = p.getPosition().add(R.nextInt(9) - 4, -1, R.nextInt(9) - 4);
                for (int dy = 0; dy >= -3; dy--) {
                    BlockPos bp = c.up(dy);
                    if (bp.getY() > 2 && p.world.getBlockState(bp).getBlock() != Blocks.BEDROCK) {
                        p.world.setBlockToAir(bp);
                    }
                }
            }
        }
    }

    private static final class Slaviki112 extends Debuff112 {
        private final List<EntityIronGolem> golems = new ArrayList<>();
        Slaviki112() { super("slaviki", "Bodyguards", "Friendly iron golems guard you", false); }
        @Override public void onStart(EntityPlayerMP p) {
            for (int i = 0; i < 2; i++) {
                EntityIronGolem g = new EntityIronGolem(p.world);
                g.setPosition(p.posX + (i == 0 ? 2 : -2), p.posY, p.posZ);
                g.setPlayerCreated(true);
                p.world.spawnEntity(g);
                golems.add(g);
            }
        }
        @Override public void onEnd(EntityPlayerMP p) { for (EntityIronGolem g : golems) if (!g.isDead) g.setDead(); golems.clear(); }
    }

    private static final class Dopros112 extends Debuff112 {
        Dopros112() { super("dopros", "Interrogation", "Sealed room interrogation with a villager clerk", false); }
        @Override public void onStart(EntityPlayerMP p) {
            BlockPos c = p.getPosition();
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dy = 0; dy <= 3; dy++) {
                        boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == 3;
                        BlockPos bp = c.add(dx, dy, dz);
                        if (p.world.getBlockState(bp).getBlock() != Blocks.BEDROCK) {
                            p.world.setBlockState(bp, wall ? Blocks.STONEBRICK.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
                        }
                    }
                }
            }
            p.world.setBlockState(c.up(2), Blocks.GLOWSTONE.getDefaultState(), 2);
            p.sendMessage(new TextComponentString("\u00a78[Clerk] \u00a77Sit down. Answer YES or NO in chat."));
        }
    }
}
