package com.knowmad.backendDevTest.infrastructure.logger;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Optional;

// Filtro necesario para el registro del inicio y resultado de cada petición HTTP, la principal ventaja es que utilizando
// Reactor context lo hace seguro respecto a cambios de hilo que puedan ser producidos por WebFlux
@Component
@Slf4j
public class RequestLoggingFilter implements WebFilter
{
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain)
    {
        String correlationId = CorrelationId.resolve(exchange);
        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getPath().value();
        long startNanos = System.nanoTime();
        exchange.getResponse().getHeaders().set(CorrelationId.HEADER_NAME, correlationId);
        exchange.getAttributes().put(CorrelationId.CONTEXT_KEY, correlationId);
        log.info("Inicio de petición correlationId={} method={} path={}", correlationId, method, path);

        return chain.filter(exchange)
                .doOnSuccess(ignored -> log.info(
                        "Fin de petición correlationId={} method={} path={} status={} durationMs={}",
                        correlationId,
                        method,
                        path,
                        status(exchange),
                        elapsedMillis(startNanos)
                ))
                .doOnError(error -> log.error(
                        "Error en petición correlationId={} method={} path={} status={} durationMs={}",
                        correlationId,
                        method,
                        path,
                        status(exchange),
                        elapsedMillis(startNanos),
                        error
                ))
                .contextWrite(context -> context.put(CorrelationId.CONTEXT_KEY, correlationId));
    }

    private String status(ServerWebExchange exchange)
    {
        return Optional.ofNullable(exchange.getResponse().getStatusCode())
                .map(HttpStatusCode::toString)
                .orElse("desconocido");
    }

    private long elapsedMillis(long startNanos)
    {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}