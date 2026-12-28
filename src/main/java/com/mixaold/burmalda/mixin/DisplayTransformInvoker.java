package com.mixaold.burmalda.mixin;

//? if >=1.20.1 {
import com.mojang.math.Transformation;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.class)
public interface DisplayTransformInvoker {
    @Invoker("setTransformation")
    void burmalda$setTransformation(Transformation transformation);

    //? if >=1.20.4 {
    @Invoker("setPosRotInterpolationDuration")
    void burmalda$setTeleportDuration(int ticks);
    //? }

    @Invoker("setBrightnessOverride")
    void burmalda$setBrightness(Brightness brightness);

    @Invoker("setViewRange")
    void burmalda$setViewRange(float range);
}
//? }
