package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.monster.zombie.Zombie;
*///? } else {
import net.minecraft.world.entity.monster.Zombie;
//? }
import net.minecraft.world.item.ItemStack;

public class DublyorDebuff extends Debuff {

    private static final Random RANDOM = new Random();
    private static final int SPAWN_INTERVAL = 600; // spawn every 30 sec

    private final List<Integer> zombieIds = new ArrayList<>();

    public DublyorDebuff() {
        super("dublyor", "Doppelganger",
                "Zombie clones wearing your gear — you, but angrier",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        zombieIds.clear();
    }

    @Override
    public void onEnd(ServerPlayer player) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        for (int id : zombieIds) {
            net.minecraft.world.entity.Entity e = world.getEntity(id);
            if (e != null) BurmaldaCompat.discard(e);
        }
        zombieIds.clear();
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (ticksActive % SPAWN_INTERVAL == 0) {
            spawnDuplicate(player, com.mixaold.burmalda.util.BurmaldaCompat.world(player));
        }
    }

    private void spawnDuplicate(ServerPlayer player, ServerLevel world) {
        Zombie zombie = com.mixaold.burmalda.util.BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.ZOMBIE, world);
        if (zombie == null) return;

        double ox = (RANDOM.nextDouble() - 0.5) * 10;
        double oz = (RANDOM.nextDouble() - 0.5) * 10;
        zombie.setPos(player.getX() + ox, player.getY(), player.getZ() + oz);
        zombie.setCustomName(BurmaldaCompat.lit("§c" + player.getName().getString() + " §7(ДВОЙНИК)"));
        zombie.setCustomNameVisible(true);
        BurmaldaCompat.setGlowing(zombie, true);
        zombie.setPersistenceRequired();

        // Copy player's equipment — force 100% drop chance per slot
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                zombie.setItemSlot(slot, stack.copy());
                zombie.setDropChance(slot, 1.0f);
            }
        }

        // Strength I so it actually threatens people
        zombie.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effStrength(), Integer.MAX_VALUE, 0, false, false));

        // Target a random other player
        List<ServerPlayer> others = new ArrayList<>(com.mixaold.burmalda.util.BurmaldaCompat.server(player).getPlayerList().getPlayers());
        others.remove(player);
        if (!others.isEmpty()) zombie.setTarget(others.get(RANDOM.nextInt(others.size())));

        world.addFreshEntity(zombie);
        zombieIds.add(zombie.getId());

        // Cap at 2 active duplicates — remove oldest if over limit
        if (zombieIds.size() > 2) {
            net.minecraft.world.entity.Entity old = world.getEntity(zombieIds.remove(0));
            if (old != null) BurmaldaCompat.discard(old);
        }

        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.dublyor.spawn", "§c[Doppelganger] §fIt's here. And it's angry."), true);
    }
}
