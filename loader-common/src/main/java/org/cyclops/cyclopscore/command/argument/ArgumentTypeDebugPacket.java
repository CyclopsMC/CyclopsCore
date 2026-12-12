package org.cyclops.cyclopscore.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import org.cyclops.cyclopscore.command.CommandDebug;
import org.cyclops.cyclopscore.network.PacketCodec;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/**
 * Argument type for debug packets.
 * @author rubensworks
 */
public class ArgumentTypeDebugPacket implements SerializableArgument.ContextFree<PacketCodec> {

    public static final ArgumentTypeDebugPacket INSTANCE = new ArgumentTypeDebugPacket();
    public static final SerializableArgument.Type<ArgumentTypeDebugPacket> TYPE = SerializableArgument.singletonType(INSTANCE);

    private ArgumentTypeDebugPacket() {

    }

    @Override
    public PacketCodec parse(StringReader reader) throws CommandSyntaxException {
        PacketCodec packet = CommandDebug.PACKETS.get(reader.readString());
        if (packet == null) {
            throw new SimpleCommandExceptionType(Component.literal("Invalid packet type")).create();
        }
        return packet;
    }

    @Override
    public SerializableArgument.Type<ArgumentTypeDebugPacket> type() {
        return TYPE;
    }

    @Override
    public Collection<String> getExamples() {
        return CommandDebug.PACKETS.keySet();
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return SuggestionContext.suggest(CommandDebug.PACKETS.keySet(), builder);
    }
}
