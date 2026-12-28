package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class EffektDominoDebuff extends Debuff {

    private static final int SELF_TRIGGER_INTERVAL = 600; // 30 sec
    private static final int MAX_CHAIN_DEPTH = 8;
    private static final double CHAIN_CHANCE = 0.35;
    private static final Random RANDOM = new Random();

    private static final Set<BlockState> PROTECTED = new HashSet<>();

    static {
        PROTECTED.add(Blocks.BEDROCK.defaultBlockState());
        PROTECTED.add(Blocks.OBSIDIAN.defaultBlockState());
        PROTECTED.add(Blocks.CRYING_OBSIDIAN.defaultBlockState());
    }

    public EffektDominoDebuff() {
        super("effekt_domino", "Domino Effect",
                "Every block you break triggers its neighbors. You are the disaster.",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.effekt_domino.start",
                "§c[Domino] §fYou knocked over the first tile. Good luck."), false);
    }

    @Override
    public void onBlockBreak(ServerPlayer player, BlockPos pos, BlockState state) {
        if (isProtected(state)) return;
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        spreadDomino(world, player, pos, state.getBlock(), 0, new HashSet<>());
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % SELF_TRIGGER_INTERVAL != 0 || ticksActive == 0) return;
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);

        // Random block near player triggers spontaneously
        int ox = RANDOM.nextInt(11) - 5;
        int oy = RANDOM.nextInt(5) - 2;
        int oz = RANDOM.nextInt(11) - 5;
        BlockPos trigger = player.blockPosition().offset(ox, oy, oz);
        BlockState state = world.getBlockState(trigger);
        if (!state.isAir() && !isProtected(state)) {
            world.destroyBlock(trigger, true);
            spreadDomino(world, player, trigger, state.getBlock(), 0, new HashSet<>());
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.effekt_domino.self_trigger",
                    "§c[Domino] §fSomething just started on its own."), true);
        }
    }

    private void spreadDomino(ServerLevel world, ServerPlayer player,
                               BlockPos origin, net.minecraft.world.level.block.Block targetBlock,
                               int depth, Set<BlockPos> visited) {
        if (depth >= MAX_CHAIN_DEPTH) return;

        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);

        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();

            for (Direction dir : Direction.values()) {
                BlockPos neighbor = current.relative(dir);
                if (visited.contains(neighbor)) continue;
                if (!BurmaldaCompat.isInBuildBounds(world, neighbor)) continue;

                BlockState ns = world.getBlockState(neighbor);
                if (ns.getBlock() != targetBlock) continue;
                if (isProtected(ns)) continue;
                if (RANDOM.nextDouble() > CHAIN_CHANCE) continue;

                visited.add(neighbor);
                world.destroyBlock(neighbor, true);

                for (ServerPlayer sp : world.players()) {
                    com.mixaold.burmalda.util.BurmaldaCompat.spawnParticles(world, sp, ParticleTypes.CRIT, true,
                            neighbor.getX() + 0.5, neighbor.getY() + 0.5, neighbor.getZ() + 0.5,
                            3, 0.2, 0.2, 0.2, 0.05);
                }
                world.playSound(null, neighbor.getX(), neighbor.getY(), neighbor.getZ(),
                        com.mixaold.burmalda.util.BurmaldaCompat.soundStoneBreak(), SoundSource.BLOCKS, 0.5f,
                        0.8f + RANDOM.nextFloat() * 0.4f);

                if (visited.size() < MAX_CHAIN_DEPTH * 6) {
                    queue.add(neighbor);
                }
            }
        }
    }

    private boolean isProtected(BlockState state) {
        return state.is(Blocks.BEDROCK)
                || state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN)
                || state.is(Blocks.BARRIER);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.effekt_domino.end",
                "§c[Domino] §fThe tiles stopped falling. For now."), false);
    }
}
