package util;

import config.Konstanta;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class CsvUtil {

    private CsvUtil() {
    }

    public static List<String[]> baca(File f) throws IOException {
        List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
        List<String[]> hasil = new ArrayList<String[]>();
        for (int i = 1; i < lines.size(); i++) {
            String[] c = lines.get(i).split(",");
            if (c.length < 8) {
                continue;
            }
            for (int j = 0; j < 8; j++) {
                c[j] = c[j].trim();
            }
            for (int j = 4; j <= 6; j++) {
                c[j] = String.valueOf((int) Double.parseDouble(c[j]));
            }
            hasil.add(Arrays.copyOf(c, 8));
        }
        return hasil;
    }

    public static void tulis(File f, List<String[]> rows) throws IOException {
        PrintWriter w = new PrintWriter(f, "UTF-8");
        try {
            w.println(String.join(",", Konstanta.COLS));
            for (String[] r : rows) {
                w.println(String.join(",", r));
            }
        } finally {
            w.close();
        }
    }
}
