package com.fjexpbau.similar_products.controller;

import com.fjexpbau.similar_products.model.ProductDetail;
import com.fjexpbau.similar_products.service.SimilarProductsService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/product")
public class SimilarProductsController {

  private final SimilarProductsService service;

  public SimilarProductsController(SimilarProductsService service) {
    this.service = service;
  }

  @GetMapping("/{productId}/similar")
  public Mono<List<ProductDetail>> getSimilar(@PathVariable String productId) {
    return service.getSimilarProducts(productId);
  }
}