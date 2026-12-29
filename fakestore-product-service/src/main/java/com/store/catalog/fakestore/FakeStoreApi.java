package com.store.catalog.fakestore;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;

/** Declarative HTTP client: Spring generates the implementation. */
public interface FakeStoreApi {

    @GetExchange("/products")
    List<FakeStoreItem> allProducts();

    @GetExchange("/products/{id}")
    FakeStoreItem productById(@PathVariable("id") Long id);
}
