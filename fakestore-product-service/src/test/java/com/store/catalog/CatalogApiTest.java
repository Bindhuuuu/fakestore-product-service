package com.store.catalog;

import com.store.catalog.fakestore.FakeStoreApi;
import com.store.catalog.fakestore.FakeStoreItem;
import com.store.catalog.product.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@AutoConfigureMockMvc
class CatalogApiTest {

    private static final String BODY = """
            {"title":"Desk Lamp","price":899.00,"category":"home"}""";

    @Autowired MockMvc mvc;
    @Autowired ProductRepository repository;
    @MockitoBean FakeStoreApi fakeStore;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    private String create() throws Exception {
        return mvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void crudLifecycle() throws Exception {
        String url = create();
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Desk Lamp"));
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(BODY.replace("899.00", "999.00")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(999.00));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void validationAndDuplicates() throws Exception {
        mvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content("{\"price\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.price").exists());
        create();
        mvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void paginationAndFilter() throws Exception {
        create();
        mvc.perform(get("/api/v1/products?pageSize=1&category=HOME"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalItems").value(1));
        mvc.perform(get("/api/v1/products?pageNo=-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/products?sortBy=secret")).andExpect(status().isBadRequest());
    }

    @Test
    void fakeStoreImportAndFailures() throws Exception {
        when(fakeStore.productById(1L)).thenReturn(new FakeStoreItem(1L, "Backpack",
                new BigDecimal("109.95"), "A bag", "bags", "https://example.com/bag.jpg"));
        mvc.perform(post("/api/v1/fakestore/import/1")).andExpect(status().isCreated());
        mvc.perform(post("/api/v1/fakestore/import/1")).andExpect(status().isConflict());
        mvc.perform(get("/api/v1/fakestore/products/999")).andExpect(status().isNotFound());
        when(fakeStore.allProducts()).thenThrow(new ResourceAccessException("down"));
        mvc.perform(get("/api/v1/fakestore/products")).andExpect(status().isBadGateway());
    }
}
