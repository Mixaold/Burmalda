package com.mixaold.burmalda.sound;

import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class BurmaldaSounds {

    public static void register() {
        // Mod currently plays vanilla note-block pling; custom sound events are registered if needed.
    }

    public static void playTune(ServerPlayer player) {
        BurmaldaCompat.world(player).playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_PLING),
                SoundSource.PLAYERS,
                0.8f, 2.0f
        );
    }

    public static void playTuneAll(ServerLevel world, double x, double y, double z) {
        world.playSound(
                null, x, y, z,
                BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_PLING),
                SoundSource.PLAYERS,
                0.8f, 2.0f
        );
    }
}
