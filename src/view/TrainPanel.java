package view;

import algorithm.DecisionTree;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.SpinnerNumberModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import model.Node;
import service.ModelService;

import static config.Konstanta.*;

public class TrainPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ModelService svc;
    private final DataPanel dataPanel;
    private final Consumer<String> status;
    private final Runnable onTrained;

    private final JSpinner spTrain = new JSpinner(new SpinnerNumberModel(80, 50, 100, 5));
    private final JSpinner spDepth = new JSpinner(new SpinnerNumberModel(4, 1, 10, 1));
    private final JSpinner spMin = new JSpinner(new SpinnerNumberModel(4, 2, 50, 1));
    private final TreePanel treePanel = new TreePanel();
    private final JTree jtree = new JTree(new DefaultMutableTreeNode("Belum ada model"));
    private final JTextArea rulesArea = mono(), logArea = mono();
    private final JTabbedPane treeTabs = new JTabbedPane();

    public TrainPanel(ModelService svc, DataPanel dataPanel, Consumer<String> status, Runnable onTrained) {
        super(new BorderLayout(8, 8));
        this.svc = svc;
        this.dataPanel = dataPanel;
        this.status = status;
        this.onTrained = onTrained;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel ctl = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        ctl.setBorder(BorderFactory.createTitledBorder("Parameter Algoritma"));
        JButton bTrain = new JButton("Latih Model");
        bTrain.setFont(bTrain.getFont().deriveFont(Font.BOLD));
        bTrain.setBackground(NAVY);
        bTrain.setForeground(java.awt.Color.WHITE);
        ctl.add(new JLabel("Data latih (%)"));
        ctl.add(spTrain);
        ctl.add(new JLabel("Kedalaman maks"));
        ctl.add(spDepth);
        ctl.add(new JLabel("Min sampel/node"));
        ctl.add(spMin);
        ctl.add(bTrain);
        add(ctl, BorderLayout.NORTH);

        treeTabs.addTab("Visualisasi Pohon", new JScrollPane(treePanel));
        treeTabs.addTab("Struktur Pohon", new JScrollPane(jtree));
        treeTabs.addTab("Aturan IF-THEN", new JScrollPane(rulesArea));
        treeTabs.addTab("Log Perhitungan Entropy & Gain", new JScrollPane(logArea));
        add(treeTabs, BorderLayout.CENTER);

        bTrain.addActionListener(e -> latih());
    }

    private static JTextArea mono() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        return a;
    }

    /**
     * Dipanggil tombol "Latih Model".
     */
    public void latih() {
        List<String[]> all = dataPanel.getRows();
        if (all.size() < 10) {
            JOptionPane.showMessageDialog(this, "Minimal 10 data diperlukan.");
            return;
        }
        DecisionTree dt = svc.latih(all, (Integer) spTrain.getValue(), (Integer) spDepth.getValue(), (Integer) spMin.getValue());

        treePanel.setTree(dt.root);
        logArea.setText(dt.log.toString());
        logArea.setCaretPosition(0);
        StringBuilder sb = new StringBuilder("ATURAN KLASIFIKASI YANG DIHASILKAN POHON KEPUTUSAN\n====================================================\n\n");
        dt.rules(dt.root, new ArrayList<String>(), sb);
        rulesArea.setText(sb.toString());
        rulesArea.setCaretPosition(0);
        jtree.setModel(new DefaultTreeModel(keSwingTree(dt.root, null)));
        for (int i = 0; i < jtree.getRowCount(); i++) {
            jtree.expandRow(i);
        }
        treeTabs.setSelectedIndex(0);

        status.accept("  Model dilatih: " + svc.getLatih().size() + " data latih, " + svc.getUji().size() + " data uji | "
                + dt.nodeCount + " node, " + dt.leafCount + " daun, kedalaman " + dt.depthReached + ".");
        onTrained.run();
    }

    private DefaultMutableTreeNode keSwingTree(Node n, String edge) {
        String txt = n.leaf() ? "KEPUTUSAN: " + n.label + "  (" + n.late + " telat / " + n.ontime + " tepat)"
                : SHORT[n.attr] + " ?  (n=" + n.n() + ")";
        DefaultMutableTreeNode d = new DefaultMutableTreeNode(edge == null ? "AKAR -> " + txt : edge + "  ->  " + txt);
        for (Map.Entry<String, Node> e : n.ch()) {
            String cond = NUM[n.attr] ? SHORT[n.attr] + " " + e.getKey() : SHORT[n.attr] + " = " + e.getKey();
            d.add(keSwingTree(e.getValue(), cond));
        }
        return d;
    }
}
