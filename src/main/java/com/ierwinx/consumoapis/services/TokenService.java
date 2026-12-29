package com.ierwinx.consumoapis.services;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ierwinx.consumoapis.clientes.TokenApi;
import com.ierwinx.consumoapis.models.Token;
import com.ierwinx.consumoapis.models.TokenRequest;

@Service
public class TokenService {

    // Se renueva un minuto antes para no mandar un token a punto de vencer
    private static final long MARGEN_SEGUNDOS = 60;

    private final TokenApi tokenApi;
    private final TokenRequest credenciales;

    private String token;
    private Instant renovarEn = Instant.MIN;

    public TokenService(
        TokenApi tokenApi,
        @Value("${escuela.correo}") String correo,
        @Value("${escuela.contrasena}") String contrasena
    ) {
        this.tokenApi = tokenApi;
        this.credenciales = new TokenRequest(correo, contrasena);
    }

    // synchronized: si llegan varias peticiones a la vez, solo una pide el token nuevo
    public synchronized String obtener() {
        if (!Instant.now().isBefore(renovarEn)) {
            Token nuevo = tokenApi.autenticar(credenciales);
            token = nuevo.token();
            renovarEn = Instant.now().plusSeconds(nuevo.expiraEnSegundos() - MARGEN_SEGUNDOS);
        }
        return token;
    }

}
