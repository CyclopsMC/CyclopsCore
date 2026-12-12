package org.cyclops.cyclopscore.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.material.Fluids;
import org.cyclops.cyclopscore.datastructure.Wrapper;
import org.cyclops.cyclopscore.helper.IModHelpersNeoForge;

/**
 * @author rubensworks
 */
public class HelpersNeoForgeTest {

    @GameTest
    public void testFluidTemperature(GameTestHelper helper) {
        helper.assertValueEqual(IModHelpersNeoForge.get().getFluidHelpers().getTemperature(Fluids.WATER), 300, "water");
        helper.assertValueEqual(IModHelpersNeoForge.get().getFluidHelpers().getTemperature(Fluids.LAVA), 1300, "lava");
        helper.assertValueEqual(IModHelpersNeoForge.get().getFluidHelpers().getTemperature(Fluids.EMPTY), 300, "empty defaults to water");
        helper.succeed();
    }

    @GameTest
    public void testOpenMenuRegistryFriendly(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Wrapper<RegistryFriendlyByteBuf> written = new Wrapper<>();
        IModHelpersNeoForge.get().getMinecraftHelpers().openMenuRegistryFriendly(player,
                new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory), Component.literal("test")),
                written::set);
        helper.assertTrue(written.get() != null, "Extra data writer was not called");
        helper.assertTrue(player.containerMenu instanceof ChestMenu, "Menu was not opened");
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.succeed();
    }

}
