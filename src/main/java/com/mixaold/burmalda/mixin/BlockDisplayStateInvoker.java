package com.mixaold.burmalda.mixin;

//? if >=1.20.1 {
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.BlockDisplay.class)
public interface BlockDisplayStateInvoker {
    @Invoker("setBlockState")
    void burmalda$setBlockState(BlockState state);
}
//? }
