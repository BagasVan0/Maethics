package com.van.semantic_search;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class TokenizerTest {

    @Test
    void keepsWordsThatLookPlural() {
        assertEquals("chaos", Tokenizer.stem("chaos"));
        assertEquals("series", Tokenizer.stem("series"));
        assertEquals("basis", Tokenizer.stem("basis"));
        assertEquals("analysis", Tokenizer.stem("analysis"));
        assertEquals("class", Tokenizer.stem("class"));
        assertEquals("genus", Tokenizer.stem("genus"));
    }

    @Test
    void stemsRegularPlurals() {
        assertEquals("prime", Tokenizer.stem("primes"));
        assertEquals("theory", Tokenizer.stem("theories"));
        assertEquals("hole", Tokenizer.stem("holes"));
    }

    @Test
    void tokenizeStripsAccentsStopwordsAndShortWords() {
        assertEquals(
                List.of("prime", "theory", "black", "hole", "godel", "analysis"),
                Tokenizer.tokenize("The Primes and Theories of Black Holes, Gödel's Analysis"));
    }

    @Test
    void emptyAndStopwordOnlyTextGivesNoTokens() {
        assertTrue(Tokenizer.tokenize("").isEmpty());
        assertTrue(Tokenizer.tokenize("the and for").isEmpty());
        assertTrue(Tokenizer.isStopword("the"));
        assertFalse(Tokenizer.isStopword("chaos"));
    }
}