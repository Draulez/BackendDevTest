package com.knowmad.backendDevTest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;


@ConfigurationProperties(prefix = "external-product")
public record ExternalProductsConfig(URI baseUrl)
{}
