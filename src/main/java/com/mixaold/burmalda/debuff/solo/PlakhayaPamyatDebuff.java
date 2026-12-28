package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.Collections;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class PlakhayaPamyatDebuff extends Debuff {

    private static final int INTERVAL = 900;
    private static final Random RANDOM = new Random();

    public PlakhayaPamyatDebuff() {
        super("plakhaya_pamyat", "Bad Memory",
                "Inventory shuffles every 45 seconds",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;
        for (int i = 35; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            net.minecraft.world.item.ItemStack tmp = com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i);
            com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(i, com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(j));
            com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(j, tmp);
        }
        com.mixaold.burmalda.util.BurmaldaCompat.syncInventory(player);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.plakhaya_pamyat.shuffle", "§e[Bad Memory] §fWhere did it go..."), true);
    }
}
