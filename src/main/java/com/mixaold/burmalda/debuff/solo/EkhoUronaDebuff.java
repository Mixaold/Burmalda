package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class EkhoUronaDebuff extends Debuff {

    // Pending echo damage: (tick to fire, amount)
    private final Queue<long[]> pending = new LinkedList<>();
    private boolean echoing = false; // prevents echo from scheduling another echo

    public EkhoUronaDebuff() {
        super("ekho_urona", "Damage Echo",
                "Took damage? In 3 seconds it strikes again",
                DebuffType.SOLO);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        pending.clear();
    }

    @Override
    public boolean onDamage(ServerPlayer player, float amount) {
        if (echoing) return false; // don't echo the echo
        long echoAt = com.mixaold.burmalda.util.BurmaldaCompat.server(player).getTickCount() + 60L;
        pending.add(new long[]{echoAt, (long)(amount * 10)});
        return false;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        long now = com.mixaold.burmalda.util.BurmaldaCompat.server(player).getTickCount();
        while (!pending.isEmpty() && pending.peek()[0] <= now) {
            long[] entry = pending.poll();
            float dmg = entry[1] / 10f;
            if (player.isAlive()) {
                echoing = true;
                com.mixaold.burmalda.util.BurmaldaCompat.damage(player, BurmaldaCompat.genericDamage(com.mixaold.burmalda.util.BurmaldaCompat.world(player)), dmg);
                echoing = false;
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.ekho_urona.hit", "§c[Damage Echo] §fThe past caught up: %s damage", dmg), true);
            }
        }
    }
}
