package com.van.semantic_search;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {
    
    private final TfIdfIndex index = new TfIdfIndex();

    public SearchController() {
        seed();
        loadPapers(Path.of("data/papers.tsv"));
        index.build();
        System.out.println("Indexed docs: " + index.size());
    }

    private void seed() {
        index.add(new Doc("On Computable Numbers, with an Application to the Entscheidungsproblem", "Alan Turing, 1936"));
        index.add(new Doc("A Mathematical Theory of Communication", "Claude Shannon, 1948"));
        index.add(new Doc("On the Number of Primes Less Than a Given Magnitude", "Bernhard Riemann, 1859"));
        index.add(new Doc("On the Hypotheses Which Lie at the Bases of Geometry", "Bernhard Riemann, 1854"));
        index.add(new Doc("On Formally Undecidable Propositions of Principia Mathematica and Related System I", "Kurt Gödel, 1931"));
        index.add(new Doc("An Algorithm for the Machine Calculation of Complex Fourier Series", "Cooley and Tukey, 1965"));
        index.add(new Doc("Modular Elliptic Curves and Fermat's Last Theorem", "Andrew Wiles, 1995"));
        index.add(new Doc("The Entropy Formula for the Ricci Flow and it's Geometric Applications", "Grigori Perelman, 2002"));
        index.add(new Doc("Mathematical Problems", "David Hilbert, 1900"));
        index.add(new Doc("Allgemeine Eigenwerttheorie Hermitescher Funktionaloperatoren", "John von Neumann, 1930"));
        index.build();
    }

    private void loadPapers(Path file) {
        if (!Files.exists(file)) {
            System.out.println("File " + file + " didn't found anything, use seed instead.");
            return;
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            int added = 0;
            int skipped = 0;
            for (int i = 1; i < lines.size(); i++) {
                String[] cols = lines.get(i).split("\t");
                if (cols.length < 2) {
                    skipped++;
                    continue;
                }
                index.add(new Doc(cols[0], cols[1]));
                added++;
            }
            System.out.println("Added " + added + " papers, skipped " + skipped);
        } catch (IOException e) {
            System.out.println("Failed to read " + file + ": " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public SearchResponse search(@RequestParam("q") String q, @RequestParam(value = "page", defaultValue = "1") int page, @RequestParam(value = "size", defaultValue = "10") int size) {
        List<Hit> all = index.searchAll(q);
        int safeSize = Math.max(1, Math.min(size, 50));
        int pages = Math.max(1, (int) Math.ceil(all.size() / (double) safeSize));
        int safePage = Math.max(1, Math.min(page, pages));
        int from = (safePage - 1) * safeSize;
        int to = Math.min(from + safeSize, all.size());
        return new SearchResponse(all.size(), safePage, safeSize, all.subList(from, to));
    }
}
