package view;

import config.KoneksiDatabase;
import dao.PenyewaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Penyewa;
import util.CsvUtil;
import util.DataContoh;

import static config.Konstanta.*;

/** Tab 1: data penyewa (CRUD tabel, CSV, dan sinkronisasi MySQL). */
public class DataPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel ringkasan = new JLabel(), dbInfo = new JLabel("  Belum terhubung");
    private final Consumer<String> status;
    private final PenyewaDAO dao = new PenyewaDAO();

    public DataPanel(Consumer<String> status) {
        super(new BorderLayout(8, 8));
        this.status = status;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        model = new DefaultTableModel(COLS, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (c == 7 && !s) comp.setForeground(LATE.equals(v) ? RED : GREEN);
                else if (!s) comp.setForeground(Color.BLACK);
                return comp;
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // baris tombol data
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton bAdd = new JButton("Tambah"), bEdit = new JButton("Ubah"), bDel = new JButton("Hapus"),
                bSample = new JButton("Muat Data Contoh"), bImp = new JButton("Impor CSV"), bExp = new JButton("Ekspor CSV");
        bar.add(bAdd); bar.add(bEdit); bar.add(bDel); bar.add(bSample); bar.add(bImp); bar.add(bExp);
        ringkasan.setFont(new Font("SansSerif", Font.BOLD, 12));
        JPanel baris1 = new JPanel(new BorderLayout());
        baris1.add(bar, BorderLayout.WEST);
        baris1.add(ringkasan, BorderLayout.EAST);

        // baris tombol database
        JPanel dbBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        dbBar.setBorder(BorderFactory.createTitledBorder("Database MySQL"));
        JButton bCfg = new JButton("Koneksi MySQL..."), bSave = new JButton("Simpan ke MySQL"), bLoad = new JButton("Muat dari MySQL");
        dbBar.add(bCfg); dbBar.add(bSave); dbBar.add(bLoad); dbBar.add(dbInfo);

        JPanel north = new JPanel(new GridLayout(2, 1));
        north.add(baris1);
        north.add(dbBar);
        add(north, BorderLayout.NORTH);

        bAdd.addActionListener(e -> tambah());
        bEdit.addActionListener(e -> ubah());
        bDel.addActionListener(e -> hapus());
        bSample.addActionListener(e -> muatContoh());
        bImp.addActionListener(e -> impor());
        bExp.addActionListener(e -> ekspor());
        bCfg.addActionListener(e -> konfigurasiDb());
        bSave.addActionListener(e -> simpanDb());
        bLoad.addActionListener(e -> muatDb());

        muatContoh();
    }

    // ---------- akses data ----------
    public List<String[]> getRows() {
        List<String[]> l = new ArrayList<String[]>();
        for (int i = 0; i < model.getRowCount(); i++) {
            String[] r = new String[8];
            for (int j = 0; j < 8; j++) r[j] = String.valueOf(model.getValueAt(i, j));
            l.add(r);
        }
        return l;
    }

    public void setRows(List<String[]> rows) {
        model.setRowCount(0);
        for (String[] r : rows) model.addRow(r);
        refreshRingkasan();
    }

    private void refreshRingkasan() {
        List<String[]> r = getRows();
        int l = algorithm.DecisionTree.hitungKelas(r)[0];
        ringkasan.setText("Total: " + r.size() + " data  |  Terlambat: " + l + "  |  Tepat Waktu: " + (r.size() - l) + "   ");
    }

    // ---------- aksi tabel ----------
    private void tambah() {
        String[] r = PenyewaDialog.tampil(this, null);
        if (r != null) { model.addRow(r); refreshRingkasan(); }
    }

    private void ubah() {
        int v = table.getSelectedRow();
        if (v < 0) { JOptionPane.showMessageDialog(this, "Pilih satu baris terlebih dahulu."); return; }
        int m = table.convertRowIndexToModel(v);
        String[] cur = new String[8];
        for (int i = 0; i < 8; i++) cur[i] = String.valueOf(model.getValueAt(m, i));
        String[] r = PenyewaDialog.tampil(this, cur);
        if (r != null) {
            for (int i = 0; i < 8; i++) model.setValueAt(r[i], m, i);
            refreshRingkasan();
        }
    }

    private void hapus() {
        int[] sel = table.getSelectedRows();
        if (sel.length == 0) { JOptionPane.showMessageDialog(this, "Pilih baris yang akan dihapus."); return; }
        for (int i = sel.length - 1; i >= 0; i--) model.removeRow(table.convertRowIndexToModel(sel[i]));
        refreshRingkasan();
    }

    private void muatContoh() {
        setRows(DataContoh.buat(100));
        status.accept("  100 data contoh dimuat.");
    }

    // ---------- CSV ----------
    private void impor() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            List<String[]> l = CsvUtil.baca(fc.getSelectedFile());
            setRows(l);
            status.accept("  " + l.size() + " baris berhasil diimpor.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal impor CSV: " + ex.getMessage() + "\nFormat: " + String.join(",", COLS),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ekspor() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("data_penyewa.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            CsvUtil.tulis(fc.getSelectedFile(), getRows());
            status.accept("  Data berhasil diekspor.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor: " + ex.getMessage());
        }
    }

    // ---------- MySQL ----------
    private void konfigurasiDb() {
        if (!KoneksiDialog.tampil(this)) return;
        try {
            dao.inisialisasi();
            dbInfo.setText("  Terhubung: " + KoneksiDatabase.getInstance().ringkas());
            JOptionPane.showMessageDialog(this, "Koneksi berhasil.\nDatabase dan tabel penyewa siap digunakan.");
        } catch (Throwable ex) {
            dbInfo.setText("  Gagal terhubung");
            tampilkanErrorDb(ex);
        }
    }

    private void simpanDb() {
        List<String[]> r = getRows();
        if (r.isEmpty()) { JOptionPane.showMessageDialog(this, "Tidak ada data untuk disimpan."); return; }
        if (JOptionPane.showConfirmDialog(this, "Data lama di tabel penyewa akan diganti dengan " + r.size()
                + " data pada tabel ini. Lanjutkan?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.inisialisasi();
            List<Penyewa> data = new ArrayList<Penyewa>();
            for (String[] row : r) data.add(Penyewa.dariBaris(row));
            int n = dao.simpanSemua(data);
            dbInfo.setText("  Terhubung: " + KoneksiDatabase.getInstance().ringkas());
            status.accept("  " + n + " data disimpan ke MySQL.");
        } catch (Throwable ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void muatDb() {
        try {
            dao.inisialisasi();
            List<Penyewa> l = dao.semua();
            if (l.isEmpty()) { JOptionPane.showMessageDialog(this, "Tabel penyewa masih kosong."); return; }
            List<String[]> rows = new ArrayList<String[]>();
            for (Penyewa p : l) rows.add(p.keBaris());
            setRows(rows);
            dbInfo.setText("  Terhubung: " + KoneksiDatabase.getInstance().ringkas());
            status.accept("  " + l.size() + " data dimuat dari MySQL.");
        } catch (Throwable ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void tampilkanErrorDb(Throwable ex) {
        String m;
        if (ex instanceof ClassNotFoundException || ex instanceof NoClassDefFoundError)
            m = "Library driver MySQL tidak ditemukan.\nPastikan file .jar MySQL Connector ada di folder lib\n"
                    + "dan sudah ditambahkan pada Libraries project.\n(" + ex.getMessage() + ")";
        else m = String.valueOf(ex.getMessage());
        JOptionPane.showMessageDialog(this, m, "Error MySQL", JOptionPane.ERROR_MESSAGE);
    }
}
