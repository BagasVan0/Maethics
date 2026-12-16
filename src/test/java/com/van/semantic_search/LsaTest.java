package com.van.semantic_search;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LsaTest {

    private static final int TERMS = 20;
    private static final int DOCS = 8;
    private static final int K = 3;

    private static List<Map<String, Double>> vectors;
    private static Lsa lsa;

    @BeforeAll
    static void setUp() {
        Random rnd = new Random(7);
        Map<String, Integer> termIndex = new HashMap<>();
        for (int t = 0; t < TERMS; t++) termIndex.put("t" + t, t);
        vectors = new ArrayList<>();
        for (int d = 0; d < DOCS; d++) {
            Map<String, Double> v = new HashMap<>();
            while (v.size() < 5) v.put("t" + rnd.nextInt(TERMS), 0.1 + rnd.nextDouble());
            vectors.add(v);
        }
        lsa = new Lsa(vectors, termIndex, K, 8);
    }

    private static double[] project(Map<String, Double> v) {
        double[][] axes = lsa.axes();
        double[] p = new double[axes[0].length];
        for (Map.Entry<String, Double> e : v.entrySet()) {
            int t = Integer.parseInt(e.getKey().substring(1));
            for (int j = 0; j < p.length; j++) p[j] += e.getValue() * axes[t][j];
        }
        return p;
    }

    private static double cosine(double[] a, double[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return (na == 0 || nb == 0) ? 0.0 : dot / Math.sqrt(na * nb);
    }

    @Test
    void axesAreOrthonormal() {
        double[][] axes = lsa.axes();
        int k = axes[0].length;
        assertEquals(K, k);
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                double dot = 0;
                for (double[] row : axes) dot += row[i] * row[j];
                assertEquals(i == j ? 1.0 : 0.0, dot, 1e-9, "QtQ[" + i + "][" + j + "]");
            }
        }
    }

    @Test
    void scoresEqualCosineOfProjections() {
        for (Map<String, Double> query : vectors) {
            double[] scores = lsa.scores(query);
            assertEquals(DOCS, scores.length);
            for (int d = 0; d < DOCS; d++) {
                double expected = cosine(project(query), project(vectors.get(d)));
                assertEquals(expected, scores[d], 1e-9);
                assertTrue(scores[d] <= 1.0 + 1e-9 && scores[d] >= -1.0 - 1e-9);
            }
        }
    }

    @Test
    void documentScoresItselfAsOne() {
        for (int d = 0; d < DOCS; d++) {
            assertEquals(1.0, lsa.scores(vectors.get(d))[d], 1e-9);
        }
    }

    @Test
    void unknownOrEmptyQueryGivesZeroNotNaN() {
        for (double s : lsa.scores(Map.of("unknown", 1.0))) {
            assertFalse(Double.isNaN(s));
            assertEquals(0.0, s, 1e-12);
        }
        for (double s : lsa.scores(Map.of())) {
            assertFalse(Double.isNaN(s));
            assertEquals(0.0, s, 1e-12);
        }
    }

    @Test
    void rankDeficientDataHasNoNaN() {
        Map<String, Integer> idx = Map.of("a", 0, "b", 1);
        Lsa small = new Lsa(
                List.of(Map.of("a", 0.6, "b", 0.8), Map.of("a", 0.6, "b", 0.8)), idx, 5, 8);
        for (double s : small.scores(Map.of("a", 1.0))) {
            assertFalse(Double.isNaN(s));
        }
    }
}