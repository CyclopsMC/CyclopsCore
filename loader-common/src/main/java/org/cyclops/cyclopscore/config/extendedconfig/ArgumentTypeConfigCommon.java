package org.cyclops.cyclopscore.config.extendedconfig;

import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.cyclops.cyclopscore.config.ConfigurableTypeCommon;
import org.cyclops.cyclopscore.init.IModBase;

/**
 * Config for argument types.
 * @author rubensworks
 * @param <A> The argument type
 * @param <M> The mod type
 * @see ExtendedConfigCommon
 */
public class ArgumentTypeConfigCommon<A extends SerializableArgument<?>, M extends IModBase> extends ExtendedConfigRegistry<ArgumentTypeConfigCommon<A, M>, SerializableArgument.Type<A>, M> {

    public ArgumentTypeConfigCommon(M mod, String namedId, SerializableArgument.Type<A> type) {
        super(mod, namedId, eConfig -> type);
    }

    @Override
    public String getTranslationKey() {
        return "argumenttype." + getMod().getModId() + "." + getNamedId();
    }

    // Needed for config gui
    @Override
    public String getFullTranslationKey() {
        return getTranslationKey();
    }

    @Override
    public ConfigurableTypeCommon getConfigurableType() {
        return ConfigurableTypeCommon.ARGUMENT_TYPE;
    }

    @Override
    public Registry<? super SerializableArgument.Type<A>> getRegistry() {
        return BuiltInRegistries.COMMAND_ARGUMENT_TYPE;
    }
}
