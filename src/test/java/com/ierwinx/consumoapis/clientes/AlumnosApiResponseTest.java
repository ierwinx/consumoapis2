package com.ierwinx.consumoapis.clientes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.GenericResponse;
import com.ierwinx.consumoapis.models.PagedResponse;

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
        AlumnosApi api = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(builder.build()))
            .build()
            .createClient(AlumnosApi.class);
        api.obtenerPaginadosTodos(1, 10);
    }

    @Test
    void actualizaConMultipartIncluyendoLaFotoComoArchivoYAceptaCreated() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8080");
        server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://localhost:8080/alumnos/actualizar/12"))
            .andExpect(method(HttpMethod.PUT))
            .andExpect(content().contentTypeCompatibleWith(MediaType.MULTIPART_FORM_DATA))
            .andExpect(content().string(containsString("name=\"nombre\"")))
            .andExpect(content().string(containsString("name=\"grado\"")))
            .andExpect(content().string(containsString("name=\"foto\"; filename=\"ana.png\"")))
            .andExpect(content().string(containsString("imagen-prueba")))
            .andRespond(withStatus(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"mensaje\":\"Alumno actualizado\",\"datos\":null,\"errores\":[]}"));
        AlumnosApi api = HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(builder.build()))
            .build()
            .createClient(AlumnosApi.class);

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
}