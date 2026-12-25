package org.cyclops.cyclopscore.mixin;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import org.cyclops.cyclopscore.gametest.GameTestHelpers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameTestHelper.class)
public class MixinGameTestHelper {

    @Inject(method = "makeMockServerPlayerInLevel", at = @At("RETURN"), remap = false)
    private void cyclopscore$makeMockServerPlayerInLevel(CallbackInfoReturnable<ServerPlayer> cir) {
        GameTestHelpers.removeMockServerPlayerOnTestEnd(((GameTestHelper) (Object) this).testInfo, cir.getReturnValue());
    }
}
