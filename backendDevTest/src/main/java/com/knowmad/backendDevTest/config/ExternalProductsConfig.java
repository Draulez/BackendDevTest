package com.knowmad.backendDevTest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;


// Configurada fuera del código desde las properties del yaml para permitir que lo podamos ejecutar en local, Docker u
// otros entornos sin modificar el cliente
@ConfigurationProperties(prefix = "external-product")
public record ExternalProductsConfig(URI baseUrl)
{}
