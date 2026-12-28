package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MotygaSudbyDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 100;
    private static final List<Item> ALL_ITEMS = new ArrayList<>();

    private static List<Item> getAllItems() {
        if (ALL_ITEMS.isEmpty()) {
            for (Item item : BurmaldaCompat.allItems()) {
                if (BurmaldaCompat.maxStackSize(item) > 0) ALL_ITEMS.add(item);
            }
        }
        return ALL_ITEMS;
    }

    public MotygaSudbyDebuff() {
        super("motyga_sudby", "Hoe of Fate",
                "Every 5 seconds - a random item in your inventory",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        List<Item> items = getAllItems();
        if (items.isEmpty()) return;
        Item randomItem = items.get(RANDOM.nextInt(items.size()));
        int maxStack = Math.max(1, BurmaldaCompat.maxStackSize(randomItem));
        int count = maxStack == 1 ? 1 : (1 + RANDOM.nextInt(maxStack));

        ItemStack stack = new ItemStack(randomItem, count);
        String itemName = stack.getHoverName().getString();

        if (!com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).add(stack)) {
            com.mixaold.burmalda.util.BurmaldaCompat.dropItem(player, stack);
        }

        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.motyga_sudby.item", "\u00a76[Hoe of Fate] \u00a7fHere: \u00a7e%s \u00a7fx%s", itemName, count), true);
    }
}
