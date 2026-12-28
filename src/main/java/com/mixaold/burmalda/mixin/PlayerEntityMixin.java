package com.mixaold.burmalda.mixin;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffManager;
import com.mixaold.burmalda.debuff.solo.GoryachayaKartoshkaDebuff;
import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerEntityMixin {

    //? if >=1.21.2 {
    /*@Inject(method = "hurtServer", at = @At("TAIL"))
    private void burmalda_onDamage(net.minecraft.server.level.ServerLevel world, DamageSource source, float amount,
                                    CallbackInfoReturnable<Boolean> cir) {
    *///? } else {
    @Inject(method = "hurt", at = @At("TAIL"))
    private void burmalda_onDamage(DamageSource source, float amount,
                                    CallbackInfoReturnable<Boolean> cir) {
    //? }
        if (!cir.getReturnValueZ()) return;
        if (!(((Object) this) instanceof ServerPlayer)) return;
        ServerPlayer player = (ServerPlayer) (Object) this;

        DebuffManager.onPlayerDamaged(player, amount);

        Debuff debuff = DebuffManager.getActiveDebuff(player.getUUID());
        if (debuff != null) {
            debuff.onDamage(player, amount);
        }

        Entity attacker = source.getEntity();
        if (attacker instanceof ServerPlayer) {
            ServerPlayer attackerPlayer = (ServerPlayer) attacker;
            Debuff attackerDebuff = DebuffManager.getActiveDebuff(attackerPlayer.getUUID());
            if (attackerDebuff != null) {
                attackerDebuff.onCausedDamage(attackerPlayer);
            }
            GoryachayaKartoshkaDebuff.tryTransferOnHit(attackerPlayer, player);
        }

        if (debuff != null && "tryapichnaya_kukla".equals(debuff.getId())) {
            double dx, dz;
            if (attacker != null) {
                dx = attacker.getX() - player.getX();
                dz = attacker.getZ() - player.getZ();
            } else {
                double ang = Math.random() * Math.PI * 2.0;
                dx = Math.cos(ang);
                dz = Math.sin(ang);
            }
            //? if >=26.2 {
            /*double len = Math.sqrt(dx * dx + dz * dz);
            double nx = len > 1e-4 ? -dx / len : 0.0;
            double nz = len > 1e-4 ? -dz / len : 0.0;
            BurmaldaCompat.pushVelocity(player, nx * 1.4, 0.7, nz * 1.4);
            *///? } elif >=1.18.2 {
            player.knockback(3.5, dx, dz);
            BurmaldaCompat.pushVelocity(player, 0.0, 0.7, 0.0);
            //? } else {
            /*player.knockback(3.5f, dx, dz);
            BurmaldaCompat.pushVelocity(player, 0.0, 0.7, 0.0);
            *///? }
        }
    }

    //? if >=1.21 && <=1.21.1 {
    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void burmalda_onEatFood(CallbackInfoReturnable<ItemStack> cir) {
        if (!(((Object) this) instanceof ServerPlayer)) return;
        ServerPlayer player = (ServerPlayer) (Object) this;
        ItemStack stack = player.getUseItem();
        if (GoryachayaKartoshkaDebuff.isHotPotato(stack)) {
            GoryachayaKartoshkaDebuff.onPlayerAtePotato(player);
        }
    }
    //? } elif <=1.20.4 {
    /*@Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void burmalda_onEatFood(CallbackInfoReturnable<ItemStack> cir) {
        if (!(((Object) this) instanceof ServerPlayer)) return;
        ServerPlayer player = (ServerPlayer) (Object) this;
        ItemStack stack = player.getUseItem();
        if (GoryachayaKartoshkaDebuff.isHotPotato(stack)) {
            GoryachayaKartoshkaDebuff.onPlayerAtePotato(player);
        }
    }
    *///? }
}
