package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NeGlavnyyGeroyDebuff extends Debuff {

    private static final int CROWN_INTERVAL = 1200;
    private static final Random RANDOM = new Random();

    public NeGlavnyyGeroyDebuff() {
        super("ne_glavnyy_geroy", "Not the Main Character",
                "Did you think you were special?",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) { crownRandom(player); }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % CROWN_INTERVAL == 0) crownRandom(player);
    }

    private void crownRandom(ServerPlayer player) {
        List<ServerPlayer> others = new ArrayList<>();
        for (ServerPlayer p : BurmaldaCompat.server(player).getPlayerList().getPlayers()) {
            if (!p.getUUID().equals(player.getUUID())) others.add(p);
        }
        if (others.isEmpty()) return;

        ServerPlayer chosen = others.get(RANDOM.nextInt(others.size()));
        ServerLevel world = BurmaldaCompat.world(chosen);
        double x = chosen.getX(), y = chosen.getY(), z = chosen.getZ();

        chosen.addEffect(new MobEffectInstance(MobEffects.GLOWING, 600, 0));
        world.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1, z, 30, 0.5, 0.5, 0.5, 0.1);
        world.playSound(null, x, y, z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 1f, 1f);

        for (int i = 0; i < 2; i++) {
            ItemStack rocket = BurmaldaCompat.makeFireworkRocket(RANDOM.nextInt(0x1000000));
            FireworkRocketEntity firework = new FireworkRocketEntity(
                    world, x + RANDOM.nextDouble() - 0.5, y + 1, z + RANDOM.nextDouble() - 0.5, rocket);
            world.addFreshEntity(firework);
        }

        BurmaldaCompat.broadcast(BurmaldaCompat.server(player),
                BurmaldaCompat.tr("burmalda.chat.ne_glavnyy_geroy.chosen", "\u00a76\u2b50 \u00a7e%s \u00a76- The Chosen One!", chosen.getName().getString()), false);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.ne_glavnyy_geroy.not_you", "\u00a78[Hero] \u00a77That's not you."), false);
    }
}
