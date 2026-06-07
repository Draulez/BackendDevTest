package com.knowmad.backendDevTest.infrastructure.controller;

import com.knowmad.backendDevTest.application.ProductsService;
import com.knowmad.backendDevTest.domain.ProductDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
public class ProductsController
{
    private final ProductsService productsService;

    public ProductsController(ProductsService productsService)
    {
        this.productsService = productsService;
    }

    @GetMapping("product/{productId}/similar")
    public Mono<List<ProductDTO>> getSimilarProducts(@PathVariable String productId)
    {
        return productsService.findSimilarProducts(productId);
    }
}
