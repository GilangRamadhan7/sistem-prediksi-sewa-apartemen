package dao;

import config.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Penyewa;

public class PenyewaDAO {

    private final KoneksiDatabase k = KoneksiDatabase.getInstance();

    public void inisialisasi() throws Exception {
        try (Connection c = k.buka(false); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + k.name + "` CHARACTER SET utf8 COLLATE utf8_general_ci");
        }
        try (Connection c = k.buka(true); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS penyewa ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "nama VARCHAR(100) NOT NULL,"
                    + "tipe_unit VARCHAR(30) NOT NULL,"
                    + "pekerjaan VARCHAR(30) NOT NULL,"
                    + "metode_bayar VARCHAR(30) NOT NULL,"
                    + "lama_tinggal INT NOT NULL,"
                    + "rasio_sewa INT NOT NULL,"
                    + "riwayat_terlambat INT NOT NULL,"
                    + "status_pembayaran VARCHAR(20) NOT NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
        }
    }

    public List<Penyewa> semua() throws Exception {
        List<Penyewa> l = new ArrayList<Penyewa>();
        try (Connection c = k.buka(true); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT nama,tipe_unit,pekerjaan,metode_bayar,lama_tinggal,rasio_sewa,"
                        + "riwayat_terlambat,status_pembayaran FROM penyewa ORDER BY id")) {
            while (rs.next()) {
                Penyewa p = new Penyewa();
                p.nama = rs.getString(1);
                p.tipeUnit = rs.getString(2);
                p.pekerjaan = rs.getString(3);
                p.metodeBayar = rs.getString(4);
                p.lamaTinggal = rs.getInt(5);
                p.rasioSewa = rs.getInt(6);
                p.riwayatTerlambat = rs.getInt(7);
                p.status = rs.getString(8);
                l.add(p);
            }
        }
        return l;
    }

    /**
     * Mengganti seluruh isi tabel dengan data yang diberikan (satu transaksi).
     */
    public int simpanSemua(List<Penyewa> data) throws Exception {
        try (Connection c = k.buka(true)) {
            c.setAutoCommit(false);
            try {
                try (Statement s = c.createStatement()) {
                    s.executeUpdate("DELETE FROM penyewa");
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO penyewa (nama,tipe_unit,pekerjaan,metode_bayar,"
                        + "lama_tinggal,rasio_sewa,riwayat_terlambat,status_pembayaran) VALUES (?,?,?,?,?,?,?,?)")) {
                    for (Penyewa p : data) {
                        ps.setString(1, p.nama);
                        ps.setString(2, p.tipeUnit);
                        ps.setString(3, p.pekerjaan);
                        ps.setString(4, p.metodeBayar);
                        ps.setInt(5, p.lamaTinggal);
                        ps.setInt(6, p.rasioSewa);
                        ps.setInt(7, p.riwayatTerlambat);
                        ps.setString(8, p.status);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
        return data.size();
    }
}
