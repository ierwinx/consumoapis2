package com.ierwinx.consumoapis.clientes;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.service.annotation.PutExchange;

import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.GenericResponse;
import com.ierwinx.consumoapis.models.PagedResponse;


@HttpExchange("/alumnos")
//@ClientRegistrationId("alumnos-client") en caso de tener muchos provedores de apis con eso los identifica spring
public interface AlumnosApi {
    
    @GetExchange("/findAll")
    GenericResponse<List<Alumno>> obtenerTodos();

    @GetExchange("/findBy/{id}")
    GenericResponse<Alumno> obtenerPorID(
        @PathVariable("id") Long id
    );

    @GetExchange("/findAllperPage")
    GenericResponse<PagedResponse<Alumno>> obtenerPaginadosTodos(
        @RequestParam("page") int pagina,
        @RequestParam("size") int tamano
    );

    @PostExchange(value = "/guardar", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
    GenericResponse<Alumno> guardar(
        @RequestBody MultiValueMap<String, Object> alumno
    );

    @PutExchange(value = "/actualizar/{id}", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<GenericResponse<Alumno>> actualizar(
        @PathVariable("id") Long id,
        @RequestBody MultiValueMap<String, Object> alumno
    );

    @DeleteExchange("/delete/{id}")
    ResponseEntity<GenericResponse<?>> eliminarPorID(
        @PathVariable("id") Long id
    );


}
