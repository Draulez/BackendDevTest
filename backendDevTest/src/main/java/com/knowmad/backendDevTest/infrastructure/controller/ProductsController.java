package com.knowmad.backendDevTest.infrastructure.controller;

import com.knowmad.backendDevTest.application.ProductsService;
import com.knowmad.backendDevTest.domain.ProductDTO;
import com.knowmad.backendDevTest.generated.server.api.ProductApi;
import com.knowmad.backendDevTest.generated.server.model.ProductDetail;
import com.knowmad.backendDevTest.infrastructure.logger.CorrelationId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@Slf4j
//Adaptador REST de la API, ahora modificado de manera que mediante APiFirst somos totalmente fieles al contrato
public class ProductsController implements ProductApi
{
    private final ProductsService productsService;

    public ProductsController(ProductsService productsService)
    {
        this.productsService = productsService;
    }

    @Override
    public Mono<ResponseEntity<Flux<ProductDetail>>> getProductSimilar(String productId, ServerWebExchange exchange) {
        return Mono.deferContextual(contextView -> {
            String correlationId = CorrelationId.from(contextView);
            log.info("Solicitud de productos similares correlationid={} productId{}",
                    correlationId,productId);

            return productsService.findSimilarProducts(productId)
                    .map(products -> ResponseEntity.ok(Flux.fromIterable(products).map(this::toApiProduct)))
                    .doOnSuccess(response -> log.info("Respuesta de productos similares preparada correlationId={} productId={} status={}",
                            correlationId, productId, response.getStatusCode().value()
                    ))
                    .doOnError(error -> log.error("Respuesta de los productos similares correlationId={} productId={} errorType={}",
                            correlationId,productId, error.getClass().getSimpleName(), error));

        });

    }

    private ProductDetail toApiProduct(ProductDTO productDTO)
    {
        return new ProductDetail(productDTO.id(), productDTO.name(), productDTO.price(), productDTO.availability());
    }
}
