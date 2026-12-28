package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffManager;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class GoryachayaKartoshkaDebuff extends Debuff {

    // CYCLE_TICKS = 3600, last 30 sec = ticks 3000+
    private static final int PANIC_START    = 3000; // 30 sec before end
    private static final int PANIC_INTERVAL = 100;  // broadcast every 5 sec during panic
    public static final String POTATO_TAG = "burmalda_hot_potato";

    public GoryachayaKartoshkaDebuff() {
        super("goryachaya_kartoshka", "Hot Potato",
                "Passes to others — whoever holds it last loses HP",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        givePotatoTo(player);
        BurmaldaAdvancements.trigger(player, BurmaldaAdvancements.HOT_POTATO);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.goryachaya_kartoshka.take", "§6[Hot Potato] §fPOTATO IS YOURS! THROW IT TO SOMEONE NOW"), false);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        ServerPlayer holder = findHolder(player);
        if (holder != null) {
            removePotatoFrom(holder);
            BurmaldaCompat.explode(com.mixaold.burmalda.util.BurmaldaCompat.world(holder), 
                    null, holder.getX(), holder.getY(), holder.getZ(),
                    2.0f, false);
            com.mixaold.burmalda.util.BurmaldaCompat.msg(holder, BurmaldaCompat.tr("burmalda.chat.goryachaya_kartoshka.explode", "§c[Hot Potato] §fKABOOM! The potato blew up..."), false);
            BurmaldaCompat.broadcast(com.mixaold.burmalda.util.BurmaldaCompat.server(holder), 
                    BurmaldaCompat.tr("burmalda.chat.goryachaya_kartoshka.blame", "§6[Burmalda] §e%s§f blew up the potato!", holder.getName().getString()), false);
        }
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive < PANIC_START) return;
        if (ticksActive % PANIC_INTERVAL != 0) return;

        ServerPlayer holder = findHolder(player);
        if (holder == null) return;

        BurmaldaCompat.broadcast(com.mixaold.burmalda.util.BurmaldaCompat.server(player), 
                BurmaldaCompat.tr("burmalda.chat.goryachaya_kartoshka.with", "§c[☢ Hot Potato] §fPOTATO IS WITH §e%s§f! LESS THAN 30 SECONDS!", holder.getName().getString()), false);
    }

    /** Called from PlayerEntityMixin when any player finishes eating the hot potato. */
    public static void onPlayerAtePotato(ServerPlayer player) {
        BurmaldaCompat.explode(com.mixaold.burmalda.util.BurmaldaCompat.world(player), 
                null, player.getX(), player.getY(), player.getZ(),
                3.0f, false);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.goryachaya_kartoshka.ate", "§4[Hot Potato] §cYOU ATE IT. WHY?"), false);
        BurmaldaCompat.broadcast(com.mixaold.burmalda.util.BurmaldaCompat.server(player), 
                BurmaldaCompat.tr("burmalda.chat.goryachaya_kartoshka.ate_broadcast", "§6[Burmalda] §e%s §fate the hot potato and exploded!", player.getName().getString()), false);
        DebuffManager.markDebuffFailed(com.mixaold.burmalda.util.BurmaldaCompat.server(player), "goryachaya_kartoshka");
    }

    /**
     * Called from PlayerEntityMixin whenever a player damages another player.
     * If the attacker is holding the hot potato, it jumps to the victim ("tag by touch").
     * Works regardless of who carries the debuff — it follows the ITEM, not the debuff.
     */
    public static boolean tryTransferOnHit(ServerPlayer attacker, ServerPlayer victim) {
        if (attacker == null || victim == null || attacker == victim) return false;
        for (int i = 0; i < com.mixaold.burmalda.util.BurmaldaCompat.inventory(attacker).getContainerSize(); i++) {
            ItemStack stack = com.mixaold.burmalda.util.BurmaldaCompat.inventory(attacker).getItem(i);
            if (isHotPotato(stack)) {
                com.mixaold.burmalda.util.BurmaldaCompat.inventory(attacker).setItem(i, ItemStack.EMPTY);
                com.mixaold.burmalda.util.BurmaldaCompat.inventory(victim).add(stack);
                com.mixaold.burmalda.util.BurmaldaCompat.msg(victim, BurmaldaCompat.tr("burmalda.chat.goryachaya_kartoshka.take", "§6[Hot Potato] §fPOTATO IS YOURS! THROW IT TO SOMEONE NOW"), false);
                BurmaldaCompat.broadcast(com.mixaold.burmalda.util.BurmaldaCompat.server(attacker), 
                        BurmaldaCompat.tr("burmalda.chat.goryachaya_kartoshka.passed", "§6[Hot Potato] §e%s§f passed the potato to §e%s§f!", attacker.getName().getString(), victim.getName().getString()), false);
                return true;
            }
        }
        return false;
    }

    private void givePotatoTo(ServerPlayer player) {
        ItemStack potato = new ItemStack(Items.BAKED_POTATO);
        BurmaldaCompat.setCustomName(potato, BurmaldaCompat.lit("\u00a76Hot Potato \u00a7c(TICK-TOCK)"));
        BurmaldaCompat.setCustomTagBool(potato, POTATO_TAG, true);
        com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).add(potato);
    }

    private void removePotatoFrom(ServerPlayer player) {
        for (int i = 0; i < com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getContainerSize(); i++) {
            ItemStack stack = com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i);
            if (isHotPotato(stack)) {
                com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(i, ItemStack.EMPTY);
                return;
            }
        }
    }

    /** Scans all online players to find who actually holds the potato item. */
    private ServerPlayer findHolder(ServerPlayer fallback) {
        for (ServerPlayer p : BurmaldaCompat.server(fallback).getPlayerList().getPlayers()) {
            if (hasHotPotato(p)) return p;
        }
        return null;
    }

    public static boolean isHotPotato(ItemStack stack) {
        return BurmaldaCompat.hasCustomTagBool(stack, POTATO_TAG);
    }

    private static boolean hasHotPotato(ServerPlayer player) {
        for (int i = 0; i < com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getContainerSize(); i++) {
            if (isHotPotato(com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i))) return true;
        }
        return false;
    }
}
