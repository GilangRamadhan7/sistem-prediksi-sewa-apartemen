package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import service.ModelService;

import static config.Konstanta.*;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JLabel statusBar = new JLabel("  Siap. Muat data contoh atau tambahkan data penyewa, lalu latih model.");

    public MainFrame() {
        super(JUDUL + " - Decision Tree");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // header
        JPanel head = new JPanel(new GridLayout(2, 1));
        head.setBackground(NAVY);
        head.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel t1 = new JLabel(JUDUL.toUpperCase());
        t1.setFont(new Font("SansSerif", Font.BOLD, 20));
        t1.setForeground(Color.WHITE);
        JLabel t2 = new JLabel(SUBJUDUL);
        t2.setForeground(new Color(190, 210, 240));
        head.add(t1);
        head.add(t2);
        add(head, BorderLayout.NORTH);

        // komponen
        final ModelService svc = new ModelService();
        final JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        DataPanel dataPanel = new DataPanel(this::setStatus);
        final EvalPanel evalPanel = new EvalPanel(svc);
        final PredictPanel predictPanel = new PredictPanel(svc, this::setStatus, () -> tabs.setSelectedIndex(1));
        TrainPanel trainPanel = new TrainPanel(svc, dataPanel, this::setStatus, () -> {
            evalPanel.refresh();
            predictPanel.refresh();
        });

        tabs.addTab("1. Data Penyewa", dataPanel);
        tabs.addTab("2. Pelatihan & Pohon Keputusan", trainPanel);
        tabs.addTab("3. Evaluasi Model", evalPanel);
        tabs.addTab("4. Prediksi Penyewa Baru", predictPanel);
        add(tabs, BorderLayout.CENTER);

        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(statusBar, BorderLayout.SOUTH);
    }

    public void setStatus(String s) {
        statusBar.setText(s);
    }
}
