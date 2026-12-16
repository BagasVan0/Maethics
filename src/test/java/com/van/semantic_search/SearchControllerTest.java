package com.van.semantic_search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class SearchControllerTest {

    private static class StubService extends SearchService {
        private final TfIdfIndex index;
        String lastQuery;

        StubService(TfIdfIndex index) {
            this.index = index;
        }

        @Override
        public SearchResponse search(String query, int page, int size) {
            lastQuery = query;
            return index.searchPage(query, page, size);
        }
    }

    private static StubService service;
    private static MockMvc mvc;

    @BeforeAll
    static void setUp() {
        TfIdfIndex index = new TfIdfIndex();
        for (int i = 0; i < 25; i++) {
            index.add(new Doc("Spectral theory zq" + (char) ('a' + i) + "x", "Zed"));
        }
        index.build();
        service = new StubService(index);
        mvc = MockMvcBuilders.standaloneSetup(new SearchController(service)).build();
    }

    @Test
    void normalQueryReturnsFirstPage() throws Exception {
        mvc.perform(get("/search").param("q", "spectral theory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(25))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.hits.length()").value(10))
                .andExpect(jsonPath("$.hits[0].title").exists())
                .andExpect(jsonPath("$.hits[0].score").exists());
    }

    @Test
    void paginationWalksThroughAllPages() throws Exception {
        mvc.perform(get("/search").param("q", "spectral theory").param("page", "2"))
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.hits.length()").value(10));
        mvc.perform(get("/search").param("q", "spectral theory").param("page", "3"))
                .andExpect(jsonPath("$.page").value(3))
                .andExpect(jsonPath("$.hits.length()").value(5));
    }

    @Test
    void outOfRangePageIsClamped() throws Exception {
        mvc.perform(get("/search").param("q", "spectral theory").param("page", "999"))
                .andExpect(jsonPath("$.page").value(3))
                .andExpect(jsonPath("$.hits.length()").value(5));
        mvc.perform(get("/search").param("q", "spectral theory").param("page", "0"))
                .andExpect(jsonPath("$.page").value(1));
        mvc.perform(get("/search").param("q", "spectral theory").param("page", "-5"))
                .andExpect(jsonPath("$.page").value(1));
    }

    @Test
    void emptyAndBlankQueriesReturnNoHits() throws Exception {
        for (String q : new String[] {"", "   "}) {
            mvc.perform(get("/search").param("q", q))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.total").value(0))
                    .andExpect(jsonPath("$.page").value(1))
                    .andExpect(jsonPath("$.hits.length()").value(0));
        }
    }

    @Test
    void missingQueryParamIsBadRequest() throws Exception {
        mvc.perform(get("/search")).andExpect(status().isBadRequest());
    }

    @Test
    void sizeOutsideBoundsIsClamped() throws Exception {
        mvc.perform(get("/search").param("q", "spectral theory").param("size", "1000"))
                .andExpect(jsonPath("$.size").value(SearchController.MAX_PAGE_SIZE))
                .andExpect(jsonPath("$.hits.length()").value(25));
        mvc.perform(get("/search").param("q", "spectral theory").param("size", "51"))
                .andExpect(jsonPath("$.size").value(SearchController.MAX_PAGE_SIZE));
        mvc.perform(get("/search").param("q", "spectral theory").param("size", "0"))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.hits.length()").value(1));
        mvc.perform(get("/search").param("q", "spectral theory").param("size", "-3"))
                .andExpect(jsonPath("$.size").value(1));
    }

    @Test
    void overlongQueryIsTruncated() throws Exception {
        String longQuery = "spectral ".repeat(60); // 540 chars
        mvc.perform(get("/search").param("q", longQuery)).andExpect(status().isOk());
        assertEquals(SearchController.MAX_QUERY_LENGTH, service.lastQuery.length());
    }

    @Test
    void queryAtTheLimitIsKeptAsIs() throws Exception {
        String q = "a".repeat(SearchController.MAX_QUERY_LENGTH);
        mvc.perform(get("/search").param("q", q)).andExpect(status().isOk());
        assertEquals(q, service.lastQuery);
    }
}