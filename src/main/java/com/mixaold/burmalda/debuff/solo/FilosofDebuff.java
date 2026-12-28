package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import java.util.Random;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class FilosofDebuff extends Debuff {

    private static final int FREEZE_INTERVAL = 400;
    private static final int FREEZE_DURATION = 80;
    private static final Random RANDOM = new Random();

    private static final String[] PHRASES = {
        "burmalda.filosof.phrase.0",
        "burmalda.filosof.phrase.1",
        "burmalda.filosof.phrase.2",
        "burmalda.filosof.phrase.3",
        "burmalda.filosof.phrase.4",
        "burmalda.filosof.phrase.5",
        "burmalda.filosof.phrase.6",
        "burmalda.filosof.phrase.7",
        "burmalda.filosof.phrase.8",
        "burmalda.filosof.phrase.9",
        "burmalda.filosof.phrase.10"
    };

    private int frozenTicks = 0;

    public FilosofDebuff() {
        super("filosof", "Philosopher",
                "Every 20 seconds — an existential question",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        frozenTicks = 0;
    }

    @Override
    public void onEnd(ServerPlayer player) {
        frozenTicks = 0;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % FREEZE_INTERVAL == 0) {
            frozenTicks = FREEZE_DURATION;
            String phrase = PHRASES[RANDOM.nextInt(PHRASES.length)];
            BurmaldaNetwork.sendAnnouncement(player, "burmalda.debuff.filosof.name", phrase, true);
        }

        if (frozenTicks > 0) {
            frozenTicks--;
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(0, v.y, 0);
            com.mixaold.burmalda.util.BurmaldaCompat.markVelocityDirty(player);
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
        }
    }
}
