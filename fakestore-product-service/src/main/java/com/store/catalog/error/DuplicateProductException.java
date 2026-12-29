package com.store.catalog.error;

public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException(String title) {
        super("A product titled '" + title + "' already exists");
    }
}
