package net.liukrast.eg.api;

import com.mojang.logging.LogUtils;
import net.liukrast.eg.ExtraGauges;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;
import net.objecthunter.exp4j.function.Functions;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.IntBinaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Functions usable in the Expression Gauge, in the order the function index lists them.
 * Datapacks add functions through {@link #REGISTRY}; addons can also register Java functions with
 * {@link #register(Function, String, Component)} during mod construction.
 */
public final class ExpressionFunctions {
    public static final ResourceKey<Registry<ExpressionFunctionDefinition>> REGISTRY =
            ResourceKey.createRegistryKey(ExtraGauges.CONSTANTS.id("expression_function"));

    public record Entry(String name, String signature, Component description) {}

    /**
     * The functions available in one world: pass {@link #functions()} to {@code ExpressionBuilder.functions}.
     */
    public record FunctionSet(List<Function> functions, List<Entry> entries) {}

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Pattern NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final Pattern CALL = Pattern.compile("([A-Za-z_][A-Za-z0-9_]*)\\s*\\(");

    private static final List<Entry> CODE_ENTRIES = new ArrayList<>();
    private static final List<Entry> BUILT_IN_ENTRIES = new ArrayList<>();
    private static final Map<String, Function> CODE_FUNCTIONS = new LinkedHashMap<>();
    private static final Map<RegistryAccess, FunctionSet> SETS = new WeakHashMap<>();
    private static FunctionSet withoutData;

    private ExpressionFunctions() {}

    /**
     * @param function    the function, its name must not be taken by another function
     * @param signature   how the function is shown in the index, for example {@code clamp(x, min, max)}
     * @param description one-line description shown under the signature
     */
    public static synchronized void register(Function function, String signature, Component description) {
        if(isTaken(function.getName()))
            throw new IllegalArgumentException("Expression function " + function.getName() + " is already registered");
        CODE_FUNCTIONS.put(function.getName(), function);
        CODE_ENTRIES.add(new Entry(function.getName(), signature, description));
        SETS.clear();
        withoutData = null;
    }

    /**
     * @return the functions of the world that owns {@code access}: Java functions plus the datapack ones
     */
    public static synchronized FunctionSet get(RegistryAccess access) {
        return SETS.computeIfAbsent(access, a -> build(a.registry(REGISTRY).orElse(null)));
    }

    /**
     * @return the Java functions only, for code that has no world at hand
     */
    public static synchronized FunctionSet withoutDatapacks() {
        if(withoutData == null) withoutData = build(null);
        return withoutData;
    }

    private static boolean isTaken(String name) {
        return CODE_FUNCTIONS.containsKey(name) || Functions.getBuiltinFunction(name) != null;
    }

    private static FunctionSet build(Registry<ExpressionFunctionDefinition> registry) {
        List<Function> functions = new ArrayList<>(CODE_FUNCTIONS.values());
        List<Entry> entries = new ArrayList<>(CODE_ENTRIES);
        if(registry != null) {
            Map<String, ExpressionFunctionDefinition> definitions = new LinkedHashMap<>();
            registry.entrySet().stream()
                    .sorted(Comparator.comparing(e -> e.getKey().location()))
                    .forEach(e -> {
                        ResourceLocation id = e.getKey().location();
                        String name = id.getPath();
                        if(!NAME.matcher(name).matches()) LOGGER.warn("Expression function {} skipped: the name must be letters, digits and _", id);
                        else if(isTaken(name) || definitions.containsKey(name)) LOGGER.warn("Expression function {} skipped: {} already exists", id, name);
                        else definitions.put(name, e.getValue());
                    });
            Map<String, Function> compiled = new HashMap<>();
            Set<String> failed = new HashSet<>();
            for(String name : definitions.keySet())
                compile(name, definitions, compiled, failed, new HashSet<>(), functions);
            for(var e : definitions.entrySet()) {
                Function function = compiled.get(e.getKey());
                if(function == null) continue;
                functions.add(function);
                entries.add(new Entry(e.getKey(), e.getKey() + "(" + String.join(", ", e.getValue().arguments()) + ")", e.getValue().description()));
            }
        }
        entries.addAll(BUILT_IN_ENTRIES);
        return new FunctionSet(List.copyOf(functions), List.copyOf(entries));
    }

    private static Function compile(String name, Map<String, ExpressionFunctionDefinition> definitions, Map<String, Function> compiled,
                                    Set<String> failed, Set<String> visiting, List<Function> codeFunctions) {
        if(compiled.containsKey(name)) return compiled.get(name);
        if(failed.contains(name)) return null;
        if(!visiting.add(name)) {
            LOGGER.warn("Expression function {} skipped: it calls itself", name);
            failed.add(name);
            return null;
        }
        ExpressionFunctionDefinition definition = definitions.get(name);
        List<Function> available = new ArrayList<>(codeFunctions);
        Matcher matcher = CALL.matcher(definition.expression());
        while(matcher.find()) {
            String called = matcher.group(1);
            if(!definitions.containsKey(called)) continue;
            Function dependency = compile(called, definitions, compiled, failed, visiting, codeFunctions);
            if(dependency == null) {
                if(failed.add(name)) LOGGER.warn("Expression function {} skipped: it needs {}, which was skipped", name, called);
                visiting.remove(name);
                return null;
            }
            available.add(dependency);
        }
        visiting.remove(name);
        try {
            for(String argument : definition.arguments())
                if(!NAME.matcher(argument).matches()) throw new IllegalArgumentException("invalid argument name " + argument);
            if(new HashSet<>(definition.arguments()).size() != definition.arguments().size())
                throw new IllegalArgumentException("two arguments have the same name");
            Expression expression = new ExpressionBuilder(definition.expression())
                    .variables(new HashSet<>(definition.arguments()))
                    .functions(available)
                    .build();
            var validation = expression.validate(false);
            if(!validation.isValid()) throw new IllegalArgumentException(String.join(", ", validation.getErrors()));
            Function function = new DataFunction(name, definition.arguments(), expression);
            compiled.put(name, function);
            return function;
        } catch(Exception e) {
            LOGGER.warn("Expression function {} skipped: {}", name, e.getMessage());
            failed.add(name);
            return null;
        }
    }

    private static final class DataFunction extends Function {
        private final List<String> arguments;
        private final Expression expression;

        private DataFunction(String name, List<String> arguments, Expression expression) {
            super(name, arguments.size());
            this.arguments = arguments;
            this.expression = expression;
        }

        @Override
        public double apply(double... args) {
            for(int i = 0; i < arguments.size(); i++)
                expression.setVariable(arguments.get(i), args[i]);
            return expression.evaluate();
        }
    }

    private static int channel(double value) {
        return Mth.clamp((int) Math.round(value), 0, 255);
    }

    private static void builtIn(String name, String signature) {
        BUILT_IN_ENTRIES.add(new Entry(name, signature, Component.translatable("expression_gauge.function." + name)));
    }

    private static void bitwise(String name, int arguments, String signature, IntBinaryOperator operator) {
        register(new Function(name, arguments) {
            @Override
            public double apply(double... args) {
                return operator.applyAsInt((int) args[0], arguments > 1 ? (int) args[1] : 0);
            }
        }, signature, Component.translatable("expression_gauge.function." + name));
    }

    static {
        bitwise("and", 2, "and(a, b)", (a, b) -> a & b);
        bitwise("or", 2, "or(a, b)", (a, b) -> a | b);
        bitwise("xor", 2, "xor(a, b)", (a, b) -> a ^ b);
        bitwise("not", 1, "not(a)", (a, b) -> ~a);
        bitwise("nand", 2, "nand(a, b)", (a, b) -> ~(a & b));
        bitwise("nor", 2, "nor(a, b)", (a, b) -> ~(a | b));
        bitwise("xnor", 2, "xnor(a, b)", (a, b) -> ~(a ^ b));
        bitwise("imply", 2, "imply(a, b)", (a, b) -> ~a | b);
        bitwise("nimply", 2, "nimply(a, b)", (a, b) -> a & ~b);
        bitwise("shl", 2, "shl(a, n)", (a, b) -> a << b);
        bitwise("shr", 2, "shr(a, n)", (a, b) -> a >> b);
        bitwise("ushr", 2, "ushr(a, n)", (a, b) -> a >>> b);

        register(new Function("rgb", 3) {
            @Override
            public double apply(double... args) {
                return (channel(args[0]) << 16) | (channel(args[1]) << 8) | channel(args[2]);
            }
        }, "rgb(r, g, b)", Component.translatable("expression_gauge.function.rgb"));
        register(new Function("hsv", 3) {
            @Override
            public double apply(double... args) {
                return Mth.hsvToRgb((float) (((args[0] % 360) + 360) % 360 / 360), (float) Mth.clamp(args[1], 0, 1), (float) Mth.clamp(args[2], 0, 1)) & 0xFFFFFF;
            }
        }, "hsv(h, s, v)", Component.translatable("expression_gauge.function.hsv"));
        register(new Function("signal", 3) {
            @Override
            public double apply(double... args) {
                double x = args[0], min = args[1], max = args[2];
                if(max == min) return x >= max ? 15 : 0;
                return Math.round(Mth.clamp((x - min) / (max - min), 0, 1) * 15);
            }
        }, "signal(x, min, max)", Component.translatable("expression_gauge.function.signal"));

        builtIn("abs", "abs(x)");
        builtIn("signum", "signum(x)");
        builtIn("floor", "floor(x)");
        builtIn("ceil", "ceil(x)");
        builtIn("sqrt", "sqrt(x)");
        builtIn("cbrt", "cbrt(x)");
        builtIn("pow", "pow(x, y)");
        builtIn("exp", "exp(x)");
        builtIn("expm1", "expm1(x)");
        builtIn("log", "log(x)");
        builtIn("log2", "log2(x)");
        builtIn("log10", "log10(x)");
        builtIn("log1p", "log1p(x)");
        builtIn("sin", "sin(x)");
        builtIn("cos", "cos(x)");
        builtIn("tan", "tan(x)");
        builtIn("cot", "cot(x)");
        builtIn("asin", "asin(x)");
        builtIn("acos", "acos(x)");
        builtIn("atan", "atan(x)");
        builtIn("sinh", "sinh(x)");
        builtIn("cosh", "cosh(x)");
        builtIn("tanh", "tanh(x)");
    }
}
