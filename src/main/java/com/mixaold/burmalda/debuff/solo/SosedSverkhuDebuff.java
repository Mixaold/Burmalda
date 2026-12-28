package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Blocks;

public class SosedSverkhuDebuff extends Debuff {

    private static final int ACTIVITY_INTERVAL = 300; // 15 sec
    private static final int FOOTSTEP_INTERVAL = 160;  // 8 sec
    private static final Random RANDOM = new Random();

    // Activities: 0=drilling, 1=furniture, 2=party, 3=repair(anvil)
    private int nextActivity = 0;

    public SosedSverkhuDebuff() {
        super("sosed_sverhu", "Upstairs Neighbor",
                "Dana lives above you. He has no quiet hours.",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        nextActivity = RANDOM.nextInt(4);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.sosed_sverhu.start",
                "§c[Сосед сверху] §fНад вами живёт Даня."), false);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);

        // Ambient footsteps
        if (ticksActive % FOOTSTEP_INTERVAL == 0) {
            world.playSound(null, player.getX(), player.getY() + 4, player.getZ(),
                    com.mixaold.burmalda.util.BurmaldaCompat.soundWoodStep(), SoundSource.BLOCKS, 1.2f, 0.8f);
            world.playSound(null, player.getX() + RANDOM.nextDouble() * 2 - 1, player.getY() + 4,
                    player.getZ() + RANDOM.nextDouble() * 2 - 1,
                    com.mixaold.burmalda.util.BurmaldaCompat.soundWoodStep(), SoundSource.BLOCKS, 1.0f, 0.9f);
            world.playSound(null, player.getX(), player.getY() + 4, player.getZ(),
                    com.mixaold.burmalda.util.BurmaldaCompat.soundWoodStep(), SoundSource.BLOCKS, 0.8f, 1.0f);
        }

        // Warning 1 sec before activity
        if (ticksActive % ACTIVITY_INTERVAL == ACTIVITY_INTERVAL - 20) {
            spawnWarning(world, player);
        }

        // Main activity
        if (ticksActive % ACTIVITY_INTERVAL == 0 && ticksActive > 0) {
            doActivity(world, player, nextActivity);
            nextActivity = RANDOM.nextInt(4);
        }
    }

    private void spawnWarning(ServerLevel world, ServerPlayer player) {
        for (int i = 0; i < 6; i++) {
            double ox = (RANDOM.nextDouble() - 0.5) * 2;
            double oz = (RANDOM.nextDouble() - 0.5) * 2;
            for (ServerPlayer sp : world.players()) {
                com.mixaold.burmalda.util.BurmaldaCompat.spawnParticles(world, sp, ParticleTypes.CRIT, true,
                        player.getX() + ox, player.getY() + 6, player.getZ() + oz,
                        1, 0.1, 0.0, 0.1, 0.0);
            }
        }
    }

    private void doActivity(ServerLevel world, ServerPlayer player, int activity) {
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        switch (activity) {
            case 0: // Drilling — gravel column
                world.playSound(null, px, py + 6, pz,
                        com.mixaold.burmalda.util.BurmaldaCompat.soundGravelBreak(), SoundSource.BLOCKS, 2.0f, 0.7f);
                for (int i = 0; i < 3 + RANDOM.nextInt(3); i++) {
                    double ox = (RANDOM.nextDouble() - 0.5) * 1.5;
                    double oz = (RANDOM.nextDouble() - 0.5) * 1.5;
                    FallingBlockEntity gravel = BurmaldaCompat.spawnFallingBlock(world,
                            BurmaldaCompat.blockPos(px + ox, py + 6, pz + oz),
                            Blocks.GRAVEL.defaultBlockState());
                    gravel.setDeltaMovement(0, -0.3, 0);
                }
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.sosed_sverhu.drill",
                        "§8[Даня] §fПробую дырку. Буквально."), true);
                break;
            case 1: // Moving furniture — sand cluster
                world.playSound(null, px, py + 6, pz,
                        com.mixaold.burmalda.util.BurmaldaCompat.soundStoneBreak(), SoundSource.BLOCKS, 2.0f, 0.4f);
                for (int i = 0; i < 6; i++) {
                    double ox = (RANDOM.nextDouble() - 0.5) * 3;
                    double oz = (RANDOM.nextDouble() - 0.5) * 3;
                    FallingBlockEntity sand = BurmaldaCompat.spawnFallingBlock(world,
                            BurmaldaCompat.blockPos(px + ox, py + 5, pz + oz),
                            Blocks.SAND.defaultBlockState());
                    sand.setDeltaMovement(ox * 0.05, -0.2, oz * 0.05);
                }
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.sosed_sverhu.furniture",
                        "§8[Даня] §fПередвигаю диван. Чуть-чуть."), true);
                break;
            case 2: // Party — glass bottles
                world.playSound(null, px, py + 6, pz,
                        BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_BELL), SoundSource.BLOCKS, 2.0f, 1.2f);
                for (ServerPlayer sp : world.players()) {
                    BurmaldaCompat.spawnParticles(world, sp, BurmaldaCompat.sporeParticle(), true,
                            px, py + 5, pz, 20, 1.5, 0.5, 1.5, 0.02);
                }
                // Drop several glass bottles
                for (int i = 0; i < 4 + RANDOM.nextInt(3); i++) {
                    double ox = (RANDOM.nextDouble() - 0.5) * 3;
                    double oz = (RANDOM.nextDouble() - 0.5) * 3;
                    net.minecraft.world.entity.item.ItemEntity bottle = new net.minecraft.world.entity.item.ItemEntity(
                            world, px + ox, py + 5, pz + oz,
                            new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
                    bottle.setDeltaMovement(ox * 0.1, 0.1, oz * 0.1);
                    world.addFreshEntity(bottle);
                }
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.sosed_sverhu.party",
                        "§8[Даня] §fПятница!"), true);
                break;
            case 3: // Repair — anvil
                world.playSound(null, px, py + 7, pz,
                        com.mixaold.burmalda.util.BurmaldaCompat.soundAnvilPlace(), SoundSource.BLOCKS, 3.0f, 0.6f);
                for (ServerPlayer sp : world.players()) {
                    BurmaldaCompat.spawnParticles(world, sp, ParticleTypes.CRIT, true,
                            px, py + 7, pz, 12, 0.3, 0.1, 0.3, 0.1);
                }
                // Spawn falling anvil
                FallingBlockEntity anvil = BurmaldaCompat.spawnFallingBlock(world,
                        BurmaldaCompat.blockPos(px, py + 7, pz),
                        Blocks.ANVIL.defaultBlockState());
                anvil.setDeltaMovement(0, -0.5, 0);
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.sosed_sverhu.anvil",
                        "§c[Даня] §fОй."), false);
                break;
            default:
                break;
        }

        // Every 3rd activity: water spill
        if (RANDOM.nextInt(3) == 0) {
            BlockPos waterPos = BurmaldaCompat.blockPos(px, py + 3, pz);
            if (BurmaldaCompat.isInBuildBounds(world, waterPos) && world.isEmptyBlock(waterPos)) {
                world.setBlockAndUpdate(waterPos, Blocks.WATER.defaultBlockState());
                // Schedule removal after 2 sec (40 ticks) — done manually via a delayed task flag
                // We just place it; it'll flow. In 40 ticks onPlayerTick will clean if needed.
                // For simplicity: leave water as is (it flows and then player can deal with it)
            }
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.sosed_sverhu.water",
                    "§b[Даня] §fПролил чай. Щас уберу."), true);
        }
    }

    @Override
    public void onEnd(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.sosed_sverhu.end",
                "§c[Сосед сверху] §fДаня ушёл. Тишина."), false);
    }
}
