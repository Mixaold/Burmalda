package com.mixaold.burmalda.debuff;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.util.BurmaldaLogger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public class ObshchagaLink {

    private final List<UUID> playerUuids = new ArrayList<>();
    private final UUID hostUuid;
    private final Map<UUID, List<ItemStack>> inventorySnapshots = new HashMap<>();
    private List<ItemStack> sharedState = null;
    public boolean isReplicating = false;

    public ObshchagaLink(ServerPlayer host) {
        hostUuid = host.getUUID();
        playerUuids.add(host.getUUID());
        snapshotInventory(host);
        sharedState = copyInventory(host);
        BurmaldaLogger.info("ObshchagaLink: host " + host.getName().getString());
    }

    public void addPlayer(ServerPlayer player) {
        if (playerUuids.contains(player.getUUID())) return;
        playerUuids.add(player.getUUID());
        snapshotInventory(player);
        if (sharedState != null) {
            applyStateTo(player, sharedState);
        }
        BurmaldaLogger.info("ObshchagaLink: added " + player.getName().getString());
    }

    private void snapshotInventory(ServerPlayer player) {
        inventorySnapshots.put(player.getUUID(), copyInventory(player));
    }

    private static List<ItemStack> copyInventory(ServerPlayer player) {
        List<ItemStack> copy = new ArrayList<>();
        for (int i = 0; i < com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getContainerSize(); i++) {
            copy.add(com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i).copy());
        }
        return copy;
    }

    private static void applyStateTo(ServerPlayer player, List<ItemStack> state) {
        int size = Math.min(state.size(), com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getContainerSize());
        for (int i = 0; i < size; i++) {
            com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(i, state.get(i).copy());
        }
        com.mixaold.burmalda.util.BurmaldaCompat.syncInventory(player);
    }

    public boolean contains(UUID uuid) {
        return playerUuids.contains(uuid);
    }

    public int getPlayerCount() {
        return playerUuids.size();
    }

    public List<UUID> getPlayerUuids() {
        return Collections.unmodifiableList(playerUuids);
    }

    /**
     * Called every few ticks. Detects which player changed their inventory
     * and propagates that change to all other linked players.
     */
    public void tickSync(MinecraftServer server) {
        if (isReplicating || sharedState == null) return;
        for (UUID uuid : playerUuids) {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player == null) continue;
            if (!inventoryMatchesState(player, sharedState)) {
                isReplicating = true;
                sharedState = copyInventory(player);
                for (UUID otherId : playerUuids) {
                    if (otherId.equals(uuid)) continue;
                    ServerPlayer other = server.getPlayerList().getPlayer(otherId);
                    if (other == null) continue;
                    applyStateTo(other, sharedState);
                }
                isReplicating = false;
                BurmaldaLogger.info("ObshchagaLink: synced from " + player.getName().getString());
                break; // one change per call to avoid conflicts
            }
        }
    }

    private static boolean inventoryMatchesState(ServerPlayer player, List<ItemStack> state) {
        int size = Math.min(com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getContainerSize(), state.size());
        for (int i = 0; i < size; i++) {
            ItemStack current = com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i);
            ItemStack expected = state.get(i);
            if (current.getCount() != expected.getCount()) return false;
            if (!BurmaldaCompat.isSameItemSameData(current, expected)) return false;
        }
        return true;
    }

    /**
     * Called when Общага ends.
     * Host keeps their current inventory (whatever they accumulated).
     * All non-host players get their pre-link inventory restored.
     * Pass the disconnecting player directly so their snapshot can be applied
     * even if they are already removed from the player manager.
     */
    public void restore(MinecraftServer server, ServerPlayer disconnecting) {
        isReplicating = true;
        for (UUID uuid : playerUuids) {
            if (uuid.equals(hostUuid)) continue;
            List<ItemStack> snapshot = inventorySnapshots.get(uuid);
            if (snapshot == null) continue;
            ServerPlayer player = uuid.equals(disconnecting != null ? disconnecting.getUUID() : null)
                    ? disconnecting
                    : server.getPlayerList().getPlayer(uuid);
            if (player == null) continue;
            applyStateTo(player, snapshot);
        }
        isReplicating = false;
        BurmaldaLogger.info("ObshchagaLink restored.");
    }
}
