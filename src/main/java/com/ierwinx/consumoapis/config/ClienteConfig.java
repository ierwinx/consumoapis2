package com.ierwinx.consumoapis.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import com.ierwinx.consumoapis.clientes.AlumnosApi;
import com.ierwinx.consumoapis.clientes.TokenApi;
import com.ierwinx.consumoapis.services.TokenService;

@Configuration
public class ClienteConfig {

    @Bean("alumnosRestClient")
    RestClient alumnosRestClient(
        RestClient.Builder builder,
        @Value("${escuela.api.base-url}") String baseUrl,
        @Value("${escuela.api.connect-timeout}") Duration connectTimeout,
        @Value("${escuela.api.read-timeout}") Duration readTimeout
    ) {
        return crearCliente(builder, baseUrl, connectTimeout, readTimeout);
    }

    @Bean("tokenRestClient")
    RestClient tokenRestClient(
        RestClient.Builder builder,
        @Value("${escuela.api.base-url}") String baseUrl,
        @Value("${escuela.api.connect-timeout}") Duration connectTimeout,
        @Value("${escuela.api.read-timeout}") Duration readTimeout
    ) {
        return crearCliente(builder, baseUrl, connectTimeout, readTimeout);
    }

    @Bean
    AlumnosApi alumnosApi(@Qualifier("alumnosRestClient") RestClient restClient, TokenService tokenService) {
        return new AlumnosApi(restClient, tokenService);
    }

    @Bean
    TokenApi tokenApi(@Qualifier("tokenRestClient") RestClient restClient) {
        return new TokenApi(restClient);
    }

    private RestClient crearCliente(
        RestClient.Builder builder,
        String baseUrl,
        Duration connectTimeout,
        Duration readTimeout
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        return builder.baseUrl(baseUrl)
            .requestFactory(requestFactory)
            .build();
    }
}
