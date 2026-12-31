package org.cyclops.cyclopscore.mixin;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(ServerCommonPacketListenerImpl.class)
public class MixinServerCommonPacketListenerImpl {

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void cyclopscore$send(Packet<?> packet, @Nullable ChannelFutureListener listener, CallbackInfo ci) {
        // Mock game test players never negotiate modded channels, so NeoForge would throw on any custom payload sent to them.
        if (packet instanceof ClientboundCustomPayloadPacket
                && "test-mock-player".equals(((ServerCommonPacketListenerImpl) (Object) this).getOwner().name())) {
            ci.cancel();
        }
    }
}
