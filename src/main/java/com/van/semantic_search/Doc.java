package com.van.semantic_search;

public record Doc(String title, String author, String abstractText) {
    public Doc(String title, String author) {
        this(title, author, "");
    }
}