package model;

public class Penyewa {

    public String nama, tipeUnit, pekerjaan, metodeBayar, status;
    public int lamaTinggal, rasioSewa, riwayatTerlambat;

    public static Penyewa dariBaris(String[] r) {
        Penyewa p = new Penyewa();
        p.nama = r[0];
        p.tipeUnit = r[1];
        p.pekerjaan = r[2];
        p.metodeBayar = r[3];
        p.lamaTinggal = (int) Double.parseDouble(r[4]);
        p.rasioSewa = (int) Double.parseDouble(r[5]);
        p.riwayatTerlambat = (int) Double.parseDouble(r[6]);
        p.status = r[7];
        return p;
    }

    public String[] keBaris() {
        return new String[]{nama, tipeUnit, pekerjaan, metodeBayar, String.valueOf(lamaTinggal),
            String.valueOf(rasioSewa), String.valueOf(riwayatTerlambat), status};
    }
}
