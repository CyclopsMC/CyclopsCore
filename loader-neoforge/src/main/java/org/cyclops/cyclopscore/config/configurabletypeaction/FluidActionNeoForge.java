package org.cyclops.cyclopscore.config.configurabletypeaction;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.apache.commons.lang3.tuple.Pair;
import org.cyclops.cyclopscore.Reference;
import org.cyclops.cyclopscore.config.ConfigurableTypesNeoForge;
import org.cyclops.cyclopscore.config.extendedconfig.FluidConfigNeoForge;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * The action used for {@link FluidConfigNeoForge}.
 * @author rubensworks
 * @see ConfigurableTypeActionCommon
 */
@EventBusSubscriber(modid = Reference.MOD_ID)
public class FluidActionNeoForge extends ConfigurableTypeActionCommon<FluidConfigNeoForge, Fluid, ModBaseNeoForge<?>> {

    private final Multimap<String, Pair<FluidConfigNeoForge, Callable<?>>> registryEntriesHolder = Multimaps.newListMultimap(Maps.<String, Collection<Pair<FluidConfigNeoForge, Callable<?>>>>newHashMap(), new com.google.common.base.Supplier<List<Pair<FluidConfigNeoForge, Callable<?>>>>() {
        // Compiler complains when this is replaced with a lambda :-(
        @Override
        public List<Pair<FluidConfigNeoForge, Callable<?>>> get() {
            return Lists.newArrayList();
        }
    });
    private boolean registryEventPassed = false;

    @Override
    public void onRegistriesCreated(FluidConfigNeoForge config) {
        if (this.registryEventPassed) {
            throw new IllegalStateException(String.format("Tried registering %s after its registration event.",
                    config.getNamedId()));
        }
        registryEntriesHolder.put(BuiltInRegistries.FLUID.key().toString(), Pair.of(config, () -> {
            config.onRegistryRegistered();
            return null;
        }));
    }

    @SubscribeEvent
    public static void onRegistryEvent(RegisterEvent event) {
        ((FluidActionNeoForge) ConfigurableTypesNeoForge.FLUID.getConfigurableTypeAction()).onRegistryEventInner(event);
    }

    public void onRegistryEventInner(RegisterEvent event) {
        if (event.getRegistryKey() == BuiltInRegistries.FLUID.key()) {
            this.registryEventPassed = true;
            Registry<Fluid> registry = (Registry<Fluid>) event.getRegistry();
            registryEntriesHolder.get(registry.key().toString()).forEach((pair) -> {
                FluidConfigNeoForge config = pair.getLeft();
                event.register(registry.key(), Identifier.fromNamespaceAndPath(config.getMod().getModId(), config.getNamedId()), config::getInstance);
                try {
                    if (pair.getRight() != null) {
                        pair.getRight().call();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }

}
