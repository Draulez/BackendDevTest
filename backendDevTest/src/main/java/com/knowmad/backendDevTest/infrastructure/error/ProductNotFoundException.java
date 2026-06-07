package com.knowmad.backendDevTest.infrastructure.error;

public class ProductNotFoundException extends RuntimeException
{
    public ProductNotFoundException(String productId)
    {
        super("Producto no encontrado: " + productId);
    }
}
