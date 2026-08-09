package com.knowmad.backendDevTest.infrastructure.error;

// Creamos una excepción personalziada para cuando un identificador de producto no existiese en la API
public class ProductNotFoundException extends RuntimeException
{
    public ProductNotFoundException(String productId)
    {
        super("Producto no encontrado: " + productId);
    }
}
