package com.fjexpbau.similar_products;

import com.fjexpbau.similar_products.client.ProductApiClient;
import com.fjexpbau.similar_products.exception.ProductNotFoundException;
import com.fjexpbau.similar_products.model.ProductDetail;
import com.fjexpbau.similar_products.service.SimilarProductsService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.Mockito.when;

class SimilarProductsServiceTest {

    private ProductApiClient client;
    private SimilarProductsService service;

    @BeforeEach
    void setUp() {
        client = Mockito.mock(ProductApiClient.class);
        service = new SimilarProductsService(client);
    }

    @Test
    void shouldReturnSimilarProducts() {
        ProductDetail p1 = new ProductDetail("2", "name2", 10.0, false);
        ProductDetail p2 = new ProductDetail("3", "name3", 20.0, false);

        when(client.getSimilarIds("1"))
                .thenReturn(Mono.just(List.of("2", "3")));

        when(client.getProductDetail("2"))
                .thenReturn(Mono.just(p1));

        when(client.getProductDetail("3"))
                .thenReturn(Mono.just(p2));

        StepVerifier.create(service.getSimilarProducts("1"))
                .expectNext(List.of(p1, p2))
                .verifyComplete();
    }

    @Test
    void shouldSkipProductsThatFail() {
        ProductDetail p1 = new ProductDetail("2", "name2", 10.0, false);

        when(client.getSimilarIds("1"))
                .thenReturn(Mono.just(List.of("2", "3")));

        when(client.getProductDetail("2"))
                .thenReturn(Mono.just(p1));

        when(client.getProductDetail("3"))
                .thenReturn(Mono.error(new RuntimeException()));

        StepVerifier.create(service.getSimilarProducts("1"))
                .expectNext(List.of(p1))
                .verifyComplete();
    }

    @Test
    void shouldThrowWhenProductNotFound() {
        when(client.getSimilarIds("999"))
                .thenReturn(Mono.error(new ProductNotFoundException("999")));

        StepVerifier.create(service.getSimilarProducts("999"))
			.expectNext(List.of())
			.verifyComplete();
    }
}