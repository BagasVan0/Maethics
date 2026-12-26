package com.van.semantic_search;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class SearchController {

    static final int MAX_QUERY_LENGTH = 250;
    static final int MAX_PAGE_SIZE = 50;

    private final SearchService service;

    public SearchController(SearchService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public SearchResponse search(@RequestParam("q") String q,
                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                 @RequestParam(value = "size", defaultValue = "10") int size) {
        String query = q.length() > MAX_QUERY_LENGTH ? q.substring(0, MAX_QUERY_LENGTH) : q;
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        return service.search(query, page, safeSize);
    }

    @GetMapping("/suggest")
    public List<String> suggest(@RequestParam("q") String q) {
        String query = q.length() > MAX_QUERY_LENGTH ? q.substring(0, MAX_QUERY_LENGTH) : q;
        return service.suggest(query);
    }
    
}