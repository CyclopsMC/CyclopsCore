package org.cyclops.cyclopscore.mixin;

import net.minecraft.server.Main;
import net.neoforged.neoforge.gametest.GameTestHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla only logs startup failures, which would make failing game test server runs exit successfully.
 */
@Mixin(Main.class)
public class MixinServerMain {

    @Inject(method = "main", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Lorg/slf4j/Marker;Ljava/lang/String;Ljava/lang/Throwable;)V", shift = At.Shift.AFTER))
    private static void onStartFailure(CallbackInfo ci) {
        if (GameTestHooks.isGametestServer()) {
            System.exit(1);
        }
    }
}
