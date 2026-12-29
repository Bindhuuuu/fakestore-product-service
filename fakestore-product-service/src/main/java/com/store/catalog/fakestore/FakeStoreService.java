package com.store.catalog.fakestore;

import com.store.catalog.error.DuplicateProductException;
import com.store.catalog.error.ExternalServiceException;
import com.store.catalog.error.ProductNotFoundException;
import com.store.catalog.product.ProductService;
import com.store.catalog.product.dto.ProductRequest;
import com.store.catalog.product.dto.ProductResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
public class FakeStoreService {

    private final FakeStoreApi api;
    private final ProductService productService;

    public FakeStoreService(FakeStoreApi api, ProductService productService) {
        this.api = api;
        this.productService = productService;
    }

    public List<FakeStoreItem> list() {
        try {
            List<FakeStoreItem> items = api.allProducts();
            if (items == null) {
                throw new ExternalServiceException(null);
            }
            return items;
        } catch (RestClientException ex) {
            throw new ExternalServiceException(ex);
        }
    }

    public FakeStoreItem get(Long id) {
        FakeStoreItem item;
        try {
            item = api.productById(id);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ProductNotFoundException(id);
        } catch (RestClientException ex) {
            throw new ExternalServiceException(ex);
        }
        // fakestoreapi.com replies 200 with an empty body for an unknown id
        if (item == null || item.id() == null) {
            throw new ProductNotFoundException(id);
        }
        return item;
    }

    public ProductResponse importOne(Long id) {
        return productService.create(toRequest(get(id)));
    }

    public ImportSummary importAll() {
        int added = 0;
        int skipped = 0;
        for (FakeStoreItem item : list()) {
            try {
                productService.create(toRequest(item));
                added++;
            } catch (DuplicateProductException ex) {
                skipped++;
            }
        }
        return new ImportSummary(added, skipped);
    }

    private ProductRequest toRequest(FakeStoreItem item) {
        return new ProductRequest(item.title(), item.price(), item.description(),
                item.category(), item.image());
    }
}
