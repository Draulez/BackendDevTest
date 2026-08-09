package com.knowmad.backendDevTest.infrastructure.logger;

import org.springframework.web.server.ServerWebExchange;
import reactor.util.context.ContextView;

import java.util.UUID;

public final class CorrelationId
{
    public static final String HEADER_NAME = "X-Correlation-Id";
    public static final String CONTEXT_KEY = CorrelationId.class.getName();
    public static final String UNKNOWN = "sin-correlacion";

    private CorrelationId()
    {
    }

    // Para obtener y crear el identificador
    public static String resolve(ServerWebExchange exchange)
    {
        String incomingId = exchange.getRequest().getHeaders().getFirst(HEADER_NAME);
        return incomingId == null || incomingId.isBlank()
                ? UUID.randomUUID().toString()
                : incomingId;
    }

    //Se obtiene el identificador desde el context
    public static String from(ContextView context)
    {
        return context.getOrDefault(CONTEXT_KEY, UNKNOWN);
    }

    // Y para obtenerlos desde las peticiones HTTP
    public static String from(ServerWebExchange exchange)
    {
        Object exchangeId = exchange.getAttributes().get(CONTEXT_KEY);
        if (exchangeId instanceof String correlationId && !correlationId.isBlank()) {
            return correlationId;
        }

        String headerId = exchange.getRequest().getHeaders().getFirst(HEADER_NAME);
        return headerId == null || headerId.isBlank() ? UNKNOWN : headerId;
    }
}
