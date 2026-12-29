package com.ierwinx.consumoapis.clientes;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.GenericResponse;
import com.ierwinx.consumoapis.models.PagedResponse;
import com.ierwinx.consumoapis.services.TokenService;

public class AlumnosApi {

    private final RestClient restClient;
    private final TokenService tokenService;

    public AlumnosApi(RestClient restClient, TokenService tokenService) {
        this.restClient = restClient;
        this.tokenService = tokenService;
    }

    public GenericResponse<List<Alumno>> obtenerTodos() {
        return restClient.get()
            .uri("/alumnos/findAll")
            .headers(headers -> headers.setBearerAuth(tokenService.obtener()))
            .retrieve()
            .body(new ParameterizedTypeReference<GenericResponse<List<Alumno>>>() { });
    }

    public GenericResponse<Alumno> obtenerPorID(Long id) {
        return restClient.get()
            .uri("/alumnos/findBy/{id}", id)
            .headers(headers -> headers.setBearerAuth(tokenService.obtener()))
            .retrieve()
            .body(new ParameterizedTypeReference<GenericResponse<Alumno>>() { });
    }

    public GenericResponse<PagedResponse<Alumno>> obtenerPaginadosTodos(int pagina, int tamano) {
        return restClient.get()
            .uri(uriBuilder -> uriBuilder.path("/alumnos/findAllperPage")
                .queryParam("page", pagina)
                .queryParam("size", tamano)
                .build())
            .headers(headers -> headers.setBearerAuth(tokenService.obtener()))
            .retrieve()
            .body(new ParameterizedTypeReference<GenericResponse<PagedResponse<Alumno>>>() { });
    }

    public GenericResponse<Alumno> guardar(MultiValueMap<String, Object> alumno) {
        return restClient.post()
            .uri("/alumnos/guardar")
            .headers(headers -> headers.setBearerAuth(tokenService.obtener()))
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(alumno)
            .retrieve()
            .body(new ParameterizedTypeReference<GenericResponse<Alumno>>() { });
    }

    public ResponseEntity<GenericResponse<Alumno>> actualizar(Long id, MultiValueMap<String, Object> alumno) {
        return restClient.put()
            .uri("/alumnos/actualizar/{id}", id)
            .headers(headers -> headers.setBearerAuth(tokenService.obtener()))
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(alumno)
            .retrieve()
            .toEntity(new ParameterizedTypeReference<GenericResponse<Alumno>>() { });
    }

    public ResponseEntity<GenericResponse<?>> eliminarPorID(Long id) {
        return restClient.delete()
            .uri("/alumnos/delete/{id}", id)
            .headers(headers -> headers.setBearerAuth(tokenService.obtener()))
            .retrieve()
            .toEntity(new ParameterizedTypeReference<GenericResponse<?>>() { });
    }
}
