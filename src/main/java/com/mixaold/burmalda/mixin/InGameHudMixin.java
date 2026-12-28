package com.mixaold.burmalda.mixin;

import com.mixaold.burmalda.debuff.ClientDebuffState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///? } elif >=26.1 {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///? } elif >=1.21.6 {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///? } elif >=1.21 {
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
//? } elif >=1.20.1 {
/*import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
*///? } else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Gui;
*///? }

//? if >=26.3 {
/*@Mixin(Hud.class)
*///? } else {
@Mixin(Gui.class)
//? }
public class InGameHudMixin {

    //? if >=26.4 {
    /*@Inject(method = "extractItemHotbar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideHotbar(GuiGraphicsExtractor context, CallbackInfo ci) {
        if (ClientDebuffState.hideHotbar()) ci.cancel();
    }

    @Inject(method = "extractPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideStatusBars(GuiGraphicsExtractor context, CallbackInfo ci) {
        if (ClientDebuffState.hideHealth()) ci.cancel();
    }

    @Inject(method = "willPrioritizeExperienceInfo", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideXpBar(CallbackInfoReturnable<Boolean> cir) {
        if (ClientDebuffState.hideXpBar()) cir.setReturnValue(false);
    }
    *///? } elif >=26.1 {
    /*@Inject(method = "extractItemHotbar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideHotbar(GuiGraphicsExtractor context, net.minecraft.client.DeltaTracker tickCounter, CallbackInfo ci) {
        if (ClientDebuffState.hideHotbar()) ci.cancel();
    }

    @Inject(method = "extractPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideStatusBars(GuiGraphicsExtractor context, CallbackInfo ci) {
        if (ClientDebuffState.hideHealth()) ci.cancel();
    }

    @Inject(method = "willPrioritizeExperienceInfo", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideXpBar(CallbackInfoReturnable<Boolean> cir) {
        if (ClientDebuffState.hideXpBar()) cir.setReturnValue(false);
    }
    *///? } elif >=1.21.6 {
    /*@Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideHotbar(GuiGraphics context, DeltaTracker tickCounter, CallbackInfo ci) {
        if (ClientDebuffState.hideHotbar()) ci.cancel();
    }

    @Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideStatusBars(GuiGraphics context, CallbackInfo ci) {
        if (ClientDebuffState.hideHealth()) ci.cancel();
    }

    @Inject(method = "willPrioritizeExperienceInfo", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideXpBar(CallbackInfoReturnable<Boolean> cir) {
        if (ClientDebuffState.hideXpBar()) cir.setReturnValue(false);
    }
    *///? } elif >=1.21 {
    @Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideHotbar(GuiGraphics context, DeltaTracker tickCounter, CallbackInfo ci) {
        if (ClientDebuffState.hideHotbar()) ci.cancel();
    }

    @Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideStatusBars(GuiGraphics context, CallbackInfo ci) {
        if (ClientDebuffState.hideHealth()) ci.cancel();
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideXpBar(GuiGraphics context, int x, CallbackInfo ci) {
        if (ClientDebuffState.hideXpBar()) ci.cancel();
    }
    //? } elif >=1.20.1 {
    /*@Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideHotbar(float partialTick, GuiGraphics context, CallbackInfo ci) {
        if (ClientDebuffState.hideHotbar()) ci.cancel();
    }

    @Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideStatusBars(GuiGraphics context, CallbackInfo ci) {
        if (ClientDebuffState.hideHealth()) ci.cancel();
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideXpBar(GuiGraphics context, int x, CallbackInfo ci) {
        if (ClientDebuffState.hideXpBar()) ci.cancel();
    }
    *///? } else {
    /*@Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideHotbar(float partialTick, PoseStack context, CallbackInfo ci) {
        if (ClientDebuffState.hideHotbar()) ci.cancel();
    }

    @Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideStatusBars(PoseStack context, CallbackInfo ci) {
        if (ClientDebuffState.hideHealth()) ci.cancel();
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void burmalda_hideXpBar(PoseStack context, int x, CallbackInfo ci) {
        if (ClientDebuffState.hideXpBar()) ci.cancel();
    }
    *///? }
}
