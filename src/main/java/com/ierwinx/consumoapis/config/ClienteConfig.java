package com.ierwinx.consumoapis.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.ImportHttpServices;

import com.ierwinx.consumoapis.clientes.AlumnosApi;
import com.ierwinx.consumoapis.clientes.TokenApi;
import com.ierwinx.consumoapis.services.TokenService;

@Configuration
@ImportHttpServices(group = "token", types = TokenApi.class)
@ImportHttpServices(group = "alumnos", types = AlumnosApi.class)
public class ClienteConfig {

    // Agrega "Authorization: Bearer <token>" a todas las peticiones del grupo "alumnos".
    // ObjectProvider busca TokenService hasta que hay una petición, y así evita una dependencia circular.
    @Bean
    RestClientHttpServiceGroupConfigurer tokenAutomatico(ObjectProvider<TokenService> tokenService) {
        return grupos -> grupos.filterByName("alumnos").forEachClient((grupo, cliente) ->
            cliente.requestInterceptor((peticion, cuerpo, ejecucion) -> {
                peticion.getHeaders().setBearerAuth(tokenService.getObject().obtener());
                return ejecucion.execute(peticion, cuerpo);
            })
        );
    }

}
