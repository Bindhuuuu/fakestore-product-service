package com.store.catalog.product;

import com.store.catalog.error.DuplicateProductException;
import com.store.catalog.error.ProductNotFoundException;
import com.store.catalog.product.dto.PagedResult;
import com.store.catalog.product.dto.ProductRequest;
import com.store.catalog.product.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (products.existsByTitleIgnoreCase(request.title())) {
            throw new DuplicateProductException(request.title());
        }
        Product product = new Product(request.title(), request.price(), request.description(),
                request.category(), request.image());
        return ProductResponse.of(products.save(product));
    }

    public PagedResult<ProductResponse> findAll(String category, Pageable pageable) {
        Page<Product> page = (category == null || category.isBlank())
                ? products.findAll(pageable)
                : products.findByCategoryIgnoreCase(category, pageable);
        return PagedResult.of(page.map(ProductResponse::of));
    }

    public ProductResponse findById(Long id) {
        return ProductResponse.of(require(id));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = require(id);
        if (products.existsByTitleIgnoreCaseAndIdNot(request.title(), id)) {
            throw new DuplicateProductException(request.title());
        }
        product.changeDetails(request.title(), request.price(), request.description(),
                request.category(), request.image());
        // flush now so that updatedAt in the response is the new value
        return ProductResponse.of(products.saveAndFlush(product));
    }

    @Transactional
    public void delete(Long id) {
        products.delete(require(id));
    }

    private Product require(Long id) {
        return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }
}
