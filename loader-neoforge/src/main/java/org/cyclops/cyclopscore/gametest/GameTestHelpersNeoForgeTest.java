package org.cyclops.cyclopscore.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Consumer;

/**
 * @author rubensworks
 */
public class GameTestHelpersNeoForgeTest {

    @GameTest
    public void testMockServerPlayerIgnoresUnnegotiatedPayloads(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        UnnegotiatedPayload payload = new UnnegotiatedPayload();

        PacketDistributor.sendToPlayer(player, payload);
        PacketDistributor.sendToAllPlayers(payload);
        PacketDistributor.sendToPlayersInDimension(helper.getLevel(), payload);
        player.connection.send(new ClientboundCustomPayloadPacket(payload));

        helper.succeed();
    }

    @GameTest
    public void testMockServerPlayerRemovedWhileBroadcastingOnLogout(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        PlayerList playerList = helper.getLevel().getServer().getPlayerList();

        // Mods such as Mekanism broadcast to all players on logout, while the leaving player is still in the player list.
        Consumer<PlayerEvent.PlayerLoggedOutEvent> listener = event -> {
            if (event.getEntity() == player) {
                PacketDistributor.sendToAllPlayers(new UnnegotiatedPayload());
            }
        };
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, listener);
        try {
            playerList.remove(player);
        } finally {
            NeoForge.EVENT_BUS.unregister(listener);
        }

        helper.assertTrue(playerList.getPlayer(player.getUUID()) == null, "Mock player was not removed");
        helper.succeed();
    }

    private record UnnegotiatedPayload() implements CustomPacketPayload {
        private static final Type<UnnegotiatedPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("cyclopscore", "test_unnegotiated"));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

}
