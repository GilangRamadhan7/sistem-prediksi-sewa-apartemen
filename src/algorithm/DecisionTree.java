package algorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Node;
import util.Format;

import static config.Konstanta.*;

public class DecisionTree {

    public int maxDepth = 4, minSamples = 4;
    public final StringBuilder log = new StringBuilder();
    public Node root;
    public int nodeCount, leafCount, depthReached;

    // ---------- rumus dasar ----------
    static double log2(double x) {
        return Math.log(x) / Math.log(2);
    }

    public static double entropy(int a, int b) {
        int n = a + b;
        if (n == 0 || a == 0 || b == 0) {
            return 0;
        }
        double p = (double) a / n, q = (double) b / n;
        return -(p * log2(p) + q * log2(q));
    }

    /**
     * Hitung jumlah kelas: [0]=Terlambat, [1]=Tepat Waktu.
     */
    public static int[] hitungKelas(List<String[]> rows) {
        int l = 0;
        for (String[] x : rows) {
            if (x[IDX_LABEL].equals(LATE)) {
                l++;
            }
        }
        return new int[]{l, rows.size() - l};
    }

    // ---------- pelatihan ----------
    public void fit(List<String[]> rows) {
        log.setLength(0);
        nodeCount = leafCount = depthReached = 0;
        log.append("=== PROSES PEMBENTUKAN POHON KEPUTUSAN (C4.5) ===\n");
        log.append("Rumus: Entropy(S) = -p1*log2(p1) - p2*log2(p2)\n");
        log.append("       Gain(S,A)  = Entropy(S) - SUM (|Sv|/|S|) * Entropy(Sv)\n");
        log.append("       GainRatio  = Gain / SplitInfo\n");
        log.append("Parameter: kedalaman maks = ").append(maxDepth).append(", min sampel = ").append(minSamples).append("\n\n");
        root = build(rows, new boolean[NF], 0, "AKAR");
    }

    private Node build(List<String[]> rows, boolean[] used, int depth, String name) {
        Node nd = new Node();
        nodeCount++;
        depthReached = Math.max(depthReached, depth);
        int[] c = hitungKelas(rows);
        nd.late = c[0];
        nd.ontime = c[1];
        nd.label = c[0] >= c[1] ? LATE : ONTIME;
        double h = entropy(c[0], c[1]);
        String ind = Format.indent(depth);
        log.append(ind).append("> Node [").append(name).append("]  n=").append(rows.size())
                .append("  (Terlambat=").append(c[0]).append(", Tepat Waktu=").append(c[1]).append(")  Entropy=").append(Format.f4(h)).append("\n");

        if (h == 0 || depth >= maxDepth || rows.size() < minSamples) {
            String why = h == 0 ? "data sudah murni" : depth >= maxDepth ? "kedalaman maksimum tercapai" : "sampel terlalu sedikit";
            log.append(ind).append("  # DAUN -> ").append(nd.label).append("  (").append(why).append(")\n\n");
            leafCount++;
            return nd;
        }

        int best = -1;
        double bestGR = -1, bestGain = 0, bestThr = 0;
        for (int a = 0; a < NF; a++) {
            double gain, gr, thr = 0;
            if (!NUM[a]) {
                if (used[a]) {
                    continue;
                }
                Map<String, List<String[]>> g = kelompok(rows, a);
                if (g.size() < 2) {
                    continue;
                }
                double rem = 0, si = 0;
                for (List<String[]> s : g.values()) {
                    double w = (double) s.size() / rows.size();
                    int[] cc = hitungKelas(s);
                    rem += w * entropy(cc[0], cc[1]);
                    si -= w * log2(w);
                }
                gain = h - rem;
                gr = si > 0 ? gain / si : 0;
            } else {
                final int fa = a;
                List<String[]> s = new ArrayList<String[]>(rows);
                s.sort(Comparator.comparingDouble((String[] r) -> Double.parseDouble(r[1 + fa])));
                int n = s.size(), leftLate = 0;
                double bg = -1, bgr = 0, bt = 0;
                for (int i = 0; i < n - 1; i++) {
                    if (s.get(i)[IDX_LABEL].equals(LATE)) {
                        leftLate++;
                    }
                    double v1 = Double.parseDouble(s.get(i)[1 + a]), v2 = Double.parseDouble(s.get(i + 1)[1 + a]);
                    if (v1 == v2) {
                        continue;
                    }
                    int ln = i + 1, rn = n - ln;
                    double wl = (double) ln / n, wr = (double) rn / n;
                    double rem = wl * entropy(leftLate, ln - leftLate) + wr * entropy(c[0] - leftLate, rn - (c[0] - leftLate));
                    double gg = h - rem, si = -(wl * log2(wl) + wr * log2(wr));
                    double rr = si > 0 ? gg / si : 0;
                    if (rr > bgr || bg < 0) {
                        bg = gg;
                        bgr = rr;
                        bt = (v1 + v2) / 2.0;
                    }
                }
                if (bg < 0) {
                    continue;
                }
                gain = bg;
                gr = bgr;
                thr = bt;
            }
            log.append(ind).append("   - ").append(String.format("%-16s", SHORT[a])).append(" Gain=").append(Format.f4(gain))
                    .append("  GainRatio=").append(Format.f4(gr)).append(NUM[a] ? "  (ambang " + Format.fmt(thr) + ")" : "").append("\n");
            if (gain > 1e-4 && gr > bestGR) {
                bestGR = gr;
                bestGain = gain;
                best = a;
                bestThr = thr;
            }
        }

        if (best < 0) {
            log.append(ind).append("  # DAUN -> ").append(nd.label).append("  (tidak ada atribut dengan gain berarti)\n\n");
            leafCount++;
            return nd;
        }
        log.append(ind).append("  * Atribut terbaik: ").append(SHORT[best]).append("  (Gain=").append(Format.f4(bestGain))
                .append(", GainRatio=").append(Format.f4(bestGR)).append(")\n\n");
        nd.attr = best;
        if (!NUM[best]) {
            boolean[] u2 = used.clone();
            u2[best] = true;
            for (Map.Entry<String, List<String[]>> e : kelompok(rows, best).entrySet()) {
                nd.kids.put(e.getKey(), build(e.getValue(), u2, depth + 1, SHORT[best] + " = " + e.getKey()));
            }
        } else {
            nd.thr = bestThr;
            List<String[]> l = new ArrayList<String[]>(), r2 = new ArrayList<String[]>();
            for (String[] r : rows) {
                (Double.parseDouble(r[1 + best]) <= bestThr ? l : r2).add(r);
            }
            nd.lo = build(l, used, depth + 1, SHORT[best] + " <= " + Format.fmt(bestThr));
            nd.hi = build(r2, used, depth + 1, SHORT[best] + " > " + Format.fmt(bestThr));
        }
        return nd;
    }

