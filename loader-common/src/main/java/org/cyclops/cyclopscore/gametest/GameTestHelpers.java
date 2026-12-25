package org.cyclops.cyclopscore.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestListener;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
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

    /**
     * Remove the given mock server player from the player list once the given test ends.
     * {@link GameTestHelper#makeMockServerPlayerInLevel()} never removes its players,
     * and their connections keep every packet sent to them,
     * which makes the server run out of memory after many tests.
     * @param testInfo The test that created the player.
     * @param player A mock server player created for this test.
     */
    public static void removeMockServerPlayerOnTestEnd(GameTestInfo testInfo, ServerPlayer player) {
        testInfo.addListener(new MockServerPlayerRemover(player));
    }

    public static class MockServerPlayerRemover implements GameTestListener {

        private final ServerPlayer player;

        public MockServerPlayerRemover(ServerPlayer player) {
            this.player = player;
        }

        public ServerPlayer getPlayer() {
            return player;
        }

        @Override
        public void testStructureLoaded(GameTestInfo testInfo) {
        }

        @Override
        public void testPassed(GameTestInfo testInfo, GameTestRunner runner) {
            remove();
        }

        @Override
        public void testFailed(GameTestInfo testInfo, GameTestRunner runner) {
            remove();
        }

        @Override
        public void testAddedForRerun(GameTestInfo original, GameTestInfo copy, GameTestRunner runner) {
        }

        private void remove() {
            PlayerList playerList = player.level().getServer().getPlayerList();
            if (playerList.getPlayer(player.getUUID()) == player) {
                playerList.remove(player);
            }
        }
    }

}
