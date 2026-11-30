package view;

import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import static config.Konstanta.*;

public final class PenyewaDialog {

    private PenyewaDialog() {
    }

    public static String[] tampil(Component parent, String[] ex) {
        JTextField nama = new JTextField(ex == null ? "" : ex[0], 18);
        JComboBox<String> tipe = new JComboBox<String>(OPT[0]), kerja = new JComboBox<String>(OPT[1]),
                bayar = new JComboBox<String>(OPT[2]),
                st = new JComboBox<String>(new String[]{ONTIME, LATE});
        JSpinner lama = new JSpinner(new SpinnerNumberModel(12, 0, 600, 1)),
                rasio = new JSpinner(new SpinnerNumberModel(30, 1, 100, 1)),
                riw = new JSpinner(new SpinnerNumberModel(0, 0, 12, 1));
        if (ex != null) {
            tipe.setSelectedItem(ex[1]);
            kerja.setSelectedItem(ex[2]);
            bayar.setSelectedItem(ex[3]);
            lama.setValue((int) Double.parseDouble(ex[4]));
            rasio.setValue((int) Double.parseDouble(ex[5]));
            riw.setValue((int) Double.parseDouble(ex[6]));
            st.setSelectedItem(ex[7]);
        }
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Nama Penyewa"));
        p.add(nama);
        p.add(new JLabel("Tipe Unit"));
        p.add(tipe);
        p.add(new JLabel("Pekerjaan"));
        p.add(kerja);
        p.add(new JLabel("Metode Bayar"));
        p.add(bayar);
        p.add(new JLabel("Lama Tinggal (bulan)"));
        p.add(lama);
        p.add(new JLabel("Rasio Sewa/Penghasilan (%)"));
        p.add(rasio);
        p.add(new JLabel("Riwayat Terlambat (x/12 bln)"));
        p.add(riw);
        p.add(new JLabel("Status Pembayaran"));
        p.add(st);
        int r = JOptionPane.showConfirmDialog(parent, p, ex == null ? "Tambah Data Penyewa" : "Ubah Data Penyewa",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return null;
        }
        if (nama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Nama tidak boleh kosong.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int lamaBulan = (Integer) lama.getValue();
        int kaliTerlambat = (Integer) riw.getValue();
        if (kaliTerlambat > lamaBulan) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Riwayat terlambat tidak boleh melebihi lama tinggal (" + lamaBulan + " bulan).",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return new String[]{nama.getText().trim(), (String) tipe.getSelectedItem(), (String) kerja.getSelectedItem(),
            (String) bayar.getSelectedItem(), String.valueOf(lama.getValue()), String.valueOf(rasio.getValue()),
            String.valueOf(riw.getValue()), (String) st.getSelectedItem()};
    }
}