    private static Map<String, List<String[]>> kelompok(List<String[]> rows, int a) {
        Map<String, List<String[]>> g = new LinkedHashMap<String, List<String[]>>();
        for (String[] r : rows) {
            List<String[]> l = g.get(r[1 + a]);
            if (l == null) {
                l = new ArrayList<String[]>();
                g.put(r[1 + a], l);
            }
            l.add(r);
        }
        return g;
    }

    // ---------- prediksi ----------
    /**
     * f = 6 nilai fitur. nodes/conds diisi jalur keputusan. Mengembalikan
     * simpul daun.
     */
    public Node predict(String[] f, List<Node> nodes, List<String> conds) {
        Node cur = root;
        nodes.add(cur);
        while (!cur.leaf()) {
            Node nx;
            String cond;
            if (NUM[cur.attr]) {
                boolean le = Double.parseDouble(f[cur.attr]) <= cur.thr;
                nx = le ? cur.lo : cur.hi;
                cond = SHORT[cur.attr] + (le ? " ≤ " : " > ") + Format.fmt(cur.thr);
            } else {
                nx = cur.kids.get(f[cur.attr]);
                cond = SHORT[cur.attr] + " = " + f[cur.attr];
                if (nx == null) {
                    break;
                }
            }
            conds.add(cond);
            cur = nx;
            nodes.add(cur);
        }
        return cur;
    }

    // ---------- aturan IF-THEN ----------
    public void rules(Node n, List<String> pre, StringBuilder sb) {
        if (n.leaf()) {
            sb.append("IF   ").append(pre.isEmpty() ? "(semua kondisi)" : String.join("\n AND ", pre))
                    .append("\nTHEN Status = ").append(n.label).append("   [").append(n.n()).append(" sampel: ")
                    .append(n.late).append(" terlambat / ").append(n.ontime).append(" tepat waktu]\n\n");
            return;
        }
        for (Map.Entry<String, Node> e : n.ch()) {
            pre.add(NUM[n.attr] ? SHORT[n.attr] + " " + e.getKey() : SHORT[n.attr] + " = " + e.getKey());
            rules(e.getValue(), pre, sb);
            pre.remove(pre.size() - 1);
        }
    }
}
