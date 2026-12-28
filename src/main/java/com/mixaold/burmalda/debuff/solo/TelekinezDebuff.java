package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.sound.BurmaldaSounds;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class TelekinezDebuff extends Debuff {

    private static final int INTERVAL = 400; // 20 seconds

    public TelekinezDebuff() {
        super("telekinez", "Telekinesis",
                "Hotbar spits out items every 20 seconds",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % INTERVAL != 0) return;

        Vec3 look = player.getViewVector(1.0f).normalize().scale(0.8);

        // Fling all hotbar items forward
        List<Integer> toFling = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (!com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i).isEmpty()) toFling.add(i);
        }
        if (toFling.isEmpty()) return;

        // Only fling 1-2 random items
        int count = Math.min(2, toFling.size());
        for (int i = 0; i < count; i++) {
            int slot = toFling.get(i);
            ItemStack stack = com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(slot).copy();
            com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(slot, ItemStack.EMPTY);

            ItemEntity entity = new ItemEntity(com.mixaold.burmalda.util.BurmaldaCompat.world(player),
                    player.getX(), player.getY() + 0.5, player.getZ(), stack);
            entity.setDeltaMovement(look.x * 2, look.y + 0.3, look.z * 2);
            com.mixaold.burmalda.util.BurmaldaCompat.world(player).addFreshEntity(entity);
        }
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.telekinez.throw", "§b[Telekinesis] §fHANDS!"), true);
        BurmaldaSounds.playTune(player);
    }
}
