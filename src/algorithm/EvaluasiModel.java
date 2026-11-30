package algorithm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.Node;

import static config.Konstanta.*;

public class EvaluasiModel {

    public int tp, fp, fn, tn, total;

    public final List<Object[]> detail = new ArrayList<Object[]>();

    public static EvaluasiModel hitung(DecisionTree model, List<String[]> data) {
        EvaluasiModel e = new EvaluasiModel();
        e.total = data.size();
        for (String[] r : data) {
            String[] f = Arrays.copyOfRange(r, 1, 7);
            String pred = model.predict(f, new ArrayList<Node>(), new ArrayList<String>()).label;
            boolean a = r[IDX_LABEL].equals(LATE), b = pred.equals(LATE);
            if (a && b) {
                e.tp++;
            } else if (!a && b) {
                e.fp++;
            } else if (a) {
                e.fn++;
            } else {
                e.tn++;
            }
            e.detail.add(new Object[]{r[0], r[IDX_LABEL], pred, a == b ? "Benar" : "Salah"});
        }
        return e;
    }

    public double akurasi() {
        return total == 0 ? 0 : (double) (tp + tn) / total;
    }

    public double presisi() {
        return tp + fp == 0 ? 0 : (double) tp / (tp + fp);
    }

    public double recall() {
        return tp + fn == 0 ? 0 : (double) tp / (tp + fn);
    }

    public double f1() {
        double p = presisi(), r = recall();
        return p + r == 0 ? 0 : 2 * p * r / (p + r);
    }
}
