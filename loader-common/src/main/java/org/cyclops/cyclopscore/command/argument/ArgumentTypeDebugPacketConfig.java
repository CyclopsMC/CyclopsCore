package org.cyclops.cyclopscore.command.argument;

import org.cyclops.cyclopscore.config.extendedconfig.ArgumentTypeConfigCommon;
import org.cyclops.cyclopscore.init.IModBase;

public class ArgumentTypeDebugPacketConfig<M extends IModBase> extends ArgumentTypeConfigCommon<ArgumentTypeDebugPacket, M> {
    public ArgumentTypeDebugPacketConfig(M mod) {
        super(mod, "debug_packet", ArgumentTypeDebugPacket.TYPE);
    }
}
