package org.cyclops.cyclopscore.command.argument;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.handler.codec.DecoderException;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.cyclops.cyclopscore.config.ConfigurablePropertyData;
import org.cyclops.cyclopscore.helper.ModBaseCommon;
import org.cyclops.cyclopscore.init.IModBase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/**
 * Argument types for config properties.
 * @author rubensworks
 */
public class ArgumentTypeConfigProperty implements SerializableArgument.ContextFree<ConfigurablePropertyData> {

    private static final Codec<IModBase> CODEC_MOD = Codec.STRING.comapFlatMap(
            modId -> {
                IModBase mod = ModBaseCommon.getCommon(modId);
                return mod == null ? DataResult.error(() -> "Unknown mod: " + modId) : DataResult.success(mod);
            },
            IModBase::getModId
    );
    private static final StreamCodec<RegistryFriendlyByteBuf, IModBase> STREAM_CODEC_MOD = ByteBufCodecs.STRING_UTF8.map(
            modId -> {
                IModBase mod = ModBaseCommon.getCommon(modId);
                if (mod == null) {
                    throw new DecoderException("Unknown mod: " + modId);
                }
                return mod;
            },
            IModBase::getModId
    ).cast();
    public static final SerializableArgument.Type<ArgumentTypeConfigProperty> TYPE = new SerializableArgument.Type<>(
            CODEC_MOD.fieldOf("mod").xmap(ArgumentTypeConfigProperty::new, ArgumentTypeConfigProperty::getMod),
            STREAM_CODEC_MOD.map(ArgumentTypeConfigProperty::new, ArgumentTypeConfigProperty::getMod)
    );

    private final IModBase mod;

    public ArgumentTypeConfigProperty(IModBase mod) {
        this.mod = mod;
    }

    public IModBase getMod() {
        return mod;
    }

    @Override
    public ConfigurablePropertyData parse(StringReader reader) throws CommandSyntaxException {
        ConfigurablePropertyData property = mod.getConfigHandler().getCommandableProperties().get(reader.readString());
        if (property == null) {
            throw new SimpleCommandExceptionType(Component.literal("Unknown property")).create();
        }
        return property;
    }

    @Override
    public SerializableArgument.Type<ArgumentTypeConfigProperty> type() {
        return TYPE;
    }

    @Override
    public Collection<String> getExamples() {
        ArrayList<String> all = Lists.newArrayList(mod.getConfigHandler().getCommandableProperties().keySet());
        return all.subList(0, Math.min(all.size(), 3));
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return SuggestionContext.suggest(mod.getConfigHandler().getCommandableProperties().keySet(), builder);
    }

    public static ArgumentType<ConfigurablePropertyData> property(IModBase mod) {
        return new ArgumentTypeConfigProperty(mod).toBrigadier();
    }
}
