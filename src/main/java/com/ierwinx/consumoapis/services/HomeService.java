package com.ierwinx.consumoapis.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.PageImpl;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.data.web.PagedModel;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.ierwinx.consumoapis.clientes.AlumnosApi;
import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.AlumnoRequest;
import com.ierwinx.consumoapis.models.GenericResponse;
import com.ierwinx.consumoapis.models.PagedResponse;

@Service
public class HomeService {
    
    private final AlumnosApi alumnosApi;

    public HomeService(AlumnosApi alumnosApi) {
        this.alumnosApi = alumnosApi;
    }

    public PagedModel<EntityModel<Alumno>> getAll(int pagina, int tamano) {
        GenericResponse<PagedResponse<Alumno>> respuesta = alumnosApi.obtenerPaginadosTodos(
            pagina,
            tamano
        );

        if (respuesta.errores() != null) {
            IO.println("La peticion tiene errores");
            IO.println(respuesta.errores());
        } else {
            IO.println("La respuesta no tiene errores");
        }

        PagedResponse<Alumno> datos = respuesta.datos();
        var metadata = datos.page();
        var contenido = datos.content().stream()
            .map(EntityModel::of)
            .toList();
        var paginaRespuesta = new PageImpl<>(
            contenido,
            PageRequest.of(metadata.number(), metadata.size()),
            metadata.totalElements()
        );
        return new PagedModel<>(paginaRespuesta);

    }

    public Boolean eliminar(Long id) {
        ResponseEntity<GenericResponse<?>> respuesta = alumnosApi.eliminarPorID(id);
        return respuesta.getStatusCode() == HttpStatusCode.valueOf(200);
    }

    public Alumno detalle(Long id) {
        GenericResponse<Alumno> alumno = alumnosApi.obtenerPorID(id);
        return alumno.datos();
    }

    public boolean actualizar(Long id, AlumnoRequest alumno) {
        ResponseEntity<GenericResponse<Alumno>> alumnoActualizado = alumnosApi.actualizar(id, comoFormulario(alumno));
        return alumnoActualizado.getStatusCode().is2xxSuccessful();
    }

    public Alumno guardar(AlumnoRequest alumno) {
        return alumnosApi.guardar(comoFormulario(alumno)).datos();
    }

    private MultiValueMap<String, Object> comoFormulario(AlumnoRequest alumno) {
        MultiValueMap<String, Object> formulario = new LinkedMultiValueMap<>();
        formulario.add("nombre", alumno.nombre());
        formulario.add("apellidos", alumno.apellidos());
        formulario.add("fechaNacimiento", alumno.fechaNacimiento());
        formulario.add("matricula", alumno.matricula());
        formulario.add("grado", String.valueOf(alumno.grado()));
        formulario.add("grupo", alumno.grupo());

        if (alumno.foto() != null && !alumno.foto().isEmpty()) {
            Resource foto = alumno.foto().getResource();
            formulario.add("foto", foto);
        }

        return formulario;
    }

}
