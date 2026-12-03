package com.van.semantic_search;

import java.util.*;

public class TfIdfIndex {

    private static final int LSA_DIMENSIONS = 100;
    private static final int LSA_ITERATIONS = 8;
    private static final double WEIGHT_TFIDF = 0.6;
    private static final double MIN_SCORE = 0.15;

    private final List<Doc> docs = new ArrayList<>();
    private final List<Map<String, Double>> vectors = new ArrayList<>();
    private final Map<String, Double> idf = new HashMap<>();
    private Lsa lsa;

    public void add(Doc doc) {
        docs.add(doc);
    }

    public int size() {
        return docs.size();
    }

    public void build() {
        int n = docs.size();
        List<Map<String, Integer>> tfs = new ArrayList<>();
        Map<String, Integer> df = new HashMap<>();

        for (Doc d : docs) {
            Map<String, Integer> tf = new HashMap<>();
            for (String t : Tokenizer.tokenize(d.title() + " " + d.author())) {
                tf.merge(t, 1, Integer::sum);
            }
            tfs.add(tf);
            for (String t : tf.keySet()) {
                df.merge(t, 1, Integer::sum);
            }
        }

        idf.clear();
        for (Map.Entry<String, Integer> e : df.entrySet()) {
            idf.put(e.getKey(), Math.log((1.0 + n) / (1.0 + e.getValue())) + 1.0);
        }

        vectors.clear();
        for (Map<String, Integer> tf : tfs) {
            vectors.add(toVector(tf));
        }

        Map<String, Integer> termIndex = new HashMap<>();
        for (String term : idf.keySet()) {
            termIndex.put(term, termIndex.size());
        }
        long start = System.currentTimeMillis();
        lsa = new Lsa(vectors, termIndex, LSA_DIMENSIONS, LSA_ITERATIONS);
        System.out.println("LSA Ready: " + termIndex.size() + " words, " + (System.currentTimeMillis() - start) + " ms");
    }

    private Map<String, Double> toVector(Map<String, Integer> tf) {
        Map<String, Double> v = new HashMap<>();
        double sumSquare = 0;
        for (Map.Entry<String, Integer> e : tf.entrySet()) {
            Double w = idf.get(e.getKey());
            if (w == null) continue;
            double weight = (1 + Math.log(e.getValue())) * w;
            v.put(e.getKey(), weight);
            sumSquare += weight * weight;
        }
        double length = Math.sqrt(sumSquare);
        if (length > 0) {
            for (Map.Entry<String, Double> e : v.entrySet()) {
                e.setValue(e.getValue() / length);
            }
        }
        return v;
    }

    private double dot(Map<String, Double> a, Map<String, Double> b) {
        double result = 0;
        for (Map.Entry<String, Double> e : a.entrySet()) {
            Double another = b.get(e.getKey());
            if (another != null) result += e.getValue() * another;
        }
        return result;
    }

    private String correct(String term) {
        if (idf.containsKey(term) || term.length() < 4) return term;
        String best = term;
        int bestDist = Integer.MAX_VALUE;
        double bestIdf = Double.MAX_VALUE;
        for (Map.Entry<String, Double> e : idf.entrySet()) {
            String cand = e.getKey();
            if (Math.abs(cand.length() - term.length()) > 1) continue;
            int d = distance(term, cand);
            if (d > 1) continue;
            if (d < bestDist || (d == bestDist && e.getValue() < bestIdf)) {
                best = cand;
                bestDist = d;
                bestIdf = e.getValue();
            }
        }
        return best;
    }

    private static int distance(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) d[i][0] = i;
        for (int j = 0; j <= b.length(); j++) d[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + cost);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt((j - 1))) {
                    d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
                }
            }
        }
        return d[a.length()][b.length()];
    }

    public List<Hit> search(String query, int k) {
        List<Hit> all = searchAll(query);
        return all.subList(0, Math.min(k, all.size()));
    }

    public List<Hit> searchAll(String query) {
        Map<String, Integer> tf = new HashMap<>();
        for (String t : Tokenizer.tokenize(query)) {
            tf.merge(correct(t), 1, Integer::sum);
        }
        Map<String, Double> q = toVector(tf);
        if (q.isEmpty()) return List.of();

        double[] themeScores = lsa.scores(q);

        List<Hit> hits = new ArrayList<>();
        for (int i = 0; i < docs.size(); i++) {
            double exact = dot(q, vectors.get(i));
            double theme = Math.max(0, themeScores[i]);
            double score = WEIGHT_TFIDF * exact + (1 - WEIGHT_TFIDF) * theme;
            if (score >= MIN_SCORE) {
                Doc doc = docs.get(i);
                hits.add(new Hit(doc.title(), doc.author(), score));
            }
        }
        hits.sort(Comparator.comparingDouble(Hit::score).reversed());
        return hits;
    }
}