package com.mixaold.burmalda.mixin;

//? if >=1.21.2 {
/*import com.mixaold.burmalda.debuff.solo.GoryachayaKartoshkaDebuff;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityFoodMixin {
    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void burmalda_onConsumeItem(CallbackInfo ci) {
        if (!(((Object) this) instanceof ServerPlayer)) return;
        ServerPlayer player = (ServerPlayer) (Object) this;
        ItemStack stack = player.getUseItem();
        if (GoryachayaKartoshkaDebuff.isHotPotato(stack)) {
            GoryachayaKartoshkaDebuff.onPlayerAtePotato(player);
        }
    }
}
*///? }
