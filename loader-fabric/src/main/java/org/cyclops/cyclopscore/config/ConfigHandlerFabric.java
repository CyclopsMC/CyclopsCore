package org.cyclops.cyclopscore.config;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.cyclops.cyclopscore.config.extendedconfig.ExtendedConfigRegistry;
import org.cyclops.cyclopscore.init.IModBase;

import javax.annotation.Nullable;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/**
 * @author rubensworks
 */
public class ConfigHandlerFabric extends ConfigHandlerCommon {
    public ConfigHandlerFabric(IModBase mod) {
        super(mod);
    }

    @Override
    public <V> void registerToRegistry(Registry<? super V> registry, ExtendedConfigRegistry<?, V, ?> config, @Nullable Callable<?> callback) {
        Registry.register(registry, getConfigId(config), config.getInstance());
        if (callback != null) {
            try {
                callback.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public <V> void registerToRegistry(Registry<? super V> registry, Identifier id, Supplier<? extends V> value) {
        Registry.register(registry, id, value.get());
    }
}
