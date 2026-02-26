package com.fjexpbau.similar_products.service;

import com.fjexpbau.similar_products.client.ProductApiClient;
import com.fjexpbau.similar_products.exception.ProductNotFoundException;
import com.fjexpbau.similar_products.model.ProductDetail;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class SimilarProductsService {

    private final ProductApiClient client;

    public SimilarProductsService(ProductApiClient client) {
        this.client = client;
    }

    public Mono<List<ProductDetail>> getSimilarProducts(String productId) {

    return client.getSimilarIds(productId)
        .onErrorMap(WebClientResponseException.NotFound.class,
            ex -> new ProductNotFoundException(productId))
        .onErrorResume(ex -> Mono.just(List.of()))
        .flatMapMany(Flux::fromIterable)
        .flatMapSequential(id ->
                client.getProductDetail(id)
                    .onErrorResume(ex -> Mono.empty()),
            8,
            32
        )

        .collectList();
    }
}