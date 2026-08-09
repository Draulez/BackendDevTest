package com.knowmad.backendDevTest.infrastructure.controller;

import com.knowmad.backendDevTest.application.ProductsService;
import com.knowmad.backendDevTest.domain.ProductDTO;
import com.knowmad.backendDevTest.infrastructure.logger.CorrelationId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductsControllerTest
{
    @Mock
    private ProductsService productsService;

    private ProductsController productsController;

    @BeforeEach
    void setUp()
    {
        productsController = new ProductsController(productsService);
    }

    @Test
    void shouldReturnApiProduct()
    {
        ProductDTO productDTO = new ProductDTO("2", "Ring", BigDecimal.valueOf(49.99), true);
        when(productsService.findSimilarProducts("1")).thenReturn(Mono.just(List.of(productDTO)));

        StepVerifier.create(productsController.getProductSimilar("1", null)
                        .contextWrite(context -> context.put(CorrelationId.CONTEXT_KEY, "test-id")))
                .assertNext(response -> {
                    assertEquals(HttpStatus.OK, response.getStatusCode());

                    StepVerifier.create(response.getBody())
                            .assertNext(apiProduct -> {
                                assertEquals("2", apiProduct.getId());
                                assertEquals("Ring", apiProduct.getName());
                                assertEquals(BigDecimal.valueOf(49.99), apiProduct.getPrice());
                                assertEquals(true, apiProduct.getAvailability());
                            })
                            .verifyComplete();
                })
                .verifyComplete();
    }

    @Test
    void shouldPropagateServiceError()
    {
        RuntimeException expectedError = new RuntimeException("Service failure");
        when(productsService.findSimilarProducts("1"))
                .thenReturn(Mono.error(expectedError));

        StepVerifier.create(productsController.getProductSimilar("1", null)
                        .contextWrite(context -> context.put(CorrelationId.CONTEXT_KEY, "test-id")))
                .expectErrorSatisfies(error -> assertEquals(expectedError, error))
                .verify();
    }
}
