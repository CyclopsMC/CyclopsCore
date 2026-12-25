package org.cyclops.cyclopscore.config;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.Level;
import org.cyclops.cyclopscore.config.configurabletypeaction.ConfigurableTypeActionCommon;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ExtendedConfigCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ExtendedConfigRegistry;
import org.cyclops.cyclopscore.config.extendedconfig.ItemConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/**
 * Create config file and register items and blocks from the given ExtendedConfigs.
 * @author rubensworks
 *
 */
public abstract class ConfigHandlerCommon {

    private final IModBase mod;
    private final LinkedHashSet<ExtendedConfigCommon<?, ?, ?>> configurables = new LinkedHashSet<>();
    private final Map<String, ExtendedConfigCommon<?, ?, ?>> configDictionary = Maps.newHashMap();
    private final Set<String> categories = Sets.newHashSet();
    private final Map<String, ConfigurablePropertyData> commandableProperties = Maps.newHashMap();
    private boolean modInitLoaded = false;

    public ConfigHandlerCommon(IModBase mod) {
        this.mod = mod;
    }

    public IModBase getMod() {
        return mod;
    }

    public LinkedHashSet<ExtendedConfigCommon<?, ?, ?>> getConfigurables() {
        return configurables;
    }

    public Map<String, ExtendedConfigCommon<?, ?, ?>> getConfigDictionary() {
        return configDictionary;
    }

    public Set<String> getCategories() {
        return categories;
    }

    public Map<String, ConfigurablePropertyData> getCommandableProperties() {
        return commandableProperties;
    }

    public boolean addConfigurable(ExtendedConfigCommon<?, ?, ?> e) {
        addToConfigDictionary(e);
        boolean added = configurables.add(e);
        // Configurables added later (e.g. from mod compat) would otherwise silently miss this phase
        if (added && modInitLoaded) {
            loadModInit(e);
        }
        return added;
    }

    public void addToConfigDictionary(ExtendedConfigCommon<?, ?, ?> e) {
        if (e instanceof BlockConfigCommon || e instanceof ItemConfigCommon) {
            configDictionary.put(e.getNamedId(), e);
        }
    }

    /**
     * Iterate over the given ExtendedConfigs to read/write the config and register the given elements
     * This also sets the config of this instance.
     * This is called during mod construction.
     * Configurables added after this call are handled immediately in {@link #addConfigurable(ExtendedConfigCommon)}.
     */
    public void loadModInit() {
        modInitLoaded = true;
        for (ExtendedConfigCommon<?, ?, ?> eConfig : this.configurables) {
            loadModInit(eConfig);
        }
    }

    protected void loadModInit(ExtendedConfigCommon<?, ?, ?> eConfig) {
        mod.log(Level.TRACE, "Registering " + eConfig.getNamedId());
        eConfig.getConfigurableType().getConfigurableTypeAction().onRegisterModInit(eConfig);
    }

    /**
     * Iterate over the given ExtendedConfigs and call {@link ConfigurableTypeActionCommon#onRegistriesCreated(ExtendedConfigCommon)}
     * during the net.neoforged.neoforge.registries.NewRegistryEvent event.
     */
    public void loadRegistriesCreated() {
        for (ExtendedConfigCommon<?, ?, ?> eConfig : this.configurables) {
            eConfig.getConfigurableType().getConfigurableTypeAction().onRegistriesCreated(eConfig);
        }
    }

    /**
     * Iterate over the given ExtendedConfigs and call {@link ConfigurableTypeActionCommon#onRegistriesFilled(ExtendedConfigCommon)}
     * during the RegisterEvent event.
     */
    public void loadRegistriesFilled() {
        for (ExtendedConfigCommon<?, ?, ?> eConfig : this.configurables) {
            eConfig.getConfigurableType().getConfigurableTypeAction().onRegistriesFilled(eConfig);
        }
    }

    /**
     * Iterate over the given ExtendedConfigs and call {@link ConfigurableTypeActionCommon#onRegisterSetup(ExtendedConfigCommon)}
     * during net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent.
     */
    public void loadSetup() {
        for (ExtendedConfigCommon<?, ?, ?> eConfig : this.configurables) {
            eConfig.getConfigurableType().getConfigurableTypeAction().onRegisterSetup(eConfig);
            eConfig.onRegistered();
        }
    }

    /**
     * Add a config category.
     * @param category The category to add.
     */
    public void addCategory(String category) {
        categories.add(category);
    }

    /**
     * Get the map of config nameid to config.
     * @return The dictionary.
     */
    public Map<String, ExtendedConfigCommon<?, ?, ?>> getDictionary() {
        return configDictionary;
    }

    /**
     * Register the given entry to the given registry.
     * This method will safely wait until the correct registry event for registering the entry.
     * @param registry The registry.
     * @param config The config.
     * @param callback A callback that will be called when the entry is registered.
     * @param <V> The entry type.
     */
    public abstract <V> void registerToRegistry(Registry<? super V> registry,
                                       ExtendedConfigRegistry<?, V, ?> config,
                                       @Nullable Callable<?> callback);

    /**
     * Register the given entry to the given registry, without it being backed by a config.
     * This method will safely wait until the correct registry event for registering the entry.
     * This is for example useful for client registries such as menu screens and renderers.
     * @param registry The registry.
     * @param id The entry id.
     * @param value The entry supplier.
     * @param <V> The entry type.
     */
    public abstract <V> void registerToRegistry(Registry<? super V> registry, Identifier id, Supplier<? extends V> value);

    public static Identifier getConfigId(ExtendedConfigCommon<?, ?, ?> config) {
        return Identifier.fromNamespaceAndPath(config.getMod().getModId(), config.getNamedId());
    }

    public void generateConfigProperties(ExtendedConfigCommon<?, ?, ?> config) throws IllegalArgumentException, IllegalAccessException {
        for(Field field : getAllFields(config.getClass())) {
            if(field.isAnnotationPresent(ConfigurablePropertyCommon.class)) {
                ConfigurablePropertyCommon annotation = field.getAnnotation(ConfigurablePropertyCommon.class);
                ConfigurablePropertyData<?> configProperty = new ConfigurablePropertyData<>(
                        getMod(),
                        annotation.category(),
                        config.getConfigPropertyPrefix(annotation) + "." + field.getName(),
                        field.get(null),
                        annotation.comment(),
                        annotation.isCommandable(),
                        annotation.configLocation(),
                        field,
                        annotation.requiresWorldRestart(),
                        annotation.requiresMcRestart(),
                        annotation.showInGui(),
                        annotation.minimalValue(),
                        annotation.maximalValue());
                config.configProperties.put(configProperty.getName(), configProperty);
            }
        }
    }

    protected static List<Field> getAllFields(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            fields.addAll(Arrays.asList(c.getDeclaredFields()));
        }
        return fields;
    }
}
