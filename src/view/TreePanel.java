package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JPanel;
import model.Node;

import static config.Konstanta.*;

public class TreePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int W = 150, H = 95, BW = 136, BH = 44;

    private Node root;
    private final Set<Node> hl = new HashSet<Node>();
    private final Map<Node, Point> pos = new HashMap<Node, Point>();
    private int leafIdx, maxD;

    public TreePanel() {
        setBackground(Color.WHITE);
    }

    public void setTree(Node r) {
        root = r;
        hl.clear();
        relayout();
    }

    public void highlight(Collection<Node> ns) {
        hl.clear();
        hl.addAll(ns);
        repaint();
    }

    private void relayout() {
        pos.clear();
        leafIdx = 0;
        maxD = 0;
        if (root != null) {
            lay(root, 0);
        }
        setPreferredSize(new Dimension(Math.max(leafIdx, 1) * W + 40, (maxD + 1) * H + 40));
        revalidate();
        repaint();
    }

    private int lay(Node n, int d) {
        maxD = Math.max(maxD, d);
        int x;
        if (n.leaf()) {
            x = leafIdx * W + W / 2 + 20;
            leafIdx++;
        } else {
            int s = 0;
            List<Map.Entry<String, Node>> c = n.ch();
            for (Map.Entry<String, Node> e : c) {
                s += lay(e.getValue(), d + 1);
            }
            x = s / c.size();
        }
        pos.put(n, new Point(x, d * H + 40));
        return x;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (root == null) {
            g.setColor(Color.GRAY);
            g.setFont(new Font("SansSerif", Font.ITALIC, 14));
            g.drawString("Belum ada model. Klik \"Latih Model\" pada tab Pelatihan.", 30, 40);
            return;
        }
        edges(g, root);
        nodes(g, root);
    }

    private void edges(Graphics2D g, Node n) {
        Point p = pos.get(n);
        for (Map.Entry<String, Node> e : n.ch()) {
            Point c = pos.get(e.getValue());
            boolean on = hl.contains(n) && hl.contains(e.getValue());
            g.setStroke(new BasicStroke(on ? 3f : 1.3f));
            g.setColor(on ? new Color(255, 140, 0) : new Color(120, 130, 145));
            g.drawLine(p.x, p.y + BH / 2, c.x, c.y - BH / 2);
            g.setStroke(new BasicStroke(1f));
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            FontMetrics fm = g.getFontMetrics();
            int mx = (p.x + c.x) / 2, my = (p.y + BH / 2 + c.y - BH / 2) / 2;
            int tw = fm.stringWidth(e.getKey());
            g.setColor(Color.WHITE);
            g.fillRect(mx - tw / 2 - 2, my - 8, tw + 4, 14);
            g.setColor(on ? new Color(200, 100, 0) : Color.DARK_GRAY);
            g.drawString(e.getKey(), mx - tw / 2, my + 3);
            edges(g, e.getValue());
        }
    }

    private void nodes(Graphics2D g, Node n) {
        Point p = pos.get(n);
        Color fill = n.leaf() ? (n.label.equals(LATE) ? new Color(250, 218, 216) : new Color(212, 239, 223)) : new Color(214, 229, 250);
        Color line = n.leaf() ? (n.label.equals(LATE) ? RED : GREEN) : NAVY;
        boolean on = hl.contains(n);
        g.setColor(fill);
        g.fillRoundRect(p.x - BW / 2, p.y - BH / 2, BW, BH, 12, 12);
        g.setStroke(new BasicStroke(on ? 3.5f : 1.5f));
        g.setColor(on ? new Color(255, 140, 0) : line);
        g.drawRoundRect(p.x - BW / 2, p.y - BH / 2, BW, BH, 12, 12);
        g.setStroke(new BasicStroke(1f));
        String l1 = n.leaf() ? n.label.toUpperCase() : SHORT[n.attr] + " ?";
        String l2 = n.leaf() ? "(" + n.late + " telat / " + n.ontime + " tepat)" : "n = " + n.n();
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(l1, p.x - fm.stringWidth(l1) / 2, p.y - 3);
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        fm = g.getFontMetrics();
        g.drawString(l2, p.x - fm.stringWidth(l2) / 2, p.y + 13);
        for (Map.Entry<String, Node> e : n.ch()) {
            nodes(g, e.getValue());
        }
    }
}
