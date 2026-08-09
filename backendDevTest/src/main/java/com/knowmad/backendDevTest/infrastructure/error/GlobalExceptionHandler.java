package com.knowmad.backendDevTest.infrastructure.error;

import com.knowmad.backendDevTest.dto.response.ApiError;
import com.knowmad.backendDevTest.infrastructure.logger.CorrelationId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
//Handler generico para las excepciones, Spring será capaz de interceptar cada una de las excepciones definidias en esta
//clase y devolver una respuesta basada en nuestro modelo de ApiError
public class GlobalExceptionHandler
{
    //Por un lado para las genericas sea cual sea la excepción
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handlerGeneric(Exception e, ServerWebExchange request)
    {
        log.error("Error inesperado correlationId={} path={} errorType={}",
                CorrelationId.from(request),
                request.getRequest().getPath().value(),
                e.getClass().getSimpleName(),
                e);

        ApiError error = new ApiError();

        error.setTime(LocalDateTime.now());
        error.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.setError(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        error.setMessage(e.getMessage());
        error.setPath(request.getRequest().getPath().value());

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Y luego las específicas
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiError> handleProductNotFound(ProductNotFoundException e, ServerWebExchange request)
    {
        log.error("Error inesperado correlationId={} path={} errorType={}",
                CorrelationId.from(request),
                request.getRequest().getPath().value(),
                e.getClass().getSimpleName(),
                e);

        ApiError error = new ApiError();

        error.setTime(LocalDateTime.now());
        error.setStatus(HttpStatus.NOT_FOUND.value());
        error.setError(HttpStatus.NOT_FOUND.getReasonPhrase());
        error.setMessage(e.getMessage());
        error.setPath(request.getRequest().getPath().value());

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
}
