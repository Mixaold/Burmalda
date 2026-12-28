package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;

public class NetDebuff extends Debuff {

    private static final int FREEZE_DURATION = 60;

    private int frozenTicks = 0;
    private boolean prevOnGround = true;
    private AbstractContainerMenu prevScreenHandler = null;

    public NetDebuff() {
        super("net", "No",
                "Jumped? Nope. Opened chest? Nope. No.",
                DebuffType.SOLO);
    }

    @Override
    public void onStart(ServerPlayer player) {
        frozenTicks = 0;
        prevOnGround = com.mixaold.burmalda.util.BurmaldaCompat.onGround(player);
        prevScreenHandler = player.containerMenu;
    }

    @Override
    public void onEnd(ServerPlayer player) {
        frozenTicks = 0;
        prevScreenHandler = null;
    }

    @Override
    public void onCausedDamage(ServerPlayer attacker) {
        trigger();
    }

    /** Called from BurmaldaMod when player places a block while this debuff is active. */
    public void triggerExternal() {
        trigger();
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        boolean onGround = com.mixaold.burmalda.util.BurmaldaCompat.onGround(player);
        Vec3 vel = player.getDeltaMovement();

        // Jump detection
        if (prevOnGround && !onGround && vel.y > 0) {
            trigger();
        }
        prevOnGround = onGround;

        // Block inventory open detection (chest, furnace, crafting table, etc.)
        AbstractContainerMenu current = player.containerMenu;
        if (current != prevScreenHandler && !(current instanceof InventoryMenu)) {
            trigger();
        }
        prevScreenHandler = current;

        // Apply freeze
        if (frozenTicks > 0) {
            frozenTicks--;
            // Slowness 127 stops horizontal movement completely on the client side
            player.addEffect(new MobEffectInstance(com.mixaold.burmalda.util.BurmaldaCompat.effSlowness(), 2, 127, false, false, false));
            player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
            com.mixaold.burmalda.util.BurmaldaCompat.markVelocityDirty(player);
            if (frozenTicks % 20 == 0 && frozenTicks > 0) {
                com.mixaold.burmalda.util.BurmaldaCompat.msg(player, BurmaldaCompat.tr("burmalda.chat.net.countdown", "§c[No] §f%s sec...", frozenTicks / 20), true);
            }
        }
    }

    private void trigger() {
        frozenTicks = FREEZE_DURATION;
    }
}
