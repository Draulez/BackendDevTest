package com.knowmad.backendDevTest.infrastructure.rest;

import com.knowmad.backendDevTest.domain.ProductDTO;
import com.knowmad.backendDevTest.infrastructure.error.ProductNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Component
public class ExternalProductsClient
{
    private final WebClient webClient;
    private final Duration timeOut = Duration.ofSeconds(5);

    public ExternalProductsClient(WebClient webClient)
    {
        this.webClient = webClient;
    }

    public Mono<List<String>> getSimilarProductsIds(String productId)
    {
        return webClient.get()
                .uri("/product/{productid}/similarids", productId)
                .retrieve()
                .onStatus(status -> status.value() == 404, clientResponse -> Mono.error(new ProductNotFoundException(productId)))
                .bodyToMono(String[].class)
                .map(List::of)
                .timeout(timeOut);
    }

    public Mono<Optional<ProductDTO>> getProductDetail(String productId)
    {
        return webClient.get()
                .uri("/product/{productId}", productId)
                .retrieve()
                .bodyToMono(ProductDTO.class)
                .timeout(timeOut)
                .map(Optional::of);
    }


}
