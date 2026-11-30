package model;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.Format;

import static config.Konstanta.NUM;

public class Node {

    public int attr = -1;
    public double thr;
    public String label;
    public int late, ontime;
    public Map<String, Node> kids = new LinkedHashMap<String, Node>();
    public Node lo, hi;

    public boolean leaf() {
        return attr < 0;
    }

    public int n() {
        return late + ontime;
    }

    public List<Map.Entry<String, Node>> ch() {
        List<Map.Entry<String, Node>> l = new ArrayList<Map.Entry<String, Node>>();
        if (attr < 0) {
            return l;
        }
        if (NUM[attr]) {
            l.add(new AbstractMap.SimpleEntry<String, Node>("≤ " + Format.fmt(thr), lo));
            l.add(new AbstractMap.SimpleEntry<String, Node>("> " + Format.fmt(thr), hi));
        } else {
            l.addAll(kids.entrySet());
        }
        return l;
    }
}
