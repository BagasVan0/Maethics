package com.van.semantic_search;

import java.util.List;

public record SearchResponse(int total, int page, int size, List<Hit> hits) {}
