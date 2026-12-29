package com.ierwinx.consumoapis.controllers;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.AlumnoRequest;
import com.ierwinx.consumoapis.services.HomeService;

@WebMvcTest(HomeController.class)
class HomeControllerRouteTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HomeService homeService;

    @Test
    void abreLaVistaDeDetallePorId() throws Exception {
        when(homeService.detalle(12L)).thenReturn(alumno());

        mockMvc.perform(get("/alumno/ver/12"))
            .andExpect(status().isOk())
            .andExpect(view().name("detalle"))
            .andExpect(content().string(containsString("action=\"/alumno/actualizar/12\"")))
            .andExpect(content().string(containsString("enctype=\"multipart/form-data\"")))
            .andExpect(content().string(containsString("name=\"foto\"")));
    }

    @Test
    void abreLaVistaDeEdicionPorId() throws Exception {
        when(homeService.detalle(12L)).thenReturn(alumno());

        mockMvc.perform(get("/alumno/editar/12"))
            .andExpect(status().isOk())
            .andExpect(view().name("alumno-editar"))
            .andExpect(content().string(containsString("enctype=\"multipart/form-data\"")))
            .andExpect(content().string(containsString("name=\"foto\"")));
    }

    @Test
    void recibeElArchivoDelFormularioMultipart() throws Exception {
        when(homeService.actualizar(eq(12L), any(AlumnoRequest.class))).thenReturn(true);

        mockMvc.perform(multipart("/alumno/actualizar/12")
                .file(new MockMultipartFile("foto", "ana.png", "image/png", new byte[] {1, 2, 3}))
                .param("nombre", "Ana")
                .param("apellidos", "López")
                .param("fechaNacimiento", "2008-05-01")
                .param("matricula", "MAT-12")
                .param("grado", "3")
                .param("grupo", "A"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

    private Alumno alumno() {
        return new Alumno(12L, "Ana", "López", "2008-05-01", "MAT-12", 3, "A", null);
    }
}