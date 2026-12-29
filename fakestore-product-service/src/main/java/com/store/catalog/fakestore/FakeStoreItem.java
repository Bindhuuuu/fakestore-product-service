package com.store.catalog.fakestore;

import java.math.BigDecimal;

/** The fields we use from a fakestoreapi.com product; other fields are ignored. */
public record FakeStoreItem(Long id, String title, BigDecimal price, String description,
                            String category, String image) {
}
