package org.cyclops.cyclopscore.modcompat.forgeconfig;

import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v6.ModConfigEvents;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.logging.log4j.Level;
import org.cyclops.cyclopscore.config.ConfigHandlerFabric;
import org.cyclops.cyclopscore.config.ConfigurablePropertyData;
import org.cyclops.cyclopscore.config.ModConfigLocation;
import org.cyclops.cyclopscore.config.extendedconfig.ExtendedConfigCommon;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/**
 * @author rubensworks
 */
public class ConfigHandlerFabricHandler {

    private final ConfigHandlerFabric configHandler;

    public ConfigHandlerFabricHandler(ConfigHandlerFabric configHandler) {
        this.configHandler = configHandler;
    }

    public void onLoad(ModConfig configEvent) {
        this.configHandler.getMod().log(Level.TRACE, "Load config");
        syncProcessedConfigs(configEvent, false);
    }

    public void onReload(ModConfig configEvent) {
        this.configHandler.getMod().log(Level.TRACE, "Reload config");
        syncProcessedConfigs(configEvent, true);
    }

    /**
     * Initialize the configs by running builders through all relevant parts.
     * @param configInitializers A collection of additional initializers to run the config builders through.
     */
    public void initialize(Collection<IConfigInitializer> configInitializers) {
        ModConfigEvents.loading(this.configHandler.getMod().getModId()).register(this::onLoad);
        ModConfigEvents.reloading(this.configHandler.getMod().getModId()).register(this::onReload);

        Map<ModConfig.Type, ModConfigSpec.Builder> configBuilders = new EnumMap<>(ModConfig.Type.class);

        // Pass config builder to all configurables
        for (ExtendedConfigCommon<?, ?, ?> eConfig : this.configHandler.getConfigurables()) {
            ModConfigSpec.Builder configBuilder = configBuilders.get(ModConfig.Type.LOCAL);
            if (configBuilder == null) {
                configBuilder = new ModConfigSpec.Builder();
                configBuilders.put(ModConfig.Type.LOCAL, configBuilder);
            }
            this.configHandler.addCategory(eConfig.getConfigurableType().getCategory());

            // Save additional properties
            for (ConfigurablePropertyData configProperty : eConfig.configProperties.values()) {
                ModConfigSpec.Builder configBuilderProperty = configBuilders.get(modConfigLocationToType(configProperty.getConfigLocation()));
                if (configBuilderProperty == null) {
                    configBuilderProperty = new ModConfigSpec.Builder();
                    configBuilders.put(modConfigLocationToType(configProperty.getConfigLocation()), configBuilderProperty);
                }
                this.configHandler.getCategories().add(configProperty.getCategory());
                this.onConfigPropertyInit(configProperty, configBuilderProperty);
                if (configProperty.isCommandable()) {
                    this.configHandler.getCommandableProperties().put(configProperty.getName(), configProperty);
                }
            }
        }

        // Handle all config initializers
        for (IConfigInitializer configInitializer : configInitializers) {
            configInitializer.initializeConfig(configBuilders);
        }

        // Finalize config builders to config specs, and register them
        for (Map.Entry<ModConfig.Type, ModConfigSpec.Builder> entry : configBuilders.entrySet()) {
            ConfigRegistry.INSTANCE.register(configHandler.getMod().getModId(), entry.getKey(), entry.getValue().build());
        }
    }

    protected <T> void onConfigPropertyInit(ConfigurablePropertyData<T> configPropertyData, ModConfigSpec.Builder configBuilder) {
        configBuilder.push(configPropertyData.category);

        // Construct property for enabling the configurable
        if (configPropertyData.requiresWorldRestart) {
            configBuilder.worldRestart();
        }
        ModConfigSpec.ConfigValue<T> configProperty = configBuilder
                .comment(configPropertyData.comment)
                .translation(configPropertyData.getLanguageKey())
                .define(configPropertyData.name, configPropertyData.defaultValue);
        configPropertyData.setConfigProperty(configProperty, (newValue) -> {
            configProperty.set(newValue);
            configProperty.save();
        });

        configBuilder.pop();
    }

    /**
     * Sync the config values that were already loaded.
     * This will update the values in-game and in the config file.
     * @param config The mod config that is being loaded.
     * @param reload If we are reloading, otherwise this is an initial load.
     */
    @SuppressWarnings("unchecked")
    public void syncProcessedConfigs(ModConfig config, boolean reload) {
        for(ExtendedConfigCommon<?, ?, ?> eConfig : this.configHandler.getConfigurables()) {
            // Re-save additional properties
            for(ConfigurablePropertyData configProperty : eConfig.configProperties.values()) {
                // Only properties of the loaded config have values, others would throw.
                if (modConfigLocationToType(configProperty.getConfigLocation()) != config.getType()) {
                    continue;
                }
                configProperty.saveToField();
                eConfig.onConfigPropertyReload(configProperty, reload);
            }
        }
    }

    public static ModConfig.Type modConfigLocationToType(ModConfigLocation modConfigLocation) {
        switch (modConfigLocation) {
            case LOCAL -> {
                return ModConfig.Type.LOCAL;
            }
            case CLIENT -> {
                return ModConfig.Type.CLIENT;
            }
            case SYNCED -> {
                return ModConfig.Type.SYNCED;
            }
            case STARTUP -> {
                throw new UnsupportedOperationException("Startup is not supported yet.");
            }
        }
        return null;
    }

}
