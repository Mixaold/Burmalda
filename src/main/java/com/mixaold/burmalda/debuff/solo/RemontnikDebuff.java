package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RemontnikDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final List<Block> BLOCKS = new ArrayList<>();

    private static List<Block> getBlocks() {
        if (BLOCKS.isEmpty()) {
            for (Block b : BurmaldaCompat.allBlocks()) {
                if (b == Blocks.AIR || b == Blocks.CAVE_AIR || b == Blocks.VOID_AIR) continue;
                if (b instanceof LiquidBlock) continue;
                if (b == Blocks.WATER || b == Blocks.LAVA) continue;
                if (b == Blocks.FIRE || b == Blocks.SOUL_FIRE) continue;
                if (b == Blocks.END_PORTAL || b == Blocks.NETHER_PORTAL || b == Blocks.END_GATEWAY) continue;
                BLOCKS.add(b);
            }
        }
        return BLOCKS;
    }

    private BlockPos lastPos = null;

    public RemontnikDebuff() {
        super("remontnik", "Fate's Repairman",
                "Block under your feet changes to a random one",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) { lastPos = player.blockPosition(); }

    @Override
    public void onEnd(ServerPlayer player) { lastPos = null; }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        BlockPos current = player.blockPosition();
        if (current.equals(lastPos)) return;
        lastPos = current;

        ServerLevel world = BurmaldaCompat.world(player);
        BlockPos below = current.below();
        if (!world.isEmptyBlock(below)) {
            List<Block> pool = getBlocks();
            if (!pool.isEmpty()) {
                world.setBlockAndUpdate(below, pool.get(RANDOM.nextInt(pool.size())).defaultBlockState());
            }
        }
    }
}
