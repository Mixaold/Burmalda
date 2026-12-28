package com.mixaold.burmalda.mixin;

import com.mixaold.burmalda.debuff.ClientDebuffState;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public class MouseMixin {

    private static InputConstants.Key swapped(InputConstants.Key key) {
        int code = key.getValue();
        if (code == 0) return InputConstants.Type.MOUSE.getOrCreate(1);
        if (code == 1) return InputConstants.Type.MOUSE.getOrCreate(0);
        return key;
    }

    //? if >=1.21.9 {
    /*@Redirect(method = "onButton",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"))
    private void burmalda_swapMouseButtons(InputConstants.Key key, boolean pressed) {
        KeyMapping.set(ClientDebuffState.swapMouseButtons() ? swapped(key) : key, pressed);
    }

    @Redirect(method = "onButton",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/client/KeyMapping;click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"))
    private void burmalda_swapMouseButtonsOnPress(InputConstants.Key key) {
        KeyMapping.click(ClientDebuffState.swapMouseButtons() ? swapped(key) : key);
    }
    *///? } else {
    @Redirect(method = "onPress",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"))
    private void burmalda_swapMouseButtons(InputConstants.Key key, boolean pressed) {
        KeyMapping.set(ClientDebuffState.swapMouseButtons() ? swapped(key) : key, pressed);
    }

    @Redirect(method = "onPress",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/client/KeyMapping;click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"))
    private void burmalda_swapMouseButtonsOnPress(InputConstants.Key key) {
        KeyMapping.click(ClientDebuffState.swapMouseButtons() ? swapped(key) : key);
    }
    //? }
}
