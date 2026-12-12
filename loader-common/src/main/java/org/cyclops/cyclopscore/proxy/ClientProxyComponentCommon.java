package org.cyclops.cyclopscore.proxy;

import com.google.common.collect.Maps;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.apache.logging.log4j.Level;
import org.cyclops.cyclopscore.network.IPacketHandler;

import java.util.Map;
import java.util.Objects;

/**
 * Base proxy for the client side.
 *
 * @author rubensworks
 *
 */
public abstract class ClientProxyComponentCommon extends CommonProxyComponentCommon implements ICommonProxyCommon, IClientProxyCommon {

    private final CommonProxyComponentCommon commonProxyComponent;
    protected final Map<BlockEntityType, BlockEntityRendererProvider> blockEntityRenderers = Maps.newHashMap();
    private final KeyMapping.Category mainKeyCategory;
    private boolean renderersRegistered = false;

    public ClientProxyComponentCommon(CommonProxyComponentCommon commonProxyComponent) {
        this.commonProxyComponent = commonProxyComponent;
        this.mainKeyCategory = new KeyMapping.Category(Identifier.fromNamespaceAndPath(commonProxyComponent.getMod().getModId(), "main"));
    }

    public CommonProxyComponentCommon getCommonProxyComponent() {
        return commonProxyComponent;
    }

    public Map<BlockEntityType, BlockEntityRendererProvider> getBlockEntityRenderers() {
        return blockEntityRenderers;
    }

    @Override
    public KeyMapping.Category getMainKeyCategory() {
        return mainKeyCategory;
    }

    @Override
    public <T extends BlockEntity, S extends BlockEntityRenderState> void registerRenderer(BlockEntityType<? extends T> blockEntityType, BlockEntityRendererProvider<T, S> rendererFactory) {
        if (renderersRegistered) {
            throw new IllegalStateException(String.format("Attempted to register a renderer for block entity type %s after renderers were registered. Call registerRenderer from ExtendedConfig#onRegistryRegistered instead.", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntityType)));
        }
        blockEntityRenderers.put(blockEntityType, rendererFactory);
    }

    @Override
    public void registerRenderers() {
        renderersRegistered = true;
        // Special BlockEntity renderers
        for (Map.Entry<BlockEntityType, BlockEntityRendererProvider> entry : blockEntityRenderers.entrySet()) {
            Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(entry.getKey())), entry.getValue());
            getMod().getLoggerHelper().log(Level.TRACE, String.format("Registered %s special renderer %s", entry.getKey(), entry.getValue()));
        }
    }

    @Override
    public void registerTickHandlers() {
        commonProxyComponent.registerTickHandlers();
        getMod().getLoggerHelper().log(Level.TRACE, "Registered tick handlers");
    }

    @Override
    public void registerEventHooks() {
        commonProxyComponent.registerEventHooks();
        getMod().getLoggerHelper().log(Level.TRACE, "Registered event hooks");
    }

    @Override
    public void registerPackets(IPacketHandler packetHandler) {
        commonProxyComponent.registerPackets(packetHandler);
        getMod().getLoggerHelper().log(Level.TRACE, "Registered packet handlers");
    }
}
