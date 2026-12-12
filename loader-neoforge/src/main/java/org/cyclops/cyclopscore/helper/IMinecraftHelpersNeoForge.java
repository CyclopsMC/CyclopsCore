package org.cyclops.cyclopscore.helper;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;

import java.util.function.Consumer;

/**
 * NeoForge-specific Minecraft helpers.
 * @author rubensworks
 */
public interface IMinecraftHelpersNeoForge extends IMinecraftHelpers {

    /**
     * Open a menu for the given player,
     * like {@link #openMenu(ServerPlayer, MenuProvider, Consumer)}, but with a registry-aware buffer for the extra data.
     * @param player The player.
     * @param containerSupplier The menu provider.
     * @param extraDataWriter A writer for extra data that is sent to the client.
     */
    public void openMenuRegistryFriendly(ServerPlayer player, MenuProvider containerSupplier, Consumer<RegistryFriendlyByteBuf> extraDataWriter);

}
