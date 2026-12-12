package org.cyclops.cyclopscore.config.extendedconfig;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import org.cyclops.cyclopscore.config.ConfigurableTypeCommon;
import org.cyclops.cyclopscore.config.ConfigurableTypesForge;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.cyclopscore.init.ModBaseForge;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Config for fluids.
 * @author rubensworks
 * @see ExtendedConfigCommon
 */
public abstract class FluidConfigForge<M extends ModBaseForge> extends ExtendedConfigCommon<FluidConfigForge<M>, Fluid, M> {

    /**
     * Make a new instance.
     * @param mod     The mod instance.
     * @param namedId The unique name ID for the configurable.
     * @param elementConstructor The element constructor.
     */
    public FluidConfigForge(M mod, String namedId, Function<FluidConfigForge<M>, ? extends Fluid> elementConstructor) {
        super(mod, namedId, elementConstructor);
    }

    /**
     * Create a default fluid instance.
     * Since Minecraft 26.4, a single fluid instance represents both its source and flowing state.
     * @param mod The mod.
     * @param texturePrefixPath The texture prefix path.
     * @param fluidAttributesConsumer Consumer to modify the fluid type properties.
     * @param fluidPropertiesConsumer Consumer to modify the fluid properties.
     * @param block The liquid block supplier, or null if this fluid has no block.
     * @return A new fluid.
     */
    protected static ForgeFlowingFluid createDefaultFluid(IModBase mod, String texturePrefixPath,
                                                          Consumer<FluidType.Properties> fluidAttributesConsumer,
                                                          Consumer<Fluid.Properties> fluidPropertiesConsumer,
                                                          @Nullable Supplier<? extends LiquidBlock> block) {
        FluidType.Properties fluidAttributes = FluidType.Properties.create();
        fluidAttributesConsumer.accept(fluidAttributes);
        FluidType fluidType = new FluidType(fluidAttributes) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions()
                {
                    private final Identifier STILL = Identifier.fromNamespaceAndPath(mod.getModId(), texturePrefixPath + "_still");
                    private final Identifier FLOW = Identifier.fromNamespaceAndPath(mod.getModId(), texturePrefixPath + "_flow");

                    @Override
                    public Identifier getStillTexture()
                    {
                        return STILL;
                    }

                    @Override
                    public Identifier getFlowingTexture()
                    {
                        return FLOW;
                    }
                });
            }
        };

        Fluid.Properties fluidProperties = Fluid.Properties.of();
        fluidPropertiesConsumer.accept(fluidProperties);
        ForgeFlowingFluid.Properties properties = new ForgeFlowingFluid.Properties(() -> fluidType);
        if (block != null) {
            properties.block(block);
        }
        return new ForgeFlowingFluid(fluidProperties, properties);
    }

    @Override
    public String getTranslationKey() {
        return "block." + getMod().getModId() + ".block_" + getNamedId();
    }

    @Override
    public ConfigurableTypeCommon getConfigurableType() {
        return ConfigurableTypesForge.FLUID;
    }

    /**
     * Get the still icon location.
     * @return The icon location.
     */
    public Identifier getIconLocationStill() {
        return Identifier.fromNamespaceAndPath(getMod().getModId(), "blocks/" + getNamedId() + "_still");
    }

    /**
     * Get the flow icon location.
     * @return The icon location.
     */
    public Identifier getIconLocationFlow() {
        return Identifier.fromNamespaceAndPath(getMod().getModId(), "blocks/" + getNamedId() + "_flow");
    }

}
