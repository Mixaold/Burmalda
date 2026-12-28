package com.mixaold.burmalda;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.WorldServer;

import java.util.*;

/**
 * All 23 group debuffs for Forge 1.12.2 with all locked 1.12.2 adaptations:
 * - SLOW_FALLING (KollektivnySon + NulevayaGravitatsiya) -> motionY clamp + fallDistance=0 + SPacketEntityVelocity
 * - Konfetti POINTED_DRIPSTONE -> Items.FLINT
 * - NochStrakha/Zoopark/Apokalipsis post-1.12 mobs -> Vindicator/Evoker/Vex/WitherSkeleton/Guardian + Bow
 * - YashchikPandory/VoennayaChast/ApokalipsisZastroyshchika -> Chest/Glowstone/Obsidian/StoneBrick/GreenWool + Enchanted Diamond
 * - MeteoroitnyStorm -> ShahedAndMeteor112.MeteoroitnyStormDebuff112
 */
public final class GroupDebuffs112 {
    private static final Random R = new Random();

    public static void registerAll(List<Debuff112> out) {
        out.add(new GromIzMolniy112());
        out.add(new SlepoyAuktion112());
        out.add(new DozhdSviney112());
        out.add(new NochStrakha112());
        out.add(new Kontsert112());
        out.add(new Zoopark112());
        out.add(new LotereaSmerti112());
        out.add(new Konfetti112());
        out.add(new KollektivnySon112());
        out.add(new MagazinZakryt112());
        out.add(new Epidemiya112());
        out.add(new InversiyaKhoda112());
        out.add(new Korporativ112());
        out.add(new ChernayaPyatnotsa112());
        out.add(new GravitatsionnyShorm112());
        out.add(new MassovoeVoskresenie112());
        out.add(new Apokalipsis112());
        out.add(new TeleportRuletka112());
        out.add(new NulevayaGravitatsiya112());
        out.add(new ShahedAndMeteor112.MeteoroitnyStormDebuff112());
        out.add(new VoennayaChast112());
        out.add(new ApokalipsisZastroyshchika112());
        out.add(new YashchikPandory112());
    }

    private static void clampSlowFall(EntityPlayerMP p) {
        if (p.motionY < -0.10 && !p.isSneaking() && !p.capabilities.isFlying) {
            p.motionY = -0.10;
            p.fallDistance = 0f;
            p.velocityChanged = true;
            p.connection.sendPacket(new SPacketEntityVelocity(p));
        } else if (p.motionY < 0) {
            p.fallDistance = 0f;
        }
    }

    private static final class GromIzMolniy112 extends Debuff112 {
        GromIzMolniy112() { super("grom_iz_molniy", "Thunderstorm", "Lightning strikes around everyone", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 50 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                double lx = p.posX + (R.nextDouble() - 0.5) * 16;
                double lz = p.posZ + (R.nextDouble() - 0.5) * 16;
                p.world.addWeatherEffect(new EntityLightningBolt(p.world, lx, p.posY, lz, false));
            }
        }
    }

    private static final class SlepoyAuktion112 extends Debuff112 {
        SlepoyAuktion112() { super("slepoy_auktion", "Blind Auction", "Randomly swaps held items between players", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            List<EntityPlayerMP> ps = s.getPlayerList().getPlayers();
            if (ps.size() < 2) return;
            List<ItemStack> held = new ArrayList<>();
            for (EntityPlayerMP p : ps) held.add(p.getHeldItemMainhand().copy());
            Collections.rotate(held, 1);
            for (int i = 0; i < ps.size(); i++) {
                ps.get(i).inventory.setInventorySlotContents(ps.get(i).inventory.currentItem, held.get(i));
            }
        }
    }

    private static final class DozhdSviney112 extends Debuff112 {
        DozhdSviney112() { super("dozhd_sviney", "Rain of Pigs", "Pigs fall from the sky!", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 40 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                EntityPig pig = new EntityPig(p.world);
                pig.setPosition(p.posX + (R.nextDouble() - 0.5) * 14, p.posY + 18, p.posZ + (R.nextDouble() - 0.5) * 14);
                p.world.spawnEntity(pig);
            }
        }
    }

