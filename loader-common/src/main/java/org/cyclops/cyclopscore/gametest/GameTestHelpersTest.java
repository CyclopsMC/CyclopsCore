package org.cyclops.cyclopscore.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

/**
 * @author rubensworks
 */
public class GameTestHelpersTest {

    @GameTest
    public void testMakeMockPlayerLooksSouth(GameTestHelper helper) {
        for (int i = 0; i < 10; i++) {
            Player player = GameTestHelpers.makeMockPlayer(helper, GameType.SURVIVAL);
            helper.assertValueEqual(player.getYRot(), 0F, "yaw");
            helper.assertValueEqual(player.getXRot(), 0F, "pitch");
        }
        helper.succeed();
    }

}
