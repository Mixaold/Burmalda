package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class KvantovyRyukzakDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 600; // 30 seconds

    public KvantovyRyukzakDebuff() {
        super("kvantovy_ryukzak", "Quantum Backpack",
                "Items teleport to other players",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        List<ServerPlayer> others = new ArrayList<>(com.mixaold.burmalda.util.BurmaldaCompat.server(player).getPlayerList().getPlayers());
        others.remove(player);
        if (others.isEmpty()) return;

        ServerPlayer target = others.get(RANDOM.nextInt(others.size()));

        // Take up to 3 random items from player's main inventory
        int stolen = 0;
        for (int i = 0; i < 36 && stolen < 3; i++) {
            ItemStack stack = com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i);
            if (stack.isEmpty()) continue;
            ItemStack drop = stack.copy();
            com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(i, ItemStack.EMPTY);
            // Spawn as item entity near target
            ItemEntity item = new ItemEntity(com.mixaold.burmalda.util.BurmaldaCompat.world(target),
                    target.getX(), target.getY() + 0.5, target.getZ(), drop);
            com.mixaold.burmalda.util.BurmaldaCompat.world(target).addFreshEntity(item);
            stolen++;
        }

        if (stolen > 0) {
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.kvantovy_ryukzak.steal", "§c[Quantum Backpack] §f%s item(s) flew to §e%s", stolen, target.getName().getString()), false);
            com.mixaold.burmalda.util.BurmaldaCompat.msg(target, BurmaldaCompat.tr("burmalda.chat.kvantovy_ryukzak.receive", "§c[Quantum Backpack] §fItems appeared near you!"), false);
        }
    }
}
