package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.sound.BurmaldaSounds;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class DrozhaschieRukiDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 300; // 15 seconds

    public DrozhaschieRukiDebuff() {
        super("drozhaschie_ruki", "Shaking Hands",
                "Are you drunk?",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        // Snapshot all 9 hotbar slots
        List<ItemStack> hotbar = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            hotbar.add(com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i).copy());
        }
        // Shuffle and write back
        Collections.shuffle(hotbar, RANDOM);
        for (int i = 0; i < 9; i++) {
            com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(i, hotbar.get(i));
        }
        // Force inventory sync so client sees the change
        com.mixaold.burmalda.util.BurmaldaCompat.syncInventory(player);

        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.drozhaschie_ruki.shake", "§e[Shaking Hands] §fWhat's in your hands? Nobody knows."), true);
        BurmaldaSounds.playTune(player);
    }
}
