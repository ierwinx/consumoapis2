package com.ierwinx.consumoapis.clientes;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.GenericResponse;
import com.ierwinx.consumoapis.models.PagedResponse;
import com.ierwinx.consumoapis.models.Token;
import com.ierwinx.consumoapis.models.TokenRequest;
import com.ierwinx.consumoapis.services.TokenService;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

class AlumnosApiResponseTest {

    private MockRestServiceServer server;

    @Test
    void deserializaElDtoPaginadoDesdeLaRespuestaJson() {
        String json = """
            {
              "mensaje": "OK",
              "datos": {
                "content": [{
                  "id": 42,
                  "nombre": "Ana",
                  "apellidos": "López",
                  "fechaNacimiento": "2008-05-01",
                  "matricula": "MAT-1",
                  "grado": 3,
                  "grupo": "A",
                  "foto": null
                }],
                "page": {
                  "size": 10,
                  "totalElements": 1,
                  "totalPages": 1,
                  "number": 0
                }
              },
              "errores": []
            }
            """;
        var objectMapper = JsonMapper.builder().build();

        GenericResponse<PagedResponse<Alumno>> respuesta = objectMapper.readValue(
            json,
            new TypeReference<GenericResponse<PagedResponse<Alumno>>>() { }
        );

        assertEquals(42L, respuesta.datos().content().getFirst().id());
        assertEquals("Ana", respuesta.datos().content().getFirst().nombre());
        assertEquals(1, respuesta.datos().page().totalElements());
        assertEquals(1, respuesta.datos().page().totalPages());
        assertEquals(0, respuesta.datos().page().number());
    }

    @AfterEach
    void verificaQueNoQuedenSolicitudesPendientes() {
        if (server != null) {
            server.verify();
        }
    }

    @Test
    void enviaLaPaginaSolicitadaComoParametrosDeConsulta() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8080");
        server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost:8080/alumnos/findAllperPage?page=1&size=10"))
            .andExpect(method(HttpMethod.GET))
            .andExpect(header("Authorization", "Bearer token-prueba"))
            .andRespond(withSuccess("""
                {
                  "mensaje": "OK",
                  "datos": {
                    "content": [],
                    "page": {
                      "size": 10,
                      "totalElements": 0,
                      "totalPages": 0,
                      "number": 0
                    }
                  },
                  "errores": []
                }
                """, MediaType.APPLICATION_JSON));
        AlumnosApi api = new AlumnosApi(builder.build(), tokenService());
        api.obtenerPaginadosTodos(1, 10);
    }

    @Test
    void actualizaConMultipartIncluyendoLaFotoComoArchivoYAceptaCreated() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8080");
        server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost:8080/alumnos/actualizar/12"))
            .andExpect(method(HttpMethod.PUT))
            .andExpect(header("Authorization", "Bearer token-prueba"))
            .andExpect(content().contentTypeCompatibleWith(MediaType.MULTIPART_FORM_DATA))
            .andExpect(content().string(containsString("name=\"nombre\"")))
            .andExpect(content().string(containsString("name=\"grado\"")))
            .andExpect(content().string(containsString("name=\"foto\"; filename=\"ana.png\"")))
            .andExpect(content().string(containsString("imagen-prueba")))
            .andRespond(withStatus(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"mensaje\":\"Alumno actualizado\",\"datos\":null,\"errores\":[]}"));
        AlumnosApi api = new AlumnosApi(builder.build(), tokenService());

        MultiValueMap<String, Object> formulario = new LinkedMultiValueMap<>();
        formulario.add("nombre", "Ana");
        formulario.add("apellidos", "López");
        formulario.add("fechaNacimiento", "2008-05-01");
        formulario.add("matricula", "MAT-12");
        formulario.add("grado", "3");
        formulario.add("grupo", "A");
        formulario.add("foto", new ByteArrayResource("imagen-prueba".getBytes()) {
            @Override
            public String getFilename() {
                return "ana.png";
            }
        });

        var respuesta = api.actualizar(12L, formulario);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
    }

    @Test
    void autenticaEnviandoLasCredencialesComoJson() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8080");
        server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost:8080/token/autenticar"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(content().string(containsString("\"correo\":\"ana@example.com\"")))
            .andExpect(content().string(containsString("\"contrasena\":\"secreto\"")))
            .andRespond(withSuccess("""
                {"token":"jwt-prueba","tipo":"Bearer","expiraEnSegundos":3600}
                """, MediaType.APPLICATION_JSON));
        TokenApi api = new TokenApi(builder.build());

        Token respuesta = api.autenticar(new TokenRequest("ana@example.com", "secreto"));

        assertEquals("jwt-prueba", respuesta.token());
        assertEquals(3600, respuesta.expiraEnSegundos());
    }

    private TokenService tokenService() {
        TokenService tokenService = mock(TokenService.class);
        when(tokenService.obtener()).thenReturn("token-prueba");
        return tokenService;
    }
}