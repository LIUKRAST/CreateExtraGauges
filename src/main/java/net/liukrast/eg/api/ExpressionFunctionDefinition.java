package net.liukrast.eg.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

import java.util.List;

/**
 * An Expression Gauge function defined by a datapack, in {@code data/<namespace>/extra_gauges/expression_function/<name>.json}.
 * The file name is the function name; the expression can use the arguments, every built-in function and the other datapack functions.
 */
public record ExpressionFunctionDefinition(List<String> arguments, String expression, Component description) {
    public static final Codec<ExpressionFunctionDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf().fieldOf("arguments").forGetter(ExpressionFunctionDefinition::arguments),
            Codec.STRING.fieldOf("expression").forGetter(ExpressionFunctionDefinition::expression),
            ComponentSerialization.CODEC.optionalFieldOf("description", Component.empty()).forGetter(ExpressionFunctionDefinition::description)
    ).apply(instance, ExpressionFunctionDefinition::new));
}
