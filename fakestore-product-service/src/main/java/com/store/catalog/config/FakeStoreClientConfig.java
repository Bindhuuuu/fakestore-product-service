package com.store.catalog.config;

import com.store.catalog.fakestore.FakeStoreApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class FakeStoreClientConfig {

    @Bean
    FakeStoreApi fakeStoreApi(RestClient.Builder builder, @Value("${fakestore.base-url}") String baseUrl) {
        RestClient client = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.USER_AGENT, "catalog-service/1.0")
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(client))
                .build()
                .createClient(FakeStoreApi.class);
    }
}
