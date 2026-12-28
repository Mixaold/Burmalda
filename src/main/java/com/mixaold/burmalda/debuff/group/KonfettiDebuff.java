package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.Random;

public class KonfettiDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 100; // every 5 seconds

    private static ItemStack randomJunk() {
        switch (RANDOM.nextInt(10)) {
            case 0: return new ItemStack(Items.DIRT, 8);
            case 1: return new ItemStack(Items.GRAVEL, 4);
            case 2: return new ItemStack(Items.ROTTEN_FLESH, 3);
            case 3: return new ItemStack(Items.SAND, 6);
            case 4: return new ItemStack(Items.COBBLESTONE, 4);
            case 5: return new ItemStack(BurmaldaCompat.pointedDripstoneItem());
            case 6: return new ItemStack(Items.DEAD_BUSH);
            case 7: return new ItemStack(Items.BONE, 2);
            case 8: return new ItemStack(Items.FEATHER, 3);
            default: return new ItemStack(Items.PAPER, 5);
        }
    }

    public KonfettiDebuff() {
        super("konfetti", "Confetti",
                "Junk fills your inventory every 5 seconds",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ItemStack junk = randomJunk();
            if (!BurmaldaCompat.inventory(player).add(junk)) {
                BurmaldaCompat.dropItem(player, junk);
            }
        }
    }
}
