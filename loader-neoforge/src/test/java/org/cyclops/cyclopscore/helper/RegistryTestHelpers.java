package org.cyclops.cyclopscore.helper;

import net.minecraft.core.Registry;
import net.neoforged.neoforge.registries.BaseMappedRegistry;

import java.lang.reflect.Method;

/**
 * Registry helpers for unit tests.
 * @author rubensworks
 */
public class RegistryTestHelpers {

    /**
     * Unfreeze the given registry so that test entries can be registered.
     * @param registry A registry.
     */
    public static void unfreeze(Registry<?> registry) {
        try {
            Method method = BaseMappedRegistry.class.getDeclaredMethod("unfreeze", boolean.class);
            method.setAccessible(true);
            method.invoke(registry, true);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

}
