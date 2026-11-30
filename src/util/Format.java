package util;

import java.util.Locale;

public final class Format {

    private Format() {
    }

    public static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.US, "%.2f", v);
    }

    public static String f4(double v) {
        return String.format(Locale.US, "%.4f", v);
    }

    public static String indent(int d) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < d; i++) {
            b.append("  ");
        }
        return b.toString();
    }

    public static boolean isKosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }
}
