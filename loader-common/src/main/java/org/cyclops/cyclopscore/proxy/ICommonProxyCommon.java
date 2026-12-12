package org.cyclops.cyclopscore.proxy;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.cyclopscore.network.IPacketHandler;


/**
 * Interface for common proxies.
 * @author rubensworks
 */
public interface ICommonProxyCommon {

    /**
     * @return The mod for this proxy.
     */
    public IModBase getMod();

    /**
     * Register a block entity renderer.
     * This must be called before {@link #registerRenderers()}, e.g. from ExtendedConfig#onRegistryRegistered.
     * @param blockEntityType The block entity type.
     * @param rendererFactory The block entity render factory.
     * @param <T> The block entity type.
     */
    public <T extends BlockEntity, S extends BlockEntityRenderState> void registerRenderer(BlockEntityType<? extends T> blockEntityType, BlockEntityRendererProvider<T, S> rendererFactory);

    /**
     * Register renderers.
     * This is called while the client block entity renderer registry can be modified.
     */
    public void registerRenderers();

    /**
     * Register tick handlers.
     */
    public void registerTickHandlers();

    /**
     * Register the event hooks
     */
    public void registerEventHooks();

    public void registerPackets(IPacketHandler packetHandler);

}
