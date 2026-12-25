package org.cyclops.cyclopscore.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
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

    @GameTest
    public void testMockServerPlayerRemovedOnTestEnd(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        PlayerList playerList = helper.getLevel().getServer().getPlayerList();
        helper.assertTrue(playerList.getPlayer(player.getUUID()) == player, "Mock player was not added");

        GameTestHelpers.MockServerPlayerRemover remover = helper.testInfo.getListeners()
                .filter(l -> l instanceof GameTestHelpers.MockServerPlayerRemover r && r.getPlayer() == player)
                .map(l -> (GameTestHelpers.MockServerPlayerRemover) l)
                .findFirst()
                .orElseThrow(() -> helper.assertionException("No remover was registered for the mock player"));
        remover.testPassed(helper.testInfo, null);
        helper.assertTrue(playerList.getPlayer(player.getUUID()) == null, "Mock player was not removed");
        helper.succeed();
    }

}
