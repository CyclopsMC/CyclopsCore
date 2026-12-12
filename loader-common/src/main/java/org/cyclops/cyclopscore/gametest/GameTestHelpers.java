package org.cyclops.cyclopscore.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

/**
 * Helpers for writing game tests.
 * @author rubensworks
 */
public class GameTestHelpers {

    /**
     * Create a mock player that looks straight ahead, towards the south.
     * {@link GameTestHelper#makeMockPlayer(GameType)} gives players a random yaw,
     * which makes tests that depend on the player's view direction fail at random.
     * @param helper The game test helper.
     * @param gameType The game type of the player.
     * @return A mock player.
     */
    public static Player makeMockPlayer(GameTestHelper helper, GameType gameType) {
        Player player = helper.makeMockPlayer(gameType);
        player.setYRot(0);
        player.setXRot(0);
        return player;
    }

}
