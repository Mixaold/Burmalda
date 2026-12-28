package com.mixaold.burmalda.debuff.group;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public class NulevayaGravitatsiyaDebuff extends Debuff {

    public NulevayaGravitatsiyaDebuff() {
        super("nulevaya_gravit", "Low Gravity",
                "Reduced gravity - everyone floats and bounces",
                DebuffType.GROUP);
    }

    private void forEachAffected(MinecraftServer server, Consumer<LivingEntity> action) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            action.accept(p);
            ServerLevel w = BurmaldaCompat.world(p);
            Vec3 pos = BurmaldaCompat.pos(p);
            AABB box = new AABB(pos.x - 48, pos.y - 32, pos.z - 48, pos.x + 48, pos.y + 32, pos.z + 48);
            for (Mob m : w.getEntitiesOfClass(Mob.class, box, LivingEntity::isAlive)) {
                action.accept(m);
            }
        }
    }

    @Override
    public void onGroupStart(MinecraftServer server) {
        forEachAffected(server, BurmaldaCompat::applyLowGravity);
        BurmaldaCompat.broadcast(server,
                BurmaldaCompat.tr("burmalda.chat.nulevaya_gravit.start",
                        "\u00a7b[Low Gravity] \u00a7fGravity drops - everyone floats!"), false);
    }

    @Override
    public void onGroupTick(MinecraftServer server, int ticksActive) {
        if (ticksActive % 20 == 0) {
            forEachAffected(server, BurmaldaCompat::applyLowGravity);
        }
    }

    @Override
    public void onGroupEnd(MinecraftServer server) {
        forEachAffected(server, BurmaldaCompat::removeLowGravity);
        BurmaldaCompat.broadcast(server,
                BurmaldaCompat.tr("burmalda.chat.nulevaya_gravit.end",
                        "\u00a7c[Low Gravity] \u00a7fGRAVITY RETURNS!"), false);
    }
}
