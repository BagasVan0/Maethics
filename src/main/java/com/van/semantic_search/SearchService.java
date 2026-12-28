package com.van.semantic_search;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class SearchService {
    
    private static final Path EXTERNAL_FILE = Path.of("data/papers.tsv");
    private static final String CLASSPATH_FILE = "data/papers.tsv";

    private final TfIdfIndex index = new TfIdfIndex();

    @PostConstruct
    void init() {
        seed();
        loadPapers();
        index.build();
        System.out.println("Indexed docs: " + index.size());
    }

    public SearchResponse search(String query, int page, int size) {
        return index.searchPage(query, page, size);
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
    }

    private void loadPapers() {
        try {
            if (Files.exists(EXTERNAL_FILE)) {
                try (BufferedReader reader = Files.newBufferedReader(EXTERNAL_FILE, StandardCharsets.UTF_8)) {
                    addAll(readPapers(reader, EXTERNAL_FILE.toString()));
                }
                return;
            }
            ClassPathResource resource = new ClassPathResource(CLASSPATH_FILE);
            if (resource.exists()) {
                try (InputStream in = resource.getInputStream(); BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    addAll(readPapers(reader, "classpath:" + CLASSPATH_FILE));
                }
                return;
            }
            System.out.println("papers.tsv not found (file or classpath), use seed only.");
        } catch (IOException e) {
            System.out.println("Failed to read papers.tsv: " + e.getMessage());
        }
    }

    private List<Doc> readPapers(BufferedReader reader, String source) throws IOException {
        List<Doc> loaded = new ArrayList<>();
        int skipped = 0;
        reader.readLine();
        String line;
        while ((line = reader.readLine()) != null) {
            String[] cols = line.split("\t");
            if (cols.length < 2) {
                skipped++;
                continue;
            }
            String abstractText = cols.length > 2 ? cols[2] : "";
            loaded.add(new Doc(cols[0], cols[1], abstractText));
        }
        System.out.println("Read: " + loaded.size() + " papers from " + source + ", skipped " + skipped);
        return loaded;
    }

    private void addAll(List<Doc> loaded) {
        for (Doc d : loaded) index.add(d);
    }

    public List<String> suggest(String query) {
        return index.suggest(query);
    }
}