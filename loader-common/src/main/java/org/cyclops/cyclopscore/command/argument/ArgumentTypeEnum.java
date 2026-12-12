package org.cyclops.cyclopscore.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.handler.codec.DecoderException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * An argument type for a certain enum.
 * @author rubensworks
 */
public class ArgumentTypeEnum<T extends Enum<T>> implements SerializableArgument.ContextFree<T> {

    private static final Codec<ArgumentTypeEnum<?>> CODEC = Codec.STRING.comapFlatMap(
            className -> {
                try {
                    return DataResult.success(newUnchecked(getEnumClass(className)));
                } catch (ClassNotFoundException | IllegalArgumentException e) {
                    return DataResult.error(() -> "Invalid enum class: " + className);
                }
            },
            arg -> arg.enumClass.getName()
    );
    private static final StreamCodec<RegistryFriendlyByteBuf, ArgumentTypeEnum<?>> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.<ArgumentTypeEnum<?>>map(
            className -> {
                try {
                    return newUnchecked(getEnumClass(className));
                } catch (ClassNotFoundException | IllegalArgumentException e) {
                    throw new DecoderException("Invalid enum class: " + className, e);
                }
            },
            arg -> arg.enumClass.getName()
    ).cast();
    public static final SerializableArgument.Type<ArgumentTypeEnum<?>> TYPE = new SerializableArgument.Type<>(
            CODEC.fieldOf("class"),
            STREAM_CODEC
    );

    private final Class<T> enumClass;

    public ArgumentTypeEnum(Class<T> enumClass) {
        this.enumClass = enumClass;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ArgumentTypeEnum<?> newUnchecked(Class<? extends Enum> enumClass) {
        return new ArgumentTypeEnum(enumClass);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Class<? extends Enum> getEnumClass(String className) throws ClassNotFoundException {
        Class<?> clazz = Class.forName(className, false, ArgumentTypeEnum.class.getClassLoader());
        if (!clazz.isEnum()) {
            throw new IllegalArgumentException("Not an enum: " + className);
        }
        return (Class<? extends Enum>) clazz;
    }

    @Override
    public T parse(StringReader reader) throws CommandSyntaxException {
        try {
            return Enum.valueOf(this.enumClass, reader.readString().toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException e) {
            throw new SimpleCommandExceptionType(Component.literal("Unknown value")).create();
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SerializableArgument.Type<ArgumentTypeEnum<T>> type() {
        return (SerializableArgument.Type) TYPE;
    }

    @Override
    public Collection<String> getExamples() {
        return Arrays.stream(this.enumClass.getEnumConstants())
                .map(Enum::name)
                .map(name -> name.toLowerCase(Locale.ENGLISH))
                .collect(Collectors.toList());
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return SuggestionContext.suggest(getExamples(), builder);
    }

    public static <T extends Enum<T>> T getValue(CommandContext<CommandSourceStack> context, String name, Class<T> enumClass) {
        return context.getArgument(name, enumClass);
    }

}
