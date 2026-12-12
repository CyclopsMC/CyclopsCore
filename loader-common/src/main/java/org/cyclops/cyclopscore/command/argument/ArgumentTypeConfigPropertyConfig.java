package org.cyclops.cyclopscore.command.argument;

import org.cyclops.cyclopscore.config.extendedconfig.ArgumentTypeConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;

public class ArgumentTypeConfigPropertyConfig<M extends IModBase> extends ArgumentTypeConfigCommon<ArgumentTypeConfigProperty, M> {
    public ArgumentTypeConfigPropertyConfig(M mod) {
        super(mod, "configprop", ArgumentTypeConfigProperty.TYPE);
    }
}
