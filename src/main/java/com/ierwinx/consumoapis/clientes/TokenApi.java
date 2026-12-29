package com.ierwinx.consumoapis.clientes;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import com.ierwinx.consumoapis.models.Token;
import com.ierwinx.consumoapis.models.TokenRequest;

public class TokenApi {

    private final RestClient restClient;

    public TokenApi(RestClient restClient) {
        this.restClient = restClient;
    }

    public Token autenticar(TokenRequest credenciales) {
        return restClient.post()
            .uri("/token/autenticar")
            .contentType(MediaType.APPLICATION_JSON)
            .body(credenciales)
            .retrieve()
            .body(Token.class);
    }
}
