package com.fjexpbau.similar_products.client;

import com.fjexpbau.similar_products.model.ProductDetail;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Component
public class ProductApiClient {

    private static final ParameterizedTypeReference<List<String>> LIST_OF_STRING =
            new ParameterizedTypeReference<>() {};

    private final WebClient webClient;
    private final Duration timeout;

    public ProductApiClient(WebClient.Builder builder,
                            @Value("${app.product-api.base-url}") String baseUrl,
                            @Value("${app.product-api.timeout-ms}") long timeoutMs) {
        this.webClient = builder.baseUrl(baseUrl).build();
        this.timeout = Duration.ofMillis(timeoutMs);
    }

    public Mono<List<String>> getSimilarIds(String productId) {
        return webClient.get()
                .uri("/product/{productId}/similarids", productId)
                .retrieve()
                .bodyToMono(LIST_OF_STRING)
                .timeout(timeout);
    }

    public Mono<ProductDetail> getProductDetail(String productId) {
        return webClient.get()
            .uri("/product/{productId}", productId)
            .exchangeToMono(resp -> {
                if (resp.statusCode().value() == 404) return Mono.empty();
                if (resp.statusCode().isError()) return resp.createException().flatMap(Mono::error);
                return resp.bodyToMono(ProductDetail.class);
            })
            .timeout(timeout);
    }
}