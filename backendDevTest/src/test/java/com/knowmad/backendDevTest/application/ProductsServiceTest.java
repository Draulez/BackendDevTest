package com.knowmad.backendDevTest.application;

import com.knowmad.backendDevTest.domain.ProductDTO;
import com.knowmad.backendDevTest.infrastructure.logger.CorrelationId;
import com.knowmad.backendDevTest.infrastructure.rest.ExternalProductsClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductsServiceTest
{
    @Mock
    private ExternalProductsClient externalProductsClient;
    private ProductsService productsService;

    @BeforeEach
    void setUp()
    {
        productsService = new ProductsService(externalProductsClient);
    }

    @Test
    void shouldReturnProducts()
    {
        ProductDTO productOne = new ProductDTO("2", "Ring", BigDecimal.valueOf(19.99), true);
        ProductDTO productTwo = new ProductDTO("4", "Shirt", BigDecimal.valueOf(29.99), true);


        when(externalProductsClient.getSimilarProductsIds("1")).thenReturn(Mono.just(List.of("2", "3", "4", "5")));
        when(externalProductsClient.getProductDetail("2")).thenReturn(Mono.just(Optional.of(productOne)));
        when(externalProductsClient.getProductDetail("3")).thenReturn(Mono.error(new RuntimeException("External service error")));
        when(externalProductsClient.getProductDetail("4")).thenReturn(Mono.just(Optional.of(productTwo)));
        when(externalProductsClient.getProductDetail("5")).thenReturn(Mono.just(Optional.empty()));


        StepVerifier.create(productsService.findSimilarProducts("1")
                        .contextWrite(context -> context.put(CorrelationId.CONTEXT_KEY, "test-id")))
                .assertNext(products -> {
                    assertEquals(List.of(productOne, productTwo), products);
                    assertEquals("2", products.get(0).id());
                    assertEquals("4", products.get(1).id());
                })
                .verifyComplete();

        verify(externalProductsClient).getSimilarProductsIds("1");
        verify(externalProductsClient).getProductDetail("2");
        verify(externalProductsClient).getProductDetail("3");
        verify(externalProductsClient).getProductDetail("4");
        verify(externalProductsClient).getProductDetail("5");

    }

    @Test
    void shouldPropagateError()
    {
        RuntimeException exception = new RuntimeException("External service error");
        when(externalProductsClient.getSimilarProductsIds("1"))
                .thenReturn(Mono.error(exception));

        StepVerifier.create(productsService.findSimilarProducts("1")
                        .contextWrite(context -> context.put(CorrelationId.CONTEXT_KEY, "test-id")))
                .expectErrorSatisfies(error -> assertEquals(exception, error))
                .verify();
    }
}
