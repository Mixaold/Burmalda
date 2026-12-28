package com.mixaold.burmalda.mixin;

import net.minecraft.world.level.chunk.LinearPalette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LinearPalette.class)
public class LinearPaletteMixin<T> {

    @Shadow private T[] values;

    @Inject(method = "valueFor(I)Ljava/lang/Object;", at = @At("HEAD"), cancellable = true)
    private void safePaletteGet(int id, CallbackInfoReturnable<T> cir) {
        if (values != null && id >= values.length && values.length > 0) {
            cir.setReturnValue(values[values.length - 1]);
        }
    }
}
