package com.knowmad.backendDevTest.application;

import com.knowmad.backendDevTest.domain.ProductDTO;
import com.knowmad.backendDevTest.infrastructure.rest.ExternalProductsClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class ProductsService
{
    private final ExternalProductsClient externalProductsClient;

    public ProductsService(ExternalProductsClient externalProductsClient)
    {
        this.externalProductsClient = externalProductsClient;
    }

    public Mono<List<ProductDTO>> findSimilarProducts(String productId)
    {
        return externalProductsClient.getSimilarProductsIds(productId)
                .flatMapMany(Flux::fromIterable)
                .flatMapSequential(
                        productIdAux -> externalProductsClient.getProductDetail(productIdAux).onErrorResume(error -> Mono.empty()),
                        4
                )
                .flatMap(Mono::justOrEmpty)
                .collectList();
    }
}
