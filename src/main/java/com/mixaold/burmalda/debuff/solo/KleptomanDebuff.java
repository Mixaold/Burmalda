package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class KleptomanDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 800; // 40 seconds

    public KleptomanDebuff() {
        super("kleptoman", "Kleptomaniac",
                "You steal from yourself and give to others",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        List<ServerPlayer> others = new ArrayList<>(com.mixaold.burmalda.util.BurmaldaCompat.server(player).getPlayerList().getPlayers());
        others.remove(player);
        if (others.isEmpty()) return;

        // Pick a random non-empty slot
        List<Integer> nonEmpty = new ArrayList<>();
        for (int i = 0; i < 36; i++) {
            if (!com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i).isEmpty()) nonEmpty.add(i);
        }
        if (nonEmpty.isEmpty()) return;

        int slot = nonEmpty.get(RANDOM.nextInt(nonEmpty.size()));
        ItemStack stolen = com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(slot).copy();
        com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(slot, ItemStack.EMPTY);

        ServerPlayer target = others.get(RANDOM.nextInt(others.size()));
        ItemEntity entity = new ItemEntity(com.mixaold.burmalda.util.BurmaldaCompat.world(target),
                target.getX(), target.getY() + 0.5, target.getZ(), stolen);
        com.mixaold.burmalda.util.BurmaldaCompat.world(target).addFreshEntity(entity);

        BurmaldaAdvancements.trigger(player, BurmaldaAdvancements.KLEPTO_VICTIM);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.kleptoman.steal", "§c[Kleptomaniac] §f«%s» flew to §e%s", stolen.getHoverName().getString(), target.getName().getString()), false);
    }
}