    private static final class NochStrakha112 extends Debuff112 {
        NochStrakha112() { super("noch_strakha", "Night of Fear", "Endless night and waves of hostile mobs", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            for (WorldServer w : s.worlds) w.setWorldTime(18000L);
            spawnWave(s, 6);
        }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 40 == 0) for (WorldServer w : s.worlds) w.setWorldTime(18000L);
            if (t > 0 && t % 200 == 0) spawnWave(s, 4);
        }
        private void spawnWave(MinecraftServer s, int cnt) {
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                for (int i = 0; i < cnt; i++) {
                    EntityLiving m;
                    switch (R.nextInt(8)) {
                        case 0: m = new EntityZombie(p.world); break;
                        case 1: m = new EntitySkeleton(p.world); break;
                        case 2: m = new EntitySpider(p.world); break;
                        case 3: m = new EntityCreeper(p.world); break;
                        case 4: m = new EntityWitch(p.world); break;
                        case 5: m = new EntityVindicator(p.world); break; // 1.12.2 adaptation for Pillager
                        case 6: m = new EntityVex(p.world); break;        // 1.12.2 adaptation for Phantom
                        default: m = new EntityWitherSkeleton(p.world); break;
                    }
                    m.setPosition(p.posX + (R.nextDouble() - 0.5) * 14, p.posY, p.posZ + (R.nextDouble() - 0.5) * 14);
                    m.setAttackTarget(p);
                    p.world.spawnEntity(m);
                }
            }
        }
    }

    private static final class Kontsert112 extends Debuff112 {
        Kontsert112() { super("kontsert", "Concert", "Non-stop note block symphony", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 12 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                p.world.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.BLOCK_NOTE_HARP, SoundCategory.RECORDS, 1.0f, 0.5f + R.nextFloat() * 1.5f);
            }
        }
    }

    private static final class Zoopark112 extends Debuff112 {
        Zoopark112() { super("zoopark", "The Zoo", "Spawns exotic mobs around everyone", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                EntityEvoker ev = new EntityEvoker(p.world); // 1.12.2 adaptation for Ravager
                ev.setPosition(p.posX + 5, p.posY, p.posZ + 5);
                p.world.spawnEntity(ev);
                EntityGuardian gd = new EntityGuardian(p.world); // 1.12.2 adaptation for Drowned
                gd.setPosition(p.posX - 5, p.posY + 1, p.posZ - 5);
                p.world.spawnEntity(gd);
            }
        }
    }

    private static final class LotereaSmerti112 extends Debuff112 {
        LotereaSmerti112() { super("loterea_smerti", "Death Lottery", "One random player gets smitten", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            List<EntityPlayerMP> ps = s.getPlayerList().getPlayers();
            if (!ps.isEmpty()) {
                EntityPlayerMP target = ps.get(R.nextInt(ps.size()));
                target.world.addWeatherEffect(new EntityLightningBolt(target.world, target.posX, target.posY, target.posZ, false));
                BurmaldaMod112.broadcast(s, new TextComponentString("\u00a74[Death Lottery] \u00a7c" + target.getName() + " drew the short straw!"));
            }
        }
    }

    private static final class Konfetti112 extends Debuff112 {
        private static final ItemStack[] JUNK = {
            new ItemStack(Blocks.DIRT, 8), new ItemStack(Blocks.GRAVEL, 4), new ItemStack(Items.ROTTEN_FLESH, 3),
            new ItemStack(Blocks.SAND, 6), new ItemStack(Blocks.COBBLESTONE, 4),
            new ItemStack(Items.FLINT, 2), // 1.12.2 adaptation for POINTED_DRIPSTONE
            new ItemStack(Blocks.DEADBUSH), new ItemStack(Items.BONE, 2), new ItemStack(Items.FEATHER, 3), new ItemStack(Items.PAPER, 5)
        };
        Konfetti112() { super("konfetti", "Confetti", "Junk fills your inventory every 5 seconds", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t == 0 || t % 100 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                SoloDebuffs112.giveOrDrop(p, JUNK[R.nextInt(JUNK.length)].copy());
            }
        }
    }

    private static final class KollektivnySon112 extends Debuff112 {
        KollektivnySon112() { super("kollektivny_son", "Collective Dream", "Dreamy blindness and slow-falling float", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                clampSlowFall(p); // 1.12.2 adaptation for SLOW_FALLING
                if (t % 60 == 0) {
                    p.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 80, 0, false, false));
                    p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 80, 0, false, false));
                }
            }
        }
    }

    private static final class MagazinZakryt112 extends Debuff112 {
        MagazinZakryt112() { super("magazin_zakryt", "Shop Closed", "Mining fatigue for everyone", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 40 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                p.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, 80, 1, false, false));
            }
        }
    }

    private static final class Epidemiya112 extends Debuff112 {
        Epidemiya112() { super("epidemiya", "Epidemic", "Nausea and weakness spread between players", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 40 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 100, 0, false, false));
                p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, 0, false, false));
            }
        }
    }

    private static final class InversiyaKhoda112 extends Debuff112 {
        InversiyaKhoda112() { super("inversiya_khoda", "Reverse Gear", "Everyone's movement controls are inverted", true); }
    }

    private static final class Korporativ112 extends Debuff112 {
        Korporativ112() { super("korporativ", "Office Party", "Speed, jump boost, and fireworks for everyone", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 40 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                p.addPotionEffect(new PotionEffect(MobEffects.SPEED, 100, 1, false, false));
                p.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 100, 1, false, false));
                p.getServerWorld().spawnParticle(EnumParticleTypes.FIREWORKS_SPARK, p.posX, p.posY + 2, p.posZ, 12, 0.8, 0.5, 0.8, 0.08);
            }
        }
    }

    private static final class ChernayaPyatnotsa112 extends Debuff112 {
        ChernayaPyatnotsa112() { super("chernaya_pyatnitsa", "Black Friday", "Frenzied speed and nearby item chaos", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 40 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                p.addPotionEffect(new PotionEffect(MobEffects.SPEED, 80, 2, false, false));
            }
        }
    }

    private static final class GravitatsionnyShorm112 extends Debuff112 {
        GravitatsionnyShorm112() { super("gravitatsionny_shtorm", "Gravity Storm", "Sudden chaotic gusts fling everyone", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 60 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                SoloDebuffs112.pushVel(p, (R.nextDouble() - 0.5) * 0.9, 0.55, (R.nextDouble() - 0.5) * 0.9);
            }
        }
    }

    private static final class MassovoeVoskresenie112 extends Debuff112 {
        MassovoeVoskresenie112() { super("massovoe_voskresenie", "Mass Resurrection", "Zombies rise around every player", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                for (int i = 0; i < 4; i++) {
                    EntityZombie z = new EntityZombie(p.world);
                    z.setPosition(p.posX + (R.nextDouble() - 0.5) * 10, p.posY, p.posZ + (R.nextDouble() - 0.5) * 10);
                    p.world.spawnEntity(z);
                }
            }
        }
    }

    private static final class Apokalipsis112 extends Debuff112 {
        Apokalipsis112() { super("apokalipsis", "Apocalypse", "TNT rains from the sky", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t % 70 != 0) return;
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                EntityTNTPrimed tnt = new EntityTNTPrimed(p.world,
                        p.posX + (R.nextDouble() - 0.5) * 16, p.posY + 14, p.posZ + (R.nextDouble() - 0.5) * 16, null);
                tnt.setFuse(60);
                p.world.spawnEntity(tnt);
            }
        }
    }

    private static final class TeleportRuletka112 extends Debuff112 {
        TeleportRuletka112() { super("teleport_ruletka", "Teleport Roulette", "Swaps all players' positions", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            if (t == 0 || t % 300 != 0) return;
            List<EntityPlayerMP> ps = s.getPlayerList().getPlayers();
            if (ps.size() < 2) return;
            List<double[]> coords = new ArrayList<>();
            for (EntityPlayerMP p : ps) coords.add(new double[]{p.posX, p.posY, p.posZ, p.rotationYaw, p.rotationPitch});
            Collections.rotate(coords, 1);
            for (int i = 0; i < ps.size(); i++) {
                double[] c = coords.get(i);
                ps.get(i).connection.setPlayerLocation(c[0], c[1], c[2], (float) c[3], (float) c[4]);
            }
            BurmaldaMod112.broadcast(s, new TextComponentTranslation("burmalda.chat.teleport_ruletka.swap"));
        }
    }

    private static final class NulevayaGravitatsiya112 extends Debuff112 {
        NulevayaGravitatsiya112() { super("nulevaya_gravit", "Zero Gravity", "Moon gravity — huge jumps and gentle slow descent", true); }
        @Override public void onGroupTick(MinecraftServer s, int t) {
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                clampSlowFall(p); // 1.12.2 adaptation for GRAVITY attribute & SLOW_FALLING
                if (t % 20 == 0) {
                    p.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 60, 3, false, false));
                }
            }
        }
    }

    private static final class VoennayaChast112 extends Debuff112 {
        VoennayaChast112() { super("voennaya_chast", "Military Base", "Commander drills the whole squad!", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            List<EntityPlayerMP> ps = s.getPlayerList().getPlayers();
            if (ps.isEmpty()) return;
            EntityPlayerMP leader = ps.get(0);
            BlockPos c = leader.getPosition();
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    BlockPos bp = c.add(dx, -1, dz);
                    if (leader.world.getBlockState(bp).getBlock() != Blocks.BEDROCK) {
                        leader.world.setBlockState(bp, Blocks.CONCRETE.getStateFromMeta(7), 2);
                    }
                }
            }
            EntityVillager cmd = new EntityVillager(leader.world);
            cmd.setPosition(c.getX() + 0.5, c.getY(), c.getZ() - 4.5);
            cmd.setCustomNameTag("\u00a7c[Commander]");
            cmd.setAlwaysRenderNameTag(true);
            leader.world.spawnEntity(cmd);
            BurmaldaMod112.broadcast(s, new TextComponentString("\u00a7c[Commander] \u00a74\u00a7lFALL IN!! \u00a7fDrop and give me 10!"));
        }
    }

    private static final class ApokalipsisZastroyshchika112 extends Debuff112 {
        ApokalipsisZastroyshchika112() { super("apokalipsis_zastroyshchika", "Developer Apocalypse", "Concrete apartment towers erupt around players", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            for (EntityPlayerMP p : s.getPlayerList().getPlayers()) {
                BlockPos b = p.getPosition().add(6, 0, 6);
                for (int y = 0; y < 8; y++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2 || y == 7;
                            if (edge) {
                                boolean win = y % 2 == 1 && (dx == 0 || dz == 0) && y < 7;
                                p.world.setBlockState(b.add(dx, y, dz),
                                        win ? Blocks.GLASS.getDefaultState() : Blocks.CONCRETE.getStateFromMeta(8), 2);
                            }
                        }
                    }
                }
            }
            BurmaldaMod112.broadcast(s, new TextComponentString("\u00a76[Developer] \u00a7fNew luxury concrete tower delivered!"));
        }
    }

    private static final class YashchikPandory112 extends Debuff112 {
        YashchikPandory112() { super("yashchik_pandory", "Pandora's Box", "A guarded temple chest spawns nearby with enchanted diamond loot", true); }
        @Override public void onGroupStart(MinecraftServer s) {
            List<EntityPlayerMP> ps = s.getPlayerList().getPlayers();
            if (ps.isEmpty()) return;
            EntityPlayerMP p = ps.get(0);
            BlockPos c = p.getPosition().add(8, 0, 0);
            // Stone brick pyramid + chest (1.12.2 adaptation for Barrel/Lantern/Deepslate)
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    p.world.setBlockState(c.add(dx, 0, dz), Blocks.STONEBRICK.getDefaultState(), 2);
                }
            }
            BlockPos chestPos = c.up();
            p.world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
            p.world.setBlockState(c.add(2, 1, 2), Blocks.GLOWSTONE.getDefaultState(), 2);
            TileEntity te = p.world.getTileEntity(chestPos);
            if (te instanceof TileEntityChest) {
                TileEntityChest chest = (TileEntityChest) te;
                chest.setInventorySlotContents(0, new ItemStack(Items.DIAMOND, 6));
                chest.setInventorySlotContents(1, SoloDebuffs112.ench(Items.DIAMOND_SWORD, Enchantments.SHARPNESS, 4));
                chest.setInventorySlotContents(2, new ItemStack(Items.GOLDEN_APPLE, 3, 1));
                chest.setInventorySlotContents(3, new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                chest.setInventorySlotContents(4, new ItemStack(Items.BOW, 1));
            }
            EntityZombie cap = new EntityZombie(p.world);
            cap.setPosition(c.getX() + 0.5, c.getY() + 1, c.getZ() + 2.5);
            cap.setItemStackToSlot(EntityEquipmentSlot.HEAD, SoloDebuffs112.ench(Items.DIAMOND_HELMET, Enchantments.PROTECTION, 3));
            cap.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, SoloDebuffs112.ench(Items.DIAMOND_SWORD, Enchantments.SHARPNESS, 3));
            cap.setCustomNameTag("\u00a74\u00a7lBox Guardian");
            cap.setAlwaysRenderNameTag(true);
            p.world.spawnEntity(cap);
            BurmaldaMod112.broadcast(s, new TextComponentString(
                    "\u00a76[Pandora's Box] \u00a7fA treasure chest spawned at X=" + chestPos.getX() + " Y=" + chestPos.getY() + " Z=" + chestPos.getZ() + "!"));
        }
    }
}
