package config;

import java.awt.Color;

public final class Konstanta {

    private Konstanta() {
    }

    public static final String JUDUL = "Sistem Prediksi Keterlambatan Pembayaran Sewa Unit Apartemen";
    public static final String SUBJUDUL = "Metode: Decision Tree (C4.5 - Entropy, Information Gain & Gain Ratio)";

    public static final String LATE = "Terlambat", ONTIME = "Tepat Waktu";

    public static final String[] COLS = {"Nama Penyewa", "Tipe Unit", "Pekerjaan", "Metode Bayar",
        "Lama Tinggal (bln)", "Rasio Sewa/Penghasilan (%)", "Riwayat Terlambat (x/12 bln)", "Status Pembayaran"};

    public static final String[] SHORT = {"Tipe Unit", "Pekerjaan", "Metode Bayar", "Lama Tinggal", "Rasio Sewa/Gaji", "Riwayat Telat"};

    public static final int NF = 6;
    public static final int IDX_LABEL = 7;

    public static final boolean[] NUM = {false, false, false, true, true, true};

    public static final String[][] OPT = {
        {"Studio", "1 Kamar", "2 Kamar", "3 Kamar"},
        {"Karyawan Tetap", "Karyawan Kontrak", "Wiraswasta"},
        {"Auto-debit", "Transfer", "Tunai"}};

    public static final Color NAVY = new Color(24, 54, 99);
    public static final Color RED = new Color(214, 69, 65);
    public static final Color GREEN = new Color(39, 150, 90);
}
