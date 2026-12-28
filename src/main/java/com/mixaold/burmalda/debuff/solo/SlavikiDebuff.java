package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.golem.IronGolem;
*///? } else {
import net.minecraft.world.entity.animal.IronGolem;
//? }
import net.minecraft.world.entity.monster.Monster;

public class SlavikiDebuff extends Debuff {

    private static final int COUNT = 10;

    private final List<Integer> golemIds = new ArrayList<>();

    public SlavikiDebuff() {
        super("slaviki", "Slaviki",
                "Problems? They'll handle it.",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        golemIds.clear();
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);

        for (int i = 0; i < COUNT; i++) {
            IronGolem golem = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.IRON_GOLEM, world);
            if (golem == null) continue;

            double angle = (i / (double) COUNT) * Math.PI * 2;
            double ox = Math.cos(angle) * 5;
            double oz = Math.sin(angle) * 5;
            golem.setPos(player.getX() + ox, player.getY(), player.getZ() + oz);
            golem.setCustomName(BurmaldaCompat.tr("burmalda.slaviki.golem_name", "§a[Slavik]"));
            golem.setCustomNameVisible(true);
            golem.setPersistenceRequired();

            world.addFreshEntity(golem);
            golemIds.add(golem.getId());
        }

        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.slaviki.start",
                "§a[Slaviks] §fThey're here. And they've got your back."), false);
    }

    @Override
    public void onEnd(ServerPlayer player) {
        // Славики остаются навсегда
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % 5 != 0) return;

        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        List<ServerPlayer> players = com.mixaold.burmalda.util.BurmaldaCompat.server(player).getPlayerList().getPlayers();

        for (int id : golemIds) {
            net.minecraft.world.entity.Entity ge = world.getEntity(id);
            if (ge instanceof IronGolem) {
                IronGolem golem = (IronGolem) ge;
                if (golem.getTarget() instanceof ServerPlayer) {
                    golem.setTarget(null);
                }
                for (ServerPlayer p : players) {
                    if (golem.getTarget() == p) {
                        golem.setTarget(null);
                    }
                }
                if (golem.getTarget() == null || !golem.getTarget().isAlive()) {
                    world.getEntitiesOfClass(Monster.class,
                                    golem.getBoundingBox().inflate(24.0), e -> e.isAlive())
                            .stream()
                            .min(Comparator.comparingDouble(e -> e.distanceToSqr(golem)))
                            .ifPresent(golem::setTarget);
                }
            }
        }
    }
}
