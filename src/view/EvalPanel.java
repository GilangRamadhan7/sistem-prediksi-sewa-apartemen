package view;

import algorithm.EvaluasiModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import service.ModelService;

import static config.Konstanta.*;

public class EvalPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ModelService svc;
    private final JLabel mAcc, mPrec, mRec, mF1;
    private final JLabel info = new JLabel("Latih model terlebih dahulu pada tab 2.");
    private final JLabel ringkasan = new JLabel("Ringkasan evaluasi akan muncul setelah model dilatih.");
    private final DefaultTableModel cmModel, evalModel;

    public EvalPanel(ModelService svc) {
        super(new BorderLayout(8, 8));
        this.svc = svc;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new GridLayout(1, 4, 10, 0));
        mAcc = metrik("Akurasi", top);
        mPrec = metrik("Presisi (Terlambat)", top);
        mRec = metrik("Recall (Terlambat)", top);
        mF1 = metrik("F1-Score", top);
        JPanel north = new JPanel(new BorderLayout(0, 6));
        north.add(top, BorderLayout.CENTER);
        north.add(info, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        cmModel = new DefaultTableModel(new String[]{"Confusion Matrix", "Prediksi: Terlambat", "Prediksi: Tepat Waktu"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable cm = new JTable(cmModel);
        cm.setRowHeight(30);
        JScrollPane cmS = new JScrollPane(cm);
        cmS.setPreferredSize(new Dimension(400, 100));

        evalModel = new DefaultTableModel(new String[]{"Nama", "Status Aktual", "Hasil Prediksi", "Hasil"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable et = new JTable(evalModel);
        et.setRowHeight(22);
        et.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (!s) {
                    comp.setForeground(c == 3 ? ("Benar".equals(v) ? GREEN : RED) : Color.BLACK);
                }
                return comp;
            }
        });
        JPanel mid = new JPanel(new BorderLayout(6, 6));
        mid.add(cmS, BorderLayout.NORTH);
        JScrollPane es = new JScrollPane(et);
        es.setBorder(BorderFactory.createTitledBorder("Hasil Prediksi pada Data Uji"));
        mid.add(es, BorderLayout.CENTER);
        add(mid, BorderLayout.CENTER);

        ringkasan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 230)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        add(ringkasan, BorderLayout.SOUTH);
    }

    private JLabel metrik(String judul, JPanel parent) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 210, 225)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        JLabel v = new JLabel("-", SwingConstants.LEFT);
        v.setFont(new Font("SansSerif", Font.BOLD, 28));
        v.setForeground(NAVY);
        c.add(new JLabel(judul), BorderLayout.NORTH);
        c.add(v, BorderLayout.CENTER);
        parent.add(c);
        return v;
    }

    /**
     * Dipanggil setelah model dilatih.
     */
    public void refresh() {
        if (!svc.sudahDilatih()) {
            return;
        }
        EvaluasiModel ev = svc.evaluasi();
        double accPct = ev.akurasi() * 100;
        double recPct = ev.recall() * 100;
        mAcc.setText(String.format("%.1f%%", accPct));
        mPrec.setText(String.format("%.1f%%", ev.presisi() * 100));
        mRec.setText(String.format("%.1f%%", recPct));
        mF1.setText(String.format("%.1f%%", ev.f1() * 100));
        info.setText("Evaluasi pada " + (svc.pakaiDataLatihUntukEvaluasi() ? "DATA LATIH (tidak ada data uji)" : "DATA UJI")
                + ": " + ev.total + " sampel  |  Data latih: " + svc.getLatih().size());
        cmModel.setRowCount(0);
        cmModel.addRow(new Object[]{"Aktual: Terlambat", ev.tp, ev.fn});
        cmModel.addRow(new Object[]{"Aktual: Tepat Waktu", ev.fp, ev.tn});
        evalModel.setRowCount(0);
        for (Object[] r : ev.detail) {
            evalModel.addRow(r);
        }

        int benar = ev.tp + ev.tn;
        int salah = ev.fp + ev.fn;
        String catatan = accPct >= 80.0
                ? "Performa klasifikasi tergolong baik."
                : (accPct >= 60.0 ? "Performa cukup, pertimbangkan penyesuaian data/parameter." : "Performa masih rendah, evaluasi ulang dataset.");
        ringkasan.setText(String.format(
                "Ringkasan: %d benar, %d salah dari %d data (Recall Terlambat: %.1f%%) — %s",
                benar, salah, ev.total, recPct, catatan
        ));
    }
}
