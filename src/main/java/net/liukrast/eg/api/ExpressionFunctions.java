package net.liukrast.eg.api;

import net.objecthunter.exp4j.function.Function;
import net.objecthunter.exp4j.function.Functions;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Functions usable in the Expression Gauge, in the order the function index lists them.
 * Addons can register more with {@link #register(Function, String, String)} during mod construction;
 * they become usable in every Expression Gauge and appear in the function index.
 */
public final class ExpressionFunctions {
    public record Entry(Function function, String signature, String descriptionKey, boolean builtIn) {
        public String name() {
            return function.getName();
        }
    }

    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();
    private static List<Function> customFunctions = List.of();

    private ExpressionFunctions() {}

    /**
     * @param function       the function, its name must not be taken by another function
     * @param signature      how the function is shown in the index, for example {@code clamp(x, min, max)}
     * @param descriptionKey translation key of the one-line description shown under the signature
     */
    public static synchronized void register(Function function, String signature, String descriptionKey) {
        add(new Entry(function, signature, descriptionKey, false));
        List<Function> functions = new ArrayList<>(customFunctions);
        functions.add(function);
        customFunctions = List.copyOf(functions);
    }

    /**
     * @return every function shown in the index, built-in exp4j functions included
     */
    public static synchronized List<Entry> entries() {
        return List.copyOf(ENTRIES.values());
    }

    /**
     * @return the functions to pass to {@code ExpressionBuilder.functions}, without the ones exp4j already knows
     */
    public static List<Function> functions() {
        return customFunctions;
    }

    private static void add(Entry entry) {
        if(ENTRIES.containsKey(entry.name()))
            throw new IllegalArgumentException("Expression function " + entry.name() + " is already registered");
        ENTRIES.put(entry.name(), entry);
    }

    private static void builtIn(String name, String signature) {
        add(new Entry(Functions.getBuiltinFunction(name), signature, "expression_gauge.function." + name, true));
    }

    private static void bitwise(String name, int arguments, String signature, java.util.function.IntBinaryOperator operator) {
        register(new Function(name, arguments) {
            @Override
            public double apply(double... args) {
                return operator.applyAsInt((int) args[0], arguments > 1 ? (int) args[1] : 0);
            }
        }, signature, "expression_gauge.function." + name);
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
