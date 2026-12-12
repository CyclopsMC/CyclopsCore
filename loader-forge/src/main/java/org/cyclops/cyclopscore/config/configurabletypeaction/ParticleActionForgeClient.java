package org.cyclops.cyclopscore.config.configurabletypeaction;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraftforge.registries.RegisterEvent;
import org.cyclops.cyclopscore.config.ConfigHandlerCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ParticleConfigCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ParticleConfigComponentClient;
import org.cyclops.cyclopscore.init.ModBaseForge;

/**
 * @author rubensworks
 */
public class ParticleActionForgeClient {

    public static <T extends ParticleOptions, M extends ModBaseForge<?>> void handleClientSideRegistration(ParticleConfigCommon<T, M> eConfig, RegisterEvent event) {
        if (!event.getRegistryKey().equals(ClientRegistries.PARTICLE_PROVIDER)) {
            return;
        }
        ParticleConfigComponentClient<T, M> clientComponent = eConfig.getClientComponent();
        ParticleProvider<T> factory = clientComponent.getParticleFactory();
        if (factory != null) {
            event.register(ClientRegistries.PARTICLE_PROVIDER, ConfigHandlerCommon.getConfigId(eConfig), () -> factory);
        }
        ParticleResources.SpriteParticleRegistration<T> metaFactory = clientComponent.getParticleMetaFactory();
        if (metaFactory != null) {
            WritableRegistry<ParticleProvider<?>> registry = (WritableRegistry<ParticleProvider<?>>) event.<ParticleProvider<?>>getVanillaRegistry();
            ParticleResources.register(registry, eConfig.getInstance(), metaFactory);
        }
    }

}
