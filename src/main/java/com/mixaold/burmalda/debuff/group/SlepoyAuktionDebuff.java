package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SlepoyAuktionDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    // Snapshot of inventories before swap
    private final List<List<ItemStack>> snapshots = new ArrayList<>();
    private final List<ServerPlayer> swapped = new ArrayList<>();

    public SlepoyAuktionDebuff() {
        super("slepoy_auktsion", "Blind Auction",
                "All player inventories are shuffled",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.size() < 2) return;

        // Snapshot
        snapshots.clear();
        swapped.clear();
        for (ServerPlayer p : players) {
            List<ItemStack> snap = new ArrayList<>();
            for (int i = 0; i < com.mixaold.burmalda.util.BurmaldaCompat.inventory(p).getContainerSize(); i++) {
                snap.add(com.mixaold.burmalda.util.BurmaldaCompat.inventory(p).getItem(i).copy());
            }
            snapshots.add(snap);
            swapped.add(p);
        }

        // Shuffle inventories
        List<List<ItemStack>> shuffled = new ArrayList<>(snapshots);
        Collections.shuffle(shuffled, RANDOM);

        for (int i = 0; i < swapped.size(); i++) {
            ServerPlayer p = swapped.get(i);
            List<ItemStack> newInv = shuffled.get(i);
            for (int j = 0; j < Math.min(com.mixaold.burmalda.util.BurmaldaCompat.inventory(p).getContainerSize(), newInv.size()); j++) {
                com.mixaold.burmalda.util.BurmaldaCompat.inventory(p).setItem(j, newInv.get(j).copy());
            }
        }

        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.slepoy_auktsion.start", "§5[Blind Auction] §fAll inventories shuffled. Those aren't your items."), false);

        // Signal clients that this debuff executed instantly — gray out HUD panel
        for (ServerPlayer p : players) {
            BurmaldaNetwork.sendGroupDebuffDone(p);
        }
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        // Restore original inventories
        for (int i = 0; i < swapped.size(); i++) {
            ServerPlayer p = server.getPlayerList().getPlayer(swapped.get(i).getUUID());
            if (p == null) continue;
            List<ItemStack> snap = snapshots.get(i);
            for (int j = 0; j < Math.min(com.mixaold.burmalda.util.BurmaldaCompat.inventory(p).getContainerSize(), snap.size()); j++) {
                com.mixaold.burmalda.util.BurmaldaCompat.inventory(p).setItem(j, snap.get(j).copy());
            }
        }
        snapshots.clear();
        swapped.clear();
        BurmaldaCompat.broadcast(server, 
                BurmaldaCompat.tr("burmalda.chat.slepoy_auktsion.end", "§a[Blind Auction] §fInventories restored."), false);
    }
}
