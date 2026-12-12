package org.cyclops.cyclopscore.config.extendedconfig;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import org.cyclops.cyclopscore.config.ConfigurableTypeCommon;
import org.cyclops.cyclopscore.init.IModBase;

import java.util.function.Function;

/**
 * Config for dispense behavior types.
 * Items refer to dispense behaviors via a datapack entry in the dispense_behavior registry, which refers to these types.
 * @author rubensworks
 * @param <M> The mod type
 * @see ExtendedConfigCommon
 */
public class DispenseBehaviorTypeConfigCommon<M extends IModBase> extends ExtendedConfigRegistry<DispenseBehaviorTypeConfigCommon<M>, MapCodec<? extends DispenseBehavior>, M> {

    public DispenseBehaviorTypeConfigCommon(M mod, String namedId, Function<DispenseBehaviorTypeConfigCommon<M>, MapCodec<? extends DispenseBehavior>> elementConstructor) {
        super(mod, namedId, elementConstructor);
    }

    @Override
    public String getTranslationKey() {
        return "dispense_behavior_type." + getMod().getModId() + "." + getNamedId();
    }

    @Override
    public ConfigurableTypeCommon getConfigurableType() {
        return ConfigurableTypeCommon.DISPENSE_BEHAVIOR_TYPE;
    }

    @Override
    public Registry<MapCodec<? extends DispenseBehavior>> getRegistry() {
        return BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE;
    }
}
