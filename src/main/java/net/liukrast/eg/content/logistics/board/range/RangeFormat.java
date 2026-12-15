package net.liukrast.eg.content.logistics.board.range;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class RangeFormat {
    private static final ThreadLocal<DecimalFormat> FORMAT = ThreadLocal.withInitial(() -> new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.ROOT)));

    private RangeFormat() {}

    public static String format(float value) {
        return FORMAT.get().format(value);
    }
}
