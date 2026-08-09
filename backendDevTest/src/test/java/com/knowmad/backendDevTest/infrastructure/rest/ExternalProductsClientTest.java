package com.knowmad.backendDevTest.infrastructure.rest;

import com.knowmad.backendDevTest.generated.client.api.DefaultApi;
import com.knowmad.backendDevTest.generated.client.model.ProductDetail;
import com.knowmad.backendDevTest.infrastructure.error.ProductNotFoundException;
import com.knowmad.backendDevTest.infrastructure.logger.CorrelationId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExternalProductsClientTest
{
    @Mock
    private DefaultApi externalProductsApi;
    private ExternalProductsClient externalProductsClient;

    @BeforeEach
    void setUp()
    {
        externalProductsClient = new ExternalProductsClient(externalProductsApi);
    }

    @Test
    void shouldMapGeneratedProductToDomainProduct()
    {
        ProductDetail externalProduct = new ProductDetail()
                .id("1")
                .name("Ring")
                .price(BigDecimal.valueOf(99.99))
                .availability(true);

        when(externalProductsApi.getProductProductId("1")).thenReturn(Mono.just(externalProduct));

        StepVerifier.create(externalProductsClient.getProductDetail("1")
                        .contextWrite(context -> context.put(CorrelationId.CONTEXT_KEY, "test-id")))
                .assertNext(product -> {
                    assertEquals("1", product.orElseThrow().id());
                    assertEquals("Ring", product.orElseThrow().name());
                    assertEquals(BigDecimal.valueOf(99.99), product.orElseThrow().price());
                    assertTrue(product.orElseThrow().availability());
                })
                .verifyComplete();
    }

    @Test
    void shouldPreserveSimilarProduct()
    {
        when(externalProductsApi.getProductSimilarids("1")).thenReturn(Mono.just(new LinkedHashSet<>(List.of("2", "3", "4"))));

        StepVerifier.create(externalProductsClient.getSimilarProductsIds("1")
                        .contextWrite(context -> context.put(CorrelationId.CONTEXT_KEY, "test-id")))
                .assertNext(productsIds -> assertEquals(List.of("2", "3", "4"), productsIds))
                .verifyComplete();
    }

    @Test
    void shouldTranslateNotFound()
    {
        WebClientResponseException notFound = WebClientResponseException.create(
                404,
                "Not Found",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8,
                null
        );

        when(externalProductsApi.getProductSimilarids("404")).thenReturn(Mono.error(notFound));

        StepVerifier.create(externalProductsClient.getSimilarProductsIds("404")
                        .contextWrite(context -> context.put(CorrelationId.CONTEXT_KEY, "test-id")))
                .expectErrorSatisfies(error -> {
                    assertEquals(ProductNotFoundException.class, error.getClass());
                    assertEquals("Producto no encontrado: 404", error.getMessage());
                })
                .verify();
    }
}
