package org.cyclops.cyclopscore.config.extendedconfig;

import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import org.cyclops.cyclopscore.config.ConfigurableTypeCommon;
import org.cyclops.cyclopscore.config.ConfigurableTypesNeoForge;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Config for fluids.
 * @author rubensworks
 * @see ExtendedConfigCommon
 */
public abstract class FluidConfigNeoForge extends ExtendedConfigCommon<FluidConfigNeoForge, Fluid, ModBaseNeoForge<?>> {

    private FluidClientConfigNeoForge clientConfig;

    /**
     * Make a new instance.
     * @param mod     The mod instance.
     * @param namedId The unique name ID for the configurable.
     * @param elementConstructor The element constructor.
     */
    public FluidConfigNeoForge(ModBaseNeoForge<?> mod, String namedId, Function<FluidConfigNeoForge, ? extends Fluid> elementConstructor) {
        super(mod, namedId, elementConstructor);
    }

    /**
     * Create a default fluid instance.
     * Since Minecraft 26.4, a single fluid instance represents both its source and flowing state.
     * @param propertiesConsumer Consumer to modify the fluid properties.
     * @param block The liquid block supplier, or null if this fluid has no block.
     * @return A new fluid.
     */
    protected static BaseFlowingFluid createDefaultFluid(Consumer<Fluid.Properties> propertiesConsumer, @Nullable Supplier<? extends LiquidBlock> block) {
        Fluid.Properties properties = Fluid.Properties.of();
        propertiesConsumer.accept(properties);
        return new BaseFlowingFluid(properties, block);
    }

    @Override
    public String getTranslationKey() {
        return "block." + getMod().getModId() + ".block_" + getNamedId();
    }

    @Override
    public ConfigurableTypeCommon getConfigurableType() {
        return ConfigurableTypesNeoForge.FLUID;
    }

    @Nullable
    public FluidClientConfigNeoForge constructFluidClientConfigNeoForge() {
        if (getMod().getModHelpers().getMinecraftHelpers().isClientSide()) {
            return new FluidClientConfigNeoForge(this);
        }
        return null;
    }

    @Nullable
    public final FluidClientConfigNeoForge getFluidClientConfigNeoForge() {
        if (getMod().getModHelpers().getMinecraftHelpers().isClientSide()) {
            if (this.clientConfig == null) {
                this.clientConfig = constructFluidClientConfigNeoForge();
            }
            return this.clientConfig;
        }
        return null;
    }

    @Override
    public void onRegistryRegistered() {
        super.onRegistryRegistered();
        if (getMod().getModHelpers().getMinecraftHelpers().isClientSide()) {
            getMod().getModEventBus().addListener(getFluidClientConfigNeoForge()::onRegisterFluidModels);
        }
    }
}
