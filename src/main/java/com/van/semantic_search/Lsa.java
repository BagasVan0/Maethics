package com.van.semantic_search;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class Lsa {
    
    private final int terms;
    private final int k;
    private final Map<String, Integer> termIndex;
    private final double[][] axes;
    private final double[][] docEmb;

    public Lsa(List<Map<String, Double>> vectors, Map<String, Integer> termIndex, int k, int iterations) {
        this.termIndex = termIndex;
        this.terms = termIndex.size();
        int m = vectors.size();
        this.k = Math.max(1, Math.min(k, Math.min(m, terms)));
        int[][] cols = new int[m][];
        double[][] vals = new double[m][];
        for (int d = 0; d < m; d++) {
            Map<String, Double> v = vectors.get(d);
            cols[d] = new int[v.size()];
            vals[d] = new double[v.size()];
            int p = 0;
            for (Map.Entry<String, Double> e : v.entrySet()) {
                cols[d][p] = termIndex.get(e.getKey());
                vals[d][p] = e.getValue();
                p++;
            }
        }

        Random rnd = new Random(42);
        double[][] q = new double[terms][this.k];
        for (double[] row : q) for (int j = 0; j < this.k; j++) row[j] = rnd.nextGaussian();
        orthonormalize(q);

        for (int it = 0; it < iterations; it++) {
            double[][] y = multiply(cols, vals, q, m);
            orthonormalize(y);
            q = multiplyTransposed(cols, vals, y, terms);
            orthonormalize(q);
        }
        this.axes = q;
        this.docEmb = multiply(cols, vals, q ,m);
        for (double[] row : docEmb) normalize(row);
    }

    private double[][] multiply(int[][] cols, double[][] vals, double[][] q, int m) {
        double[][] y = new double [m][k];
        for (int d = 0; d < m; d++) {
            for (int p = 0; p < cols[d].length; p++) {
                double v = vals[d][p];
                double[] qr = q[cols[d][p]];
                for (int j = 0; j < k; j++) y[d][j] += v * qr[j];
            }
        }
        return y;
    }

    private double[][] multiplyTransposed(int[][] cols, double[][] vals, double[][] y, int n) {
        double[][] z = new double[n][k];
        for (int d = 0; d < cols.length; d++) {
            for (int p = 0; p < cols[d].length; p++) {
                double v = vals[d][p];
                double[] zr = z[cols[d][p]];
                for (int j = 0; j < k; j++) zr[j] += v * y[d][j];
            }
        }
        return z;
    }

    private void orthonormalize(double[][] mat) {
        for (int j = 0; j < k; j++) {
            for (int i = 0; i < j; i++) {
                double dot = 0;
                for (double[] row : mat) dot += row[i] * row[j];
                for (double[] row : mat) row[j] -= dot * row[i];
            }
            double norm = 0;
            for (double[] row : mat) norm += row[j] * row[j];
            norm = Math.sqrt(norm);
            for (double[] row : mat) row [j] = norm > 1e-12 ? row[j] / norm : 0;
        }
    }

    private static void normalize(double[] v) {
        double s = 0;
        for (double x : v) s += x * x;
        s = Math.sqrt(s);
        if (s > 0) for (int j = 0; j < v.length; j++) v[j] /= s;
    }

    public double[] scores(Map<String, Double> query) {
        double[] qe = new double[k];
        for (Map.Entry<String, Double> e : query.entrySet()) {
            Integer t = termIndex.get(e.getKey());
            if (t == null) continue;
            for (int j = 0; j < k; j++) qe[j] += e.getValue() * axes[t][j];
        }
        normalize(qe);
        double[] out = new double[docEmb.length];
        for (int d = 0; d < out.length; d++) {
            double s = 0;
            for (int j = 0; j < k; j++) s += qe[j] * docEmb[d][j];
            out[d] = s;
        }
        return out;
    }

    double[][] axes() {
        return axes;
    }
}
