package com.knowmad.backendDevTest.infrastructure.rest;

import com.knowmad.backendDevTest.domain.ProductDTO;
import com.knowmad.backendDevTest.generated.client.api.DefaultApi;
import com.knowmad.backendDevTest.generated.client.model.ProductDetail;
import com.knowmad.backendDevTest.infrastructure.error.ProductNotFoundException;
import com.knowmad.backendDevTest.infrastructure.logger.CorrelationId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

// Adaptador de la aplicación esta vez utilizando ApiFirst para la generación del cliente. Básicamente traduce los modelos
// externos a modelos de nuestro dominio
@Component
@Slf4j
public class ExternalProductsClient
{
    private final DefaultApi exteralProductsApi;
    private final Duration timeOut = Duration.ofSeconds(5);

    public ExternalProductsClient(DefaultApi exteralProductsApi)
    {
        this.exteralProductsApi = exteralProductsApi;
    }

    public Mono<List<String>> getSimilarProductsIds(String productId)
    {
        return Mono.deferContextual(contextView -> {
            log.debug("Consultando Ids de productos similares correlationId={} productId={}",
                    CorrelationId.from(contextView), productId);

            return exteralProductsApi.getProductSimilarids(productId)
                    .map(List::copyOf)
                    .timeout(timeOut)
                    .onErrorMap(WebClientResponseException.NotFound.class,
                            error -> new ProductNotFoundException(productId))
                    .doOnSuccess(ids -> log.debug(
                            "IDs de productos similares recibidos correlationId={} productId={} count={}",
                            CorrelationId.from(contextView),
                            productId,
                            ids.size()
                    ))
                    .doOnError(error -> log.warn(
                            "Error consultando IDs de productos similares correlationId={} productId={} errorType={}",
                            CorrelationId.from(contextView),
                            productId,
                            error.getClass().getSimpleName()
                    ));
        });

    }

    public Mono<Optional<ProductDTO>> getProductDetail(String productId)
    {

        return Mono.deferContextual(context -> {
            String correlationId = CorrelationId.from(context);
            log.debug(
                    "Consultando detalle de producto correlationId={} productId={}",
                    correlationId,
                    productId
            );

            return exteralProductsApi.getProductProductId(productId)
                    .timeout(timeOut)
                    .map(this::toDomainProduct)
                    .map(Optional::of)
                    .doOnSuccess(product -> log.debug(
                            "Detalle de producto recibido correlationId={} productId={}", correlationId, productId))
                    .doOnError(error -> log.warn(
                            "Error consultando detalle de producto correlationId={} productId={} errorType={}", correlationId, productId, error.getClass().getSimpleName()
                    ));
        });
    }

    private ProductDTO toDomainProduct(ProductDetail productDetail)
    {
        return new ProductDTO(productDetail.getId(), productDetail.getName(), productDetail.getPrice(), productDetail.getAvailability());
    }

}
