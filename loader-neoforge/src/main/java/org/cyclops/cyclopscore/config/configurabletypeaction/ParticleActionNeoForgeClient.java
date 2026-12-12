package org.cyclops.cyclopscore.config.configurabletypeaction;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import org.cyclops.cyclopscore.config.ConfigHandlerCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ParticleConfigCommon;
import org.cyclops.cyclopscore.config.extendedconfig.ParticleConfigComponentClient;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;

/**
 * @author rubensworks
 */
public class ParticleActionNeoForgeClient {
    public static <T extends ParticleOptions, M extends ModBaseNeoForge<?>> void handleClientSideRegistration(ParticleConfigCommon<T, M> eConfig) {
        ParticleConfigComponentClient<T, M> clientComponent = eConfig.getClientComponent();
        Identifier id = ConfigHandlerCommon.getConfigId(eConfig);
        ParticleProvider<T> factory = clientComponent.getParticleFactory();
        if (factory != null) {
            eConfig.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.PARTICLE_PROVIDER, id, () -> factory);
        }
        ParticleResources.SpriteParticleRegistration<T> metaFactory = clientComponent.getParticleMetaFactory();
        if (metaFactory != null) {
            eConfig.getMod().getConfigHandler().registerToRegistry(BuiltInClientRegistries.PARTICLE_PROVIDER, id,
                    () -> ParticleResources.instantiateSpriteParticleRegistration(eConfig.getInstance(), metaFactory));
        }
    }
}
