package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.sound.BurmaldaSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class TelefonistDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int INTERVAL = 900; // 45 seconds

    public TelefonistDebuff() {
        super("telefonist", "Teleporter",
                "Every 45 sec you teleport to a random player — is he happy? Doubt it",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        List<ServerPlayer> others = new ArrayList<>(com.mixaold.burmalda.util.BurmaldaCompat.server(player).getPlayerList().getPlayers());
        others.remove(player);
        if (others.isEmpty()) return;

        ServerPlayer target = others.get(RANDOM.nextInt(others.size()));
        com.mixaold.burmalda.util.BurmaldaCompat.teleport(player, com.mixaold.burmalda.util.BurmaldaCompat.server(player).getLevel(com.mixaold.burmalda.util.BurmaldaCompat.entityWorld(target).dimension()),
                target.getX(), target.getY(), target.getZ(),
                com.mixaold.burmalda.util.BurmaldaCompat.yRot(target), com.mixaold.burmalda.util.BurmaldaCompat.xRot(target));
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.telefonist.teleport", "§6[Teleporter] §fTeleported to §e%s", target.getName().getString()), false);
        BurmaldaSounds.playTune(player);
    }
}
