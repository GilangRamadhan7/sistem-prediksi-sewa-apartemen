package service;

import algorithm.DecisionTree;
import algorithm.EvaluasiModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ModelService {

    private DecisionTree model;
    private List<String[]> latih = new ArrayList<String[]>();
    private List<String[]> uji = new ArrayList<String[]>();

    public boolean sudahDilatih() {
        return model != null;
    }

    public DecisionTree getModel() {
        return model;
    }

    public List<String[]> getLatih() {
        return latih;
    }

    public List<String[]> getUji() {
        return uji;
    }

    public DecisionTree latih(List<String[]> semua, int persenLatih, int kedalaman, int minSampel) {
        List<String[]> sh = new ArrayList<String[]>(semua);
        Collections.shuffle(sh, new Random(7));
        int ntr = Math.max(2, Math.min(sh.size(), (int) Math.round(sh.size() * persenLatih / 100.0)));
        latih = new ArrayList<String[]>(sh.subList(0, ntr));
        uji = new ArrayList<String[]>(sh.subList(ntr, sh.size()));
        DecisionTree dt = new DecisionTree();
        dt.maxDepth = kedalaman;
        dt.minSamples = minSampel;
        dt.fit(new ArrayList<String[]>(latih));
        model = dt;
        return dt;
    }

    /**
     * Evaluasi pada data uji (atau data latih bila data uji kosong).
     */
    public EvaluasiModel evaluasi() {
        return EvaluasiModel.hitung(model, uji.isEmpty() ? latih : uji);
    }

    public boolean pakaiDataLatihUntukEvaluasi() {
        return uji.isEmpty();
    }
}
