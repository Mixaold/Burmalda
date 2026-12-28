package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import java.util.List;
import java.util.Random;

public class KontsertDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 40; // every 2 seconds

    private static final List<net.minecraft.sounds.SoundEvent> NOTES = java.util.Arrays.asList(
            BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_BASS),
            BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_PLING),
            BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_HARP),
            BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_GUITAR),
            BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_FLUTE),
            BurmaldaCompat.sound(SoundEvents.NOTE_BLOCK_BANJO)
    );

    public KontsertDebuff() {
        super("kontsert", "Concert",
                "Random sounds at max volume",
                DebuffType.GROUP);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        net.minecraft.sounds.SoundEvent note = NOTES.get(RANDOM.nextInt(NOTES.size()));
        float pitch = 0.5f + RANDOM.nextFloat() * 1.5f;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            com.mixaold.burmalda.util.BurmaldaCompat.world(player).playSound(null,
                    player.getX(), player.getY(), player.getZ(),
                    note, SoundSource.RECORDS, 2.0f, pitch);
        }
    }
}
