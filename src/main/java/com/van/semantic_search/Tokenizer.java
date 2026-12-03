package com.van.semantic_search;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.text.Normalizer;

public class Tokenizer {
    
    private static final Set<String> STOPWORDS = Set.of("the", "and", "for", "with", "that", "this", "from", 
                                                                    "yang", "dan", "di", "ke", "dari", "untuk", "dengan", "itu", "ini");

    public static List<String> tokenize(String text) {
        String clean = Normalizer.normalize(text. toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "" );

        List<String> result = new ArrayList<>();
        for (String word : clean.split("[^\\p{L}\\p{N}]+")) {
            if (word.length() > 2 && !STOPWORDS.contains(word)) {
                result.add(stem(word));
            }
        }
        return result;
    }

    static String stem(String w) {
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
    }
}
