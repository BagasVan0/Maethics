package com.van.semantic_search;

import java.util.*;

public class AutoComplete {
    
    private final Map<String, Double> idf;
    private final String[] words;

    public AutoComplete(Map<String, Double> idf) {
        this.idf = idf;
        this.words = idf.keySet().stream().filter(w -> !Tokenizer.isStopword(w)).toArray(String[]::new);
        Arrays.sort(words);
    }

    public List<String> suggest(String query, int limit) {
        String[] parts = query.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+", -1);
        String prefix = parts[parts.length - 1];
        if (prefix.length() < 2) return List.of();

        List<String> found = new ArrayList<>();
        for (int i = lowerBound(prefix); i < words.length && words[i].startsWith(prefix); i++) {
            found.add(words[i]);
        }
        found.sort(Comparator.comparing((String w) -> idf.get(w)).thenComparing(Comparator.naturalOrder()));

        String head = query.substring(0, query.length() - prefix.length());
        return found.stream().limit(limit).map(w -> head + w).toList();
    }

    private int lowerBound(String target) {
        int low = 0;
        int high = words.length;
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (words[mid].compareTo(target) < 0) low = mid + 1;
            else high = mid;
        }
        return low;
    }
}
