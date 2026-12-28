package com.mixaold.burmalda.mixin;

//? if fabric && <=1.18.2 {
/*import com.mixaold.burmalda.util.BurmaldaPlatform;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerChatMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "handleChat", at = @At("HEAD"))
    private void burmalda$onChat(ServerboundChatPacket packet, CallbackInfo ci) {
        String msg = packet.getMessage();
        if (msg != null && !msg.startsWith("/") && player != null) {
            BurmaldaPlatform.fireChat(player, msg);
        }
    }
}
*///? }
