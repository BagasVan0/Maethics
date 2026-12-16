package com.van.semantic_search;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TfIdfIndexTest {

    private static final String PRIME_TITLE = "Prime numbers and the Riemann zeta function";
    private static final String EIGEN_TITLE = "Eigenvalue bounds for Laplacian operators";

    private static TfIdfIndex small;
    private static TfIdfIndex big;

    @BeforeAll
    static void setUp() {
        small = new TfIdfIndex();
        small.add(new Doc("Spectral gap of random graphs", "Alice"));
        small.add(new Doc(EIGEN_TITLE, "Bob"));
        small.add(new Doc(PRIME_TITLE, "Carol"));
        small.add(new Doc("Fourier series on compact groups", "Dave"));
        small.add(new Doc("Chaos in nonlinear dynamical systems", "Erin"));
        small.add(new Doc("Entropy and information in communication", "Frank"));
        small.build();

        big = new TfIdfIndex();
        for (int i = 0; i < 25; i++) {
            big.add(new Doc("Spectral theory zq" + (char) ('a' + i) + "x", "Zed"));
        }
        big.build();
    }

    @Test
    void identicalVectorsHaveCosineOne() {
        Map<String, Double> v = Map.of("a", 0.6, "b", 0.8);
        assertEquals(1.0, TfIdfIndex.dot(v, v), 1e-9);
    }

    @Test
    void orthogonalVectorsHaveCosineZero() {
        assertEquals(0.0, TfIdfIndex.dot(Map.of("a", 1.0), Map.of("b", 1.0)), 1e-12);
    }

    @Test
    void zeroVectorGivesZeroNotNaN() {
        double r = TfIdfIndex.dot(Map.of(), Map.of("a", 1.0));
        assertFalse(Double.isNaN(r));
        assertEquals(0.0, r, 1e-12);
        assertEquals(0.0, TfIdfIndex.dot(Map.of("a", 1.0), Map.of()), 1e-12);
    }

    @Test
    void documentEqualToQueryScoresOne() {
        List<Hit> hits = small.searchAll(PRIME_TITLE + " Carol");
        assertFalse(hits.isEmpty());
        assertEquals(PRIME_TITLE, hits.get(0).title());
        assertEquals(1.0, hits.get(0).score(), 1e-9);
    }

    @Test
    void rarerTermOutweighsCommonTerm() {
        TfIdfIndex idx = new TfIdfIndex();
        idx.add(new Doc("alpha one", "Q"));
        idx.add(new Doc("alpha two", "Q"));
        idx.add(new Doc("beta three", "Q"));
        idx.build();
        List<Hit> hits = idx.searchAll("alpha beta");
        assertEquals("beta three", hits.get(0).title());
    }

    @Test
    void emptyBlankStopwordOnlyAndUnknownQueriesGiveNoHits() {
        assertTrue(small.searchAll("").isEmpty());
        assertTrue(small.searchAll("   ").isEmpty());
        assertTrue(small.searchAll("the and for").isEmpty());
        assertTrue(small.searchAll("zzzzqqqq").isEmpty());
        SearchResponse r = small.searchPage("", 1, 10);
        assertEquals(0, r.total());
        assertEquals(1, r.page());
        assertTrue(r.hits().isEmpty());
    }

    @Test
    void scoresAreFiniteAndSortedDescending() {
        for (String q : List.of("prime numbers", "eigenvalue", "chaos fourier series", "entropy")) {
            double prev = Double.MAX_VALUE;
            for (Hit h : small.searchAll(q)) {
                assertFalse(Double.isNaN(h.score()));
                assertTrue(h.score() > 0.0 && h.score() <= 1.0 + 1e-9);
                assertTrue(h.score() <= prev);
                prev = h.score();
            }
        }
    }

    @Test
    void chaosAndSeriesAreFound() {
        assertEquals("Chaos in nonlinear dynamical systems", small.searchAll("chaos").get(0).title());
        assertEquals("Fourier series on compact groups", small.searchAll("series").get(0).title());
    }

    @Test
    void correctsTranspositionTypo() {
        assertEquals(EIGEN_TITLE, small.searchAll("eigenvlaue").get(0).title());
        assertEquals("Chaos in nonlinear dynamical systems", small.searchAll("chaso").get(0).title());
    }

    @Test
    void correctsDeletionTypo() {
        assertEquals(EIGEN_TITLE, small.searchAll("eigenvalu").get(0).title());
    }

    @Test
    void doesNotCorrectShortTerms() {
        assertTrue(small.searchAll("gaq").isEmpty()); // "gap" is 1 edit away, but 3 letters is too short
    }

    @Test
    void topKEqualsPrefixOfFullSort() {
        List<Hit> all = big.searchAll("spectral theory");
        assertEquals(25, all.size());
        assertEquals(all.subList(0, 5), big.search("spectral theory", 5));
        assertEquals(all, big.search("spectral theory", 1000));
        assertTrue(big.search("spectral theory", 0).isEmpty());
    }

    @Test
    void pagesAddUpToFullSortedList() {
        List<Hit> all = big.searchAll("spectral theory");
        List<Hit> paged = new ArrayList<>();
        for (int page = 1; page <= 4; page++) {
            SearchResponse r = big.searchPage("spectral theory", page, 7);
            assertEquals(25, r.total());
            paged.addAll(r.hits());
        }
        assertEquals(all, paged);
    }

    @Test
    void outOfRangePageAndSizeAreClamped() {
        SearchResponse last = big.searchPage("spectral theory", 999, 10);
        assertEquals(3, last.page());
        assertEquals(5, last.hits().size());

        assertEquals(1, big.searchPage("spectral theory", -4, 10).page());

        SearchResponse zero = big.searchPage("spectral theory", 1, 0);
        assertEquals(1, zero.size());
        assertEquals(1, zero.hits().size());
    }
}