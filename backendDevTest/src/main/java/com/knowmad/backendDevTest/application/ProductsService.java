package com.knowmad.backendDevTest.application;

import com.knowmad.backendDevTest.domain.ProductDTO;
import com.knowmad.backendDevTest.infrastructure.logger.CorrelationId;
import com.knowmad.backendDevTest.infrastructure.rest.ExternalProductsClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@Slf4j
public class ProductsService
{
    private final ExternalProductsClient externalProductsClient;

    public ProductsService(ExternalProductsClient externalProductsClient)
    {
        this.externalProductsClient = externalProductsClient;
    }

    public Mono<List<ProductDTO>> findSimilarProducts(String productId)
    {
        return Mono.deferContextual(context -> {
            String correlationId = CorrelationId.from(context);
            log.info("Buscando productos similares correlationId={} productId={}", correlationId, productId);

            return externalProductsClient.getSimilarProductsIds(productId)
                    .flatMapMany(Flux::fromIterable)
                    .flatMapSequential(
                            productIdAux -> externalProductsClient.getProductDetail(productIdAux).onErrorResume(error -> Mono.empty()),
                            4
                    )
                    .flatMap(Mono::justOrEmpty)
                    .collectList()
                    .doOnSuccess(products -> log.info("Productos similares obtenidos correlationId={} productId={} count={}",
                            correlationId,productId, products.size()))
                    .doOnError(error -> log.error("No se pudieron obtener los productos similares correlationId={} productId={} errorType={}",
                            correlationId,productId,error.getClass().getSimpleName(),error));
        });

    }
}
