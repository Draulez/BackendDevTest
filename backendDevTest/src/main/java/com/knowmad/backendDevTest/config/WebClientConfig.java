package com.knowmad.backendDevTest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig
{
    @Bean
    WebClient externalProductsWebClient(WebClient.Builder builder, ExternalProductsConfig properties)
    {
        return builder.baseUrl(properties.baseUrl().toString()).build();
    }
}
