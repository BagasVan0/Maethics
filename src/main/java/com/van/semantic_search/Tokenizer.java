package com.van.semantic_search;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Tokenizer {

    private static final Set<String> STOPWORDS = Set.of(
            "the", "and", "for", "with", "that", "this", "from",
            "yang", "dan", "di", "ke", "dari", "untuk", "dengan", "itu", "ini");

    private static final Set<String> KEEP_AS_IS = Set.of(
            "chaos", "series", "species", "cosmos", "ethos", "pathos", "kudos");

    public static List<String> tokenize(String text) {
        String clean = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");

        List<String> result = new ArrayList<>();
        for (String word : clean.split("[^\\p{L}\\p{N}]+")) {
            if (word.length() > 2 && !STOPWORDS.contains(word)) {
                result.add(stem(word));
            }
        }
        return result;
    }

    public static boolean isStopword(String w) {
        return STOPWORDS.contains(w);
    }

    static String stem(String w) {
        if (KEEP_AS_IS.contains(w)) {
            return w;
        }
        if (w.length() > 4 && w.endsWith("ies")) {
            return w.substring(0, w.length() - 3) + "y";
        }
        if (w.length() > 3 && w.endsWith("s") && !w.endsWith("ss") && !w.endsWith("us") && !w.endsWith("is")) {
            return w.substring(0, w.length() - 1);
        }
        return w;
    }

    public static void main(String[] args) {
        System.out.println(tokenize("The Primes and Theories of Black Holes, Gödel's Analysis"));
        System.out.println(tokenize("Chaos, Time Series and the Basis of Analysis"));
    }
}