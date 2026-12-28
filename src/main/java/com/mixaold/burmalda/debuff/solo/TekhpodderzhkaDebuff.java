package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.npc.villager.Villager;
*///? } else {
import net.minecraft.world.entity.npc.Villager;
//? }

public class TekhpodderzhkaDebuff extends Debuff {

    private static final int CHAT_INTERVAL = 300; // ~15 s between useless "support" messages
    private static final Random RANDOM = new Random();

    // Per-player state (solo debuff instances are shared between players).
    private final Map<UUID, UUID> specialistByPlayer = new HashMap<>();
    private final Set<UUID> finished = new HashSet<>();

    // Pure flavor — a useless specialist who just follows you and spams the chat. No effects.
    private static final String[] CHATTER_KEYS = {
        "burmalda.chat.tekhpodderzhka.chatter.0", "burmalda.chat.tekhpodderzhka.chatter.1",
        "burmalda.chat.tekhpodderzhka.chatter.2", "burmalda.chat.tekhpodderzhka.chatter.3",
        "burmalda.chat.tekhpodderzhka.chatter.4", "burmalda.chat.tekhpodderzhka.chatter.5",
        "burmalda.chat.tekhpodderzhka.chatter.6", "burmalda.chat.tekhpodderzhka.chatter.7"
    };
    private static final String[] CHATTER_FALLBACKS = {
        "§b[Specialist] §fI see the problem. Now I don't. Now I do again. Okay, observing.",
        "§7[Ticket #48291] §fYour request is being processed. Queue position: 847.",
        "§b[Specialist] §fTry turning yourself off and on again.",
        "§7[Ticket #48291] §fPlease rate our service quality on a scale of 1 to 5.",
        "§b[Specialist] §fThat's not a bug, it's a feature. I'm serious.",
        "§7[Ticket #48291] §fRequest escalated to a senior specialist (that's still me).",
        "§b[Specialist] §fThe system is running stable. So am I — stably useless.",
        "§7[Ticket #48291] §fTicket closed automatically. The problem apparently resolved itself."
    };

    // When the specialist dies, support closes — one of these, then silence forever.
    private static final String[] DEATH_KEYS = {
        "burmalda.chat.tekhpodderzhka.death.0", "burmalda.chat.tekhpodderzhka.death.1",
        "burmalda.chat.tekhpodderzhka.death.2", "burmalda.chat.tekhpodderzhka.death.3",
        "burmalda.chat.tekhpodderzhka.death.4"
    };
    private static final String[] DEATH_FALLBACKS = {
        "§7[Support] §fThe specialist has left the chat. Your ticket was forwarded into the void.",
        "§7[Support] §fConnection to the specialist lost. Average response time: ∞.",
        "§7[Support] §fThe specialist went on lunch break. Forever.",
        "§7[Support] §fYour specialist no longer works here. Thank you for contacting us!",
        "§7[Support] §fSupport session ended with code 137. Have a nice day!"
    };

    public TekhpodderzhkaDebuff() {
        super("tekhpodderzhka", "Tech Support",
                "A specialist has been assigned. He is... present.",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        finished.remove(player.getUUID());
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        Villager villager = new Villager(com.mixaold.burmalda.util.BurmaldaEntities.VILLAGER, world);
        villager.setPosRaw(player.getX() + 1, player.getY(), player.getZ() + 1);
        BurmaldaCompat.setVillagerProfession(villager, world, "nitwit");
        villager.setCustomName(BurmaldaCompat.tr("burmalda.tekhpodderzhka.specialist_name", "§b[TECH SPEC]"));
        villager.setCustomNameVisible(true);
        villager.setPersistenceRequired();
        world.addFreshEntity(villager);
        specialistByPlayer.put(player.getUUID(), villager.getUUID());
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.tekhpodderzhka.start",
                "§b[Specialist] §fHello, I'm your specialist. Describe the problem."), false);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (finished.contains(player.getUUID())) return; // specialist dead — total silence

        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        Villager specialist = findSpecialist(world, player);

        // Death detection — once the specialist is gone, support closes for good.
        if (specialist == null) {
            if (ticksActive > 40) {
                finished.add(player.getUUID());
                int idx = RANDOM.nextInt(DEATH_KEYS.length);
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr(DEATH_KEYS[idx], DEATH_FALLBACKS[idx]), false);
                BurmaldaNetwork.sendDebuffFailed(player); // strike the debuff through
            }
            return;
        }

        // Useless specialist just trails after you...
        if (ticksActive % 10 == 0) {
            specialist.getNavigation().moveTo(player, 0.6);
            if (specialist.distanceToSqr(player) > 400) {
                specialist.setPos(player.getX() + (RANDOM.nextDouble() - 0.5) * 2, player.getY(), player.getZ() + (RANDOM.nextDouble() - 0.5) * 2);
            }
        }

        // ...and periodically spams the chat with helpful nonsense.
        if (ticksActive % CHAT_INTERVAL == 0 && ticksActive > 0) {
            int idx = RANDOM.nextInt(CHATTER_KEYS.length);
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr(CHATTER_KEYS[idx], CHATTER_FALLBACKS[idx]), false);
        }
    }

    @Override
    public void onEnd(ServerPlayer player) {
        ServerLevel world = com.mixaold.burmalda.util.BurmaldaCompat.world(player);
        Villager specialist = findSpecialist(world, player);
        if (specialist != null) {
            BurmaldaCompat.discard(specialist);
        }
        specialistByPlayer.remove(player.getUUID());
        finished.remove(player.getUUID());
    }

    private Villager findSpecialist(ServerLevel world, ServerPlayer player) {
        UUID id = specialistByPlayer.get(player.getUUID());
        if (id == null) return null;
        net.minecraft.world.entity.Entity e = world.getEntity(id);
        if (e instanceof Villager && e.isAlive()) return (Villager) e;
        return null;
    }
}
