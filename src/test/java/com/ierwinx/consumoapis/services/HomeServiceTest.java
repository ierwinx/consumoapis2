package com.ierwinx.consumoapis.services;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.ierwinx.consumoapis.clientes.AlumnosApi;
import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.AlumnoRequest;
import com.ierwinx.consumoapis.models.GenericResponse;

class HomeServiceTest {

    @Test
    void consideraExitosaLaRespuestaCreatedDelBackend() {
        AlumnosApi alumnosApi = mock(AlumnosApi.class);
        AlumnoRequest alumno = new AlumnoRequest("Ana", "López", "2008-05-01", "MAT-12", 3, "A", null);
        when(alumnosApi.actualizar(eq(12L), any()))
            .thenReturn(ResponseEntity.<GenericResponse<Alumno>>status(HttpStatus.CREATED).build());
        HomeService homeService = new HomeService(alumnosApi);

        assertTrue(homeService.actualizar(12L, alumno));
        verify(alumnosApi).actualizar(eq(12L), argThat(formulario ->
            "Ana".equals(formulario.getFirst("nombre")) && !formulario.containsKey("foto")
        ));
    }

    @Test
    void convierteLaFotoSubidaEnParteDeArchivoDelFormularioMultipart() {
        AlumnosApi alumnosApi = mock(AlumnosApi.class);
        MultipartFile foto = mock(MultipartFile.class);
        Resource recurso = new ByteArrayResource("imagen".getBytes()) {
            @Override
            public String getFilename() {
                return "ana.png";
            }
        };
        when(foto.isEmpty()).thenReturn(false);
        when(foto.getResource()).thenReturn(recurso);
        when(alumnosApi.actualizar(eq(12L), any()))
            .thenReturn(ResponseEntity.<GenericResponse<Alumno>>status(HttpStatus.CREATED).build());
        HomeService homeService = new HomeService(alumnosApi);
        AlumnoRequest alumno = new AlumnoRequest("Ana", "López", "2008-05-01", "MAT-12", 3, "A", foto);

        assertTrue(homeService.actualizar(12L, alumno));
        verify(alumnosApi).actualizar(eq(12L), argThat(formulario ->
            formulario.getFirst("foto") == recurso
                && formulario.getFirst("foto") instanceof Resource
                && "ana.png".equals(((Resource) formulario.getFirst("foto")).getFilename())
        ));
    }
}