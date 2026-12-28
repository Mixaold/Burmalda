package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PritiyazheniDebuff extends Debuff {

    public PritiyazheniDebuff() {
        super("prityazhenie", "Attraction",
                "All ground loot flies toward you",
                DebuffType.SOLO);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % 2 != 0) return;
        AABB searchBox = com.mixaold.burmalda.util.BurmaldaCompat.aabbOfSize(com.mixaold.burmalda.util.BurmaldaCompat.pos(player), 50, 20, 50);
        List<ItemEntity> items = com.mixaold.burmalda.util.BurmaldaCompat.world(player).getEntitiesOfClass(
                ItemEntity.class, searchBox, e -> !com.mixaold.burmalda.util.BurmaldaCompat.isRemoved(e));

        Vec3 playerPos = com.mixaold.burmalda.util.BurmaldaCompat.pos(player).add(0, 0.5, 0);
        for (ItemEntity item : items) {
            Vec3 toPlayer = playerPos.subtract(com.mixaold.burmalda.util.BurmaldaCompat.pos(item)).normalize().scale(0.4);
            item.setDeltaMovement(toPlayer);
            com.mixaold.burmalda.util.BurmaldaCompat.markVelocityDirty(item);
        }
    }
}
