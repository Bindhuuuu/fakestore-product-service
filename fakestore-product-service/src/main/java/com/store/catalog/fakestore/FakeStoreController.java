package com.store.catalog.fakestore;

import com.store.catalog.product.dto.ProductResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/fakestore")
public class FakeStoreController {

    private final FakeStoreService service;

    public FakeStoreController(FakeStoreService service) {
        this.service = service;
    }

    @GetMapping("/products")
    public List<FakeStoreItem> list() {
        return service.list();
    }

    @GetMapping("/products/{id}")
    public FakeStoreItem get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/import/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse importOne(@PathVariable Long id) {
        return service.importOne(id);
    }

    @PostMapping("/import")
    public ImportSummary importAll() {
        return service.importAll();
    }
}
