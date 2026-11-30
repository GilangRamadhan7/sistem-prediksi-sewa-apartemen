package util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static config.Konstanta.*;

public final class DataContoh {

    private DataContoh() {
    }

    public static List<String[]> buat(int jumlah) {
        Random rnd = new Random(42);
        String[] fn = {"Andi", "Budi", "Citra", "Dewi", "Eko", "Fitri", "Gita", "Hadi", "Indra", "Joko",
            "Kiki", "Lina", "Maya", "Nanda", "Omar", "Putri", "Rina", "Sari", "Tono", "Wulan"};
        String[] ln = {"Santoso", "Wijaya", "Pratama", "Lestari", "Hidayat", "Saputra", "Kusuma", "Nugroho", "Rahma", "Utomo"};
        List<String[]> out = new ArrayList<String[]>();
        for (int i = 0; i < jumlah; i++) {
            String tipe = OPT[0][rnd.nextInt(4)], kerja = OPT[1][rnd.nextInt(3)], bayar = OPT[2][rnd.nextInt(3)];
            int lama = 1 + rnd.nextInt(48), rasio = 20 + rnd.nextInt(51);
            int riw = Math.min(8, (int) (Math.abs(rnd.nextGaussian()) * 2.2));
            double s = riw * 1.2 + Math.max(0, (rasio - 40) / 10.0);
            s += kerja.equals("Wiraswasta") ? 1.0 : kerja.equals("Karyawan Kontrak") ? 0.8 : 0;
            s += bayar.equals("Tunai") ? 0.8 : bayar.equals("Transfer") ? 0.3 : -1.0;
            s += lama < 6 ? 0.7 : lama > 24 ? -0.5 : 0;
            s += rnd.nextGaussian() * 0.6;
            out.add(new String[]{fn[rnd.nextInt(fn.length)] + " " + ln[rnd.nextInt(ln.length)], tipe, kerja, bayar,
                String.valueOf(lama), String.valueOf(rasio), String.valueOf(riw), s > 3.0 ? LATE : ONTIME});
        }
        return out;
    }
}
