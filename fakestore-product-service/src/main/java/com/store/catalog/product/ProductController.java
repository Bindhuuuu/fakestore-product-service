package com.store.catalog.product;

import com.store.catalog.product.dto.PagedResult;
import com.store.catalog.product.dto.ProductRequest;
import com.store.catalog.product.dto.ProductResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse saved = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").build(saved.id());
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping
    public PagedResult<ProductResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "pageNo cannot be negative") int pageNo,
            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "pageSize must be at least 1")
            @Max(value = 50, message = "pageSize cannot exceed 50") int pageSize,
            @RequestParam(defaultValue = "id")
            @Pattern(regexp = "id|title|price|category|createdAt",
                    message = "sortBy must be id, title, price, category or createdAt") String sortBy,
            @RequestParam(defaultValue = "asc")
            @Pattern(regexp = "(?i)asc|desc", message = "sortDir must be asc or desc") String sortDir,
            @RequestParam(required = false) String category) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        return service.findAll(category, PageRequest.of(pageNo, pageSize, sort));
    }

    @GetMapping("/{id}")
    public ProductResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
