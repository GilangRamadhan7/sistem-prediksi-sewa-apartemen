package view;

import algorithm.DecisionTree;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import model.Node;
import service.ModelService;

import static config.Konstanta.*;

/**
 * Tab 4: prediksi penyewa baru beserta jalur keputusan pada pohon.
 */
public class PredictPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ModelService svc;
    private final Consumer<String> status;
    private final Runnable keTabPelatihan;
    private final TreePanel treePanel = new TreePanel();

    private final JTextField pNama = new JTextField("Penyewa Baru", 16);
    private final JComboBox<String> pTipe = new JComboBox<String>(OPT[0]), pKerja = new JComboBox<String>(OPT[1]),
            pBayar = new JComboBox<String>(OPT[2]);
    private final JSpinner pLama = new JSpinner(new SpinnerNumberModel(12, 0, 600, 1)),
            pRasio = new JSpinner(new SpinnerNumberModel(35, 1, 100, 1)),
            pRiw = new JSpinner(new SpinnerNumberModel(1, 0, 12, 1));
    private final JLabel resLabel = new JLabel("— belum ada prediksi —", SwingConstants.CENTER);
    private final JLabel resProb = new JLabel(" ", SwingConstants.CENTER);
    private final JTextArea pathArea = new JTextArea();

    public PredictPanel(ModelService svc, Consumer<String> status, Runnable keTabPelatihan) {
        super(new BorderLayout(10, 10));
        this.svc = svc;
        this.status = status;
        this.keTabPelatihan = keTabPelatihan;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Calon / Penyewa Baru"));
        String[] lab = {"Nama", "Tipe Unit", "Pekerjaan", "Metode Bayar", "Lama Tinggal (bln)",
            "Rasio Sewa/Penghasilan (%)", "Riwayat Terlambat (x/12 bln)"};
        JComponent[] comp = {pNama, pTipe, pKerja, pBayar, pLama, pRasio, pRiw};
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < lab.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            g.weightx = 0;
            form.add(new JLabel(lab[i]), g);
            g.gridx = 1;
            g.weightx = 1;
            form.add(comp[i], g);
        }
        JButton bPred = new JButton("Prediksi");
        bPred.setFont(bPred.getFont().deriveFont(Font.BOLD, 14f));
        bPred.setBackground(NAVY);
        bPred.setForeground(Color.WHITE);
        g.gridx = 0;
        g.gridy = lab.length;
        g.gridwidth = 2;
        g.insets = new Insets(14, 6, 6, 6);
        form.add(bPred, g);

        JPanel res = new JPanel(new BorderLayout(6, 6));
        res.setBorder(BorderFactory.createTitledBorder("Hasil Prediksi"));
        resLabel.setOpaque(true);
        resLabel.setBackground(new Color(235, 238, 243));
        resLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        resLabel.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
        pathArea.setEditable(false);
        pathArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        pathArea.setLineWrap(true);
        pathArea.setWrapStyleWord(true);
        JPanel rt = new JPanel(new BorderLayout());
        rt.add(resLabel, BorderLayout.CENTER);
        rt.add(resProb, BorderLayout.SOUTH);
        res.add(rt, BorderLayout.NORTH);
        res.add(new JScrollPane(pathArea), BorderLayout.CENTER);

        JPanel upper = new JPanel(new GridLayout(1, 2, 10, 0));
        upper.add(form);
        upper.add(res);
        upper.setPreferredSize(new Dimension(100, 330));
        add(upper, BorderLayout.NORTH);

        JScrollPane ts = new JScrollPane(treePanel);
        ts.setBorder(BorderFactory.createTitledBorder("Jalur Keputusan pada Pohon (disorot oranye)"));
        add(ts, BorderLayout.CENTER);

        bPred.addActionListener(e -> prediksi());
    }

    /**
     * Dipanggil setelah model dilatih.
     */
    public void refresh() {
        if (svc.sudahDilatih()) {
            treePanel.setTree(svc.getModel().root);
        }
    }

    private void prediksi() {
        if (!svc.sudahDilatih()) {
            JOptionPane.showMessageDialog(this, "Model belum dilatih. Latih model terlebih dahulu pada tab 2.");
            keTabPelatihan.run();
            return;
        }
        String namaPenyewa = pNama.getText().trim();
        if (namaPenyewa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama penyewa tidak boleh kosong.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int lamaBulan = (Integer) pLama.getValue();
        int riwTerlambat = (Integer) pRiw.getValue();
        if (riwTerlambat > lamaBulan) {
            JOptionPane.showMessageDialog(
                    this,
                    "Riwayat terlambat tidak boleh melebihi lama tinggal (" + lamaBulan + " bulan).",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        DecisionTree model = svc.getModel();
        String[] f = {(String) pTipe.getSelectedItem(), (String) pKerja.getSelectedItem(), (String) pBayar.getSelectedItem(),
            String.valueOf(lamaBulan), String.valueOf(pRasio.getValue()), String.valueOf(riwTerlambat)};
        List<Node> nodes = new ArrayList<Node>();
        List<String> conds = new ArrayList<String>();
        Node leaf = model.predict(f, nodes, conds);
        boolean late = leaf.label.equals(LATE);

        resLabel.setText(late ? "BERISIKO TERLAMBAT" : "DIPREDIKSI TEPAT WAKTU");
        resLabel.setForeground(Color.WHITE);
        resLabel.setBackground(late ? RED : GREEN);
        double pl = leaf.n() == 0 ? 0 : 100.0 * leaf.late / leaf.n();
        String kategoriRisiko = pl >= 70.0 ? "Tinggi" : (pl >= 40.0 ? "Sedang" : "Rendah");
        resProb.setText(String.format("Peluang terlambat: %.1f%% (%s)  (%d dari %d sampel pada daun)", pl, kategoriRisiko, leaf.late, leaf.n()));

        StringBuilder sb = new StringBuilder();
        sb.append("Penyewa : ").append(namaPenyewa).append("\n");
        sb.append("Ringkasan : Risiko ").append(kategoriRisiko).append(String.format(" (%.1f%%)", pl)).append("\n\nJALUR KEPUTUSAN:\n");
        for (int i = 0; i < conds.size(); i++) {
            sb.append(" ").append(i + 1).append(". ").append(conds.get(i)).append("\n");
        }
        sb.append(" => ").append(leaf.label.toUpperCase()).append("\n\nREKOMENDASI:\n");
        if (late) {
            sb.append("- Kirim pengingat pembayaran H-7 dan H-3 jatuh tempo\n- Tawarkan metode Auto-debit\n- Pertimbangkan deposit/jaminan tambahan atau cicilan\n");
        } else {
            sb.append("- Risiko rendah, lanjutkan penagihan rutin\n- Pertimbangkan insentif perpanjangan kontrak\n");
        }
        pathArea.setText(sb.toString());
        pathArea.setCaretPosition(0);
        treePanel.highlight(nodes);
        status.accept("  Prediksi " + namaPenyewa + ": " + leaf.label);
    }
}
