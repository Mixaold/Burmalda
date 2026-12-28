package com.mixaold.burmalda.mixin;

import com.mixaold.burmalda.debuff.ClientDebuffState;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {

    //? if >=1.21.5 {
    /*@Unique
    private void burmalda$applyInvert() {
        KeyboardInput self = (KeyboardInput) (Object) this;
        net.minecraft.world.entity.player.Input pi = self.keyPresses;
        boolean fwd = pi.forward(), back = pi.backward(), left = pi.left(), right = pi.right();
        net.minecraft.world.phys.Vec2 mv = ((InputAccessorMixin) (Object) this).burmalda$getMovementVector();
        float vx = mv.x, vy = mv.y;
        if (ClientDebuffState.invertHorizontalControls()) { boolean t = left; left = right; right = t; vx = -vx; }
        if (ClientDebuffState.invertForwardBackControls()) { boolean t = fwd; fwd = back; back = t; vy = -vy; }
        self.keyPresses = new net.minecraft.world.entity.player.Input(fwd, back, left, right, pi.jump(), pi.shift(), pi.sprint());
        ((InputAccessorMixin) (Object) this).burmalda$setMovementVector(new net.minecraft.world.phys.Vec2(vx, vy));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void burmalda_invertControls(CallbackInfo ci) {
        burmalda$applyInvert();
    }
    *///? } elif >=1.21.2 {
    /*@Unique
    private void burmalda$applyInvert() {
        KeyboardInput self = (KeyboardInput) (Object) this;
        net.minecraft.world.entity.player.Input pi = self.keyPresses;
        boolean fwd = pi.forward(), back = pi.backward(), left = pi.left(), right = pi.right();
        boolean ih = ClientDebuffState.invertHorizontalControls();
        boolean iv = ClientDebuffState.invertForwardBackControls();
        if (ih) { boolean t = left; left = right; right = t; self.leftImpulse = -self.leftImpulse; }
        if (iv) { boolean t = fwd; fwd = back; back = t; self.forwardImpulse = -self.forwardImpulse; }
        if (ih || iv) {
            self.keyPresses = new net.minecraft.world.entity.player.Input(fwd, back, left, right, pi.jump(), pi.shift(), pi.sprint());
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    //? if >=1.21.4 {
    private void burmalda_invertControls(CallbackInfo ci) {
    //? } else {
    private void burmalda_invertControls(boolean slowDown, float f, CallbackInfo ci) {
    //? }
        burmalda$applyInvert();
    }
    *///? } elif >=1.18.2 {
    @Inject(method = "tick", at = @At("TAIL"))
    private void burmalda_invertControls(boolean slowDown, float f, CallbackInfo ci) {
        burmalda$invertLegacy(slowDown);
    }
    //? } else {
    /*@Inject(method = "tick", at = @At("TAIL"))
    private void burmalda_invertControls(boolean slowDown, CallbackInfo ci) {
        burmalda$invertLegacy(slowDown);
    }
    *///? }

    //? if <=1.21.1 {
    @Unique
    private void burmalda$invertLegacy(boolean slowDown) {
        KeyboardInput self = (KeyboardInput) (Object) this;
        if (ClientDebuffState.invertHorizontalControls()) {
            boolean left = self.left;
            self.left = self.right;
            self.right = left;
            float side = 0.0f;
            if (self.left)  side += 1.0f;
            if (self.right) side -= 1.0f;
            self.leftImpulse = slowDown ? side * 0.3f : side;
        }
        if (ClientDebuffState.invertForwardBackControls()) {
            boolean fwd = self.up;
            self.up = self.down;
            self.down = fwd;
            float forward = 0.0f;
            if (self.up) forward += 1.0f;
            if (self.down) forward -= 1.0f;
            self.forwardImpulse = slowDown ? forward * 0.3f : forward;
        }
    }
    //? }
}
