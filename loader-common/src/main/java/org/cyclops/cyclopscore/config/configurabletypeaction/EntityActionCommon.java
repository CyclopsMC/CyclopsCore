package org.cyclops.cyclopscore.config.configurabletypeaction;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.cyclops.cyclopscore.config.ConfigHandlerCommon;
import org.cyclops.cyclopscore.config.extendedconfig.EntityConfigCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ItemConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;

/**
 * The action used for {@link ItemConfigCommon}.
 * @author rubensworks
 * @param <M> The mod type
 * @see ConfigurableTypeActionCommon
 */
public class EntityActionCommon<M extends IModBase, T extends Entity> extends ConfigurableTypeActionRegistry<EntityConfigCommon<M, T>, EntityType<T>, M> {

    @Override
    public void onRegistriesCreated(EntityConfigCommon<M, T> eConfig) {
        super.onRegistriesCreated(eConfig);

        // Create of client config, to force any listeners to be registered
        if (eConfig.getMod().getModHelpers().getMinecraftHelpers().isClientSide()) {
            eConfig.getEntityClientConfig();
        }
    }

    @Override
    public void onRegistriesFilled(EntityConfigCommon<M, T> eConfig) {
        // Register item and set creative tab.
        register(eConfig, () -> {
            this.polish(eConfig);
            eConfig.onRegistryRegistered();
            return null;
        });
    }

    @SuppressWarnings("unchecked")
    protected void polish(EntityConfigCommon<M, T> config) {
        if (config.getMod().getModHelpers().getMinecraftHelpers().isClientSide()) {
            EntityRendererProvider<T> provider = manager -> (EntityRenderer<T, ?>) config.getEntityClientConfig().getRender(manager);
            config.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.ENTITY_RENDERER, ConfigHandlerCommon.getConfigId(config), () -> provider);
        }
    }
}
