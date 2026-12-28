package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.monster.skeleton.Skeleton;
*///? } else {
import net.minecraft.world.entity.monster.Skeleton;
//? }
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class KollektoryDebuff extends Debuff {

    private static final int TASK_DURATION = 600;
    private static final Random RANDOM = new Random();

    @FunctionalInterface
    private interface TaskCheck { boolean test(ServerPlayer p, boolean prevOnGround); }

    private static final class Task {
        final String id;
        final TaskCheck check;
        Task(String id, TaskCheck check) { this.id = id; this.check = check; }
    }

    private static final Task[] TASKS = {
        new Task("water",  (p, pg) -> p.isInWater()),
        new Task("lava",   (p, pg) -> p.isInLava()),
        new Task("sneak",  (p, pg) -> p.isShiftKeyDown()),
        new Task("jump",   (p, pg) -> pg && !com.mixaold.burmalda.util.BurmaldaCompat.onGround(p) && p.getDeltaMovement().y > 0),
        new Task("sky",    (p, pg) -> BurmaldaCompat.world(p).canSeeSky(p.blockPosition())),
        new Task("high",   (p, pg) -> p.getY() > 100),
        new Task("near",   KollektoryDebuff::nearOtherPlayer),
        new Task("low",    (p, pg) -> p.getY() < 30),
    };

    private int currentTask = 0;
    private boolean taskCompleted = false;
    private boolean prevOnGround = true;
    private boolean pendingDeathAnnouncement = false;
    private final List<Integer> collectorIds = new ArrayList<>();

    public KollektoryDebuff() {
        super("kollektory", "Debt Collectors",
                "Task every 30 sec. Fail it - they come for you",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        currentTask = RANDOM.nextInt(TASKS.length);
        taskCompleted = false;
        prevOnGround = com.mixaold.burmalda.util.BurmaldaCompat.onGround(player);
        pendingDeathAnnouncement = false;
        collectorIds.clear();
        giveBook(player);
        spawnCollectors(player);
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.kollektory.task", "\u00a7c[Collectors] \u00a7fTask: \u00a7f%s",
                taskText(currentTask)), false);
    }

    @Override
    public void onEnd(ServerPlayer player) { removeBook(player); }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        if (pendingDeathAnnouncement && player.isAlive() && !player.isDeadOrDying()) {
            BurmaldaNetwork.sendAnnouncement(player, "burmalda.kollektory.announce_title", "burmalda.kollektory.announce_body");
            updateBook(player);
            pendingDeathAnnouncement = false;
        }

        boolean onGround = com.mixaold.burmalda.util.BurmaldaCompat.onGround(player);
        if (!taskCompleted && TASKS[currentTask].check.test(player, prevOnGround)) {
            taskCompleted = true;
        }
        prevOnGround = onGround;

        if (ticksActive % 20 == 0) {
            int elapsed = ticksActive % TASK_DURATION;
            int remaining = (TASK_DURATION - elapsed) / 20;
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.kollektory.countdown",
                    "\u00a7c[Collectors] \u00a7f%s \u00a77- %s sec", taskText(currentTask), remaining), true);
        }

        if (ticksActive % TASK_DURATION == 0 && ticksActive > 0) {
            if (!taskCompleted) {
                if (collectorIds.size() < 40) spawnCollectors(player);
                pendingDeathAnnouncement = true;
            }
            int next = currentTask;
            if (TASKS.length > 1) {
                while (next == currentTask) next = RANDOM.nextInt(TASKS.length);
            }
            currentTask = next;
            taskCompleted = false;
            updateBook(player);
            com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.kollektory.new_task", "\u00a7c[Collectors] \u00a7fNew task: \u00a7f%s", taskText(currentTask)), false);
        }
    }

    private void spawnCollectors(ServerPlayer player) {
        ServerLevel world = BurmaldaCompat.world(player);
        for (int i = 0; i < 3; i++) {
            Skeleton skeleton = BurmaldaCompat.create(com.mixaold.burmalda.util.BurmaldaEntities.SKELETON, world);
            if (skeleton == null) continue;

            double ox = (i - 1) * 3.0;
            skeleton.setPos(player.getX() + ox, player.getY(), player.getZ() + 3);

            skeleton.setItemSlot(EquipmentSlot.HEAD,  new ItemStack(Items.NETHERITE_HELMET));
            skeleton.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            skeleton.setItemSlot(EquipmentSlot.LEGS,  new ItemStack(Items.NETHERITE_LEGGINGS));
            skeleton.setItemSlot(EquipmentSlot.FEET,  new ItemStack(Items.NETHERITE_BOOTS));

            ItemStack bow = new ItemStack(Items.BOW);
            BurmaldaCompat.enchantPower(player, bow, 5);
            skeleton.setItemSlot(EquipmentSlot.MAINHAND, bow);

            for (EquipmentSlot slot : EquipmentSlot.values()) {
                skeleton.setDropChance(slot, 0.0f);
            }

            skeleton.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effStrength(), Integer.MAX_VALUE, 2, false, false));
            skeleton.setCustomName(BurmaldaCompat.tr("burmalda.kollektory.collector_name", "\u00a7c[COLLECTOR]"));
            skeleton.setCustomNameVisible(true);
            com.mixaold.burmalda.util.BurmaldaCompat.setGlowing(skeleton, true);
            skeleton.setPersistenceRequired();
            skeleton.setTarget(player);

            world.addFreshEntity(skeleton);
            collectorIds.add(skeleton.getId());
        }
        com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.kollektory.punish", "\u00a74THEY \u00a7c- came to punish you."), true);
    }

    private static Component taskText(int index) {
        String id = TASKS[index].id;
        return BurmaldaCompat.tr("burmalda.kollektory.task." + id, id);
    }

    private static boolean nearOtherPlayer(ServerPlayer player, boolean prevOnGround) {
        for (ServerPlayer other : BurmaldaCompat.server(player).getPlayerList().getPlayers()) {
            if (!other.getUUID().equals(player.getUUID()) && other.distanceTo(player) < 3.0) return true;
        }
        return false;
    }

    private void giveBook(ServerPlayer player) { com.mixaold.burmalda.util.BurmaldaCompat.giveOrDrop(player, buildBook()); }

    private void updateBook(ServerPlayer player) {
        for (int i = 0; i < com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getContainerSize(); i++) {
            if (isCollectorBook(com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i))) {
                com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(i, buildBook());
                com.mixaold.burmalda.util.BurmaldaCompat.syncInventory(player);
                return;
            }
        }
        com.mixaold.burmalda.util.BurmaldaCompat.giveOrDrop(player, buildBook());
    }

    private void removeBook(ServerPlayer player) {
        for (int i = 0; i < com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getContainerSize(); i++) {
            if (isCollectorBook(com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).getItem(i))) {
                com.mixaold.burmalda.util.BurmaldaCompat.inventory(player).setItem(i, ItemStack.EMPTY);
                break;
            }
        }
    }

    private ItemStack buildBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        BurmaldaCompat.setCustomTagBool(book, "burmalda_collector", true);
        Component page = BurmaldaCompat.empty()
                .append(BurmaldaCompat.tr("burmalda.kollektory.book.req", "\u2620 Requirement:").withStyle(ChatFormatting.DARK_RED))
                .append(BurmaldaCompat.lit("\n\n"))
                .append(taskText(currentTask))
                .append(BurmaldaCompat.lit("\n\n"))
                .append(BurmaldaCompat.tr("burmalda.kollektory.book.time", "Time limit: 30 seconds").withStyle(ChatFormatting.DARK_GRAY))
                .append(BurmaldaCompat.lit("\n\n"))
                .append(BurmaldaCompat.tr("burmalda.kollektory.book.fail", "Fail - and they come for you.").withStyle(ChatFormatting.DARK_RED));
        BurmaldaCompat.setWrittenBook(book, "Collectors", "Collectors", Collections.singletonList(page));
        return book;
    }

    private static boolean isCollectorBook(ItemStack stack) {
        return stack.getItem() == Items.WRITTEN_BOOK && BurmaldaCompat.hasCustomTagBool(stack, "burmalda_collector");
    }
}
