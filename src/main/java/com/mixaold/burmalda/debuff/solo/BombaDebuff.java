package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public class BombaDebuff extends Debuff {

    private static final int EXPLODE_AT = 3600; // exactly 3 minutes at 20 TPS
    private static final int COUNTDOWN_START = EXPLODE_AT - 200; // 10 seconds before
    private static final Random RANDOM = new Random();
    private boolean exploded = false;
    private boolean warnedThirty = false;
    private boolean warnedFifteen = false;

    public BombaDebuff() {
        super("bomba", "Timed Bomb",
                "In 3 minutes — explosion",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        exploded = false;
        warnedThirty = false;
        warnedFifteen = false;
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.bomba.start", "§c[☢ BOMB] §fTimer activated. No, you can't run."), false);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        exploded = false;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (exploded) return;

        // Ticking sound — only in the last 15 seconds, escalating
        int remaining = (EXPLODE_AT - ticksActive) / 20;
        if (ticksActive >= 3300 && ticksActive % 20 == 0) {
            float pitch  = remaining > 10 ? 0.9f : 0.6f + (float)(10 - Math.max(remaining, 0)) * 0.13f;
            float volume = remaining > 10 ? 0.7f : 0.8f + (float)(10 - Math.max(remaining, 0)) * 0.07f;
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_PLING),
                    SoundSource.PLAYERS, volume, pitch);
        }

        // Warnings
        if (ticksActive == 3000 && !warnedThirty) {
            warnedThirty = true;
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.bomba.30s", "§c[☢ BOMB] §f30 seconds remaining..."), false);
        }
        if (ticksActive == 3300 && !warnedFifteen) {
            warnedFifteen = true;
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.bomba.15s", "§c[☢ BOMB] §f15 seconds remaining..."), false);
        }

        // 10-second countdown in chat
        if (ticksActive >= COUNTDOWN_START && ticksActive < EXPLODE_AT && ticksActive % 20 == 0) {
            int seconds = (EXPLODE_AT - ticksActive) / 20;
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr(
                    "burmalda.chat.bomba.countdown", "§4[☢ BOMB] §c%s...", String.valueOf(seconds)), false);
        }

        if (ticksActive >= EXPLODE_AT && !exploded) {
            exploded = true;
            BurmaldaAdvancements.trigger(player, BurmaldaAdvancements.BOMBA_EXPLODE);
            ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
            double x = player.getX(), y = player.getY(), z = player.getZ();

            // Central mega explosion
            BurmaldaCompat.explode(world, null, x, y, z, 30.0f, true);

            // Ring of secondary explosions radiating outward
            for (int i = 0; i < 16; i++) {
                double angle = (Math.PI * 2 / 16) * i;
                double r = 10 + RANDOM.nextDouble() * 8;
                BurmaldaCompat.explode(world, null,
                        x + Math.cos(angle) * r,
                        y + (RANDOM.nextDouble() - 0.3) * 6,
                        z + Math.sin(angle) * r,
                        8.0f, true);
            }

            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.bomba.explode", "§c[☢ BOMB] §4KABOOM!!!"), false);
        }
    }
}
