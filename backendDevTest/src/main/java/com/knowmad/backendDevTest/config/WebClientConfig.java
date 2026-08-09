package com.knowmad.backendDevTest.config;

import com.knowmad.backendDevTest.generated.client.invoker.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.knowmad.backendDevTest.generated.client.api.DefaultApi;

// Aquí hacemos la generación del cliente mediante la funcionalidad de inyección de dependencias de Spring con bean
// para crear el cliente mediante la URL de la API externa
@Configuration
public class WebClientConfig
{
    @Bean
    DefaultApi externalProductsApi(ExternalProductsConfig properties)
    {
        ApiClient apiClient = new ApiClient().setBasePath(properties.baseUrl().toString());
        return new DefaultApi(apiClient);
    }
}
