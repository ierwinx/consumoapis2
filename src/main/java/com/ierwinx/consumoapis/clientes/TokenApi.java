package com.ierwinx.consumoapis.clientes;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import com.ierwinx.consumoapis.models.Token;
import com.ierwinx.consumoapis.models.TokenRequest;

@HttpExchange("/token")
public interface TokenApi {

    @PostExchange("/autenticar")
    Token autenticar(@RequestBody TokenRequest credenciales);

}
