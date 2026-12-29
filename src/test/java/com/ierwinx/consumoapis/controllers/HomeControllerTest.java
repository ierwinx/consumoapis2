package com.ierwinx.consumoapis.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.ui.ExtendedModelMap;

import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.AlumnoRequest;
import com.ierwinx.consumoapis.services.HomeService;

class HomeControllerTest {

    @Test
    void solicitaLaPaginaElegidaEnBloquesDeDiez() {
        HomeService homeService = mock(HomeService.class);
        when(homeService.getAll(1, 10)).thenReturn(pagina(1, 15));
        HomeController controller = new HomeController(homeService);
        ExtendedModelMap model = new ExtendedModelMap();

        String vista = controller.home(1, model);

        assertEquals("home", vista);
        assertEquals(1L, model.get("paginaActual"));
        assertEquals(2L, model.get("totalPaginas"));
        assertEquals(11L, model.get("inicioRegistro"));
        assertEquals(15L, model.get("finRegistro"));
        verify(homeService).getAll(1, 10);
    }

    @Test
    void limitaUnaPaginaFueraDeRangoALaUltimaDisponible() {
        HomeService homeService = mock(HomeService.class);
        when(homeService.getAll(8, 10)).thenReturn(pagina(8, 23));
        when(homeService.getAll(2, 10)).thenReturn(pagina(2, 23));
        HomeController controller = new HomeController(homeService);
        ExtendedModelMap model = new ExtendedModelMap();

        controller.home(8, model);

        assertEquals(2L, model.get("paginaActual"));
        assertEquals(23L, model.get("finRegistro"));
        verify(homeService).getAll(8, 10);
        verify(homeService).getAll(2, 10);
    }

    @Test
    void cargaElAlumnoEnLaVistaDeEdicion() {
        HomeService homeService = mock(HomeService.class);
        Alumno alumno = new Alumno(12L, "Ana", "López", "2008-05-01", "MAT-12", 3, "A", null);
        when(homeService.detalle(12L)).thenReturn(alumno);
        HomeController controller = new HomeController(homeService);
        ExtendedModelMap model = new ExtendedModelMap();

        String vista = controller.editar(12L, false, model);

        assertEquals("alumno-editar", vista);
        assertEquals(alumno, model.get("alumno"));
        assertEquals(false, model.get("errorActualizacion"));
        verify(homeService).detalle(12L);
    }

    @Test
    void redirigeAlInicioCuandoLaActualizacionEsExitosa() {
        HomeService homeService = mock(HomeService.class);
        AlumnoRequest alumno = new AlumnoRequest("Ana", "López", "2008-05-01", "MAT-12", 3, "A", null);
        when(homeService.actualizar(12L, alumno)).thenReturn(true);
        HomeController controller = new HomeController(homeService);

        assertEquals("redirect:/", controller.actualizar(12L, alumno));
        verify(homeService).actualizar(12L, alumno);
    }

    @Test
    void regresaAEdicionSiLaActualizacionNoFueExitosa() {
        HomeService homeService = mock(HomeService.class);
        AlumnoRequest alumno = new AlumnoRequest("Ana", "López", "2008-05-01", "MAT-12", 3, "A", null);
        when(homeService.actualizar(12L, alumno)).thenReturn(false);
        HomeController controller = new HomeController(homeService);

        assertEquals("redirect:/alumno/editar/12?error=true", controller.actualizar(12L, alumno));
        verify(homeService).actualizar(12L, alumno);
    }

    private PagedModel<EntityModel<Alumno>> pagina(int numero, long totalRegistros) {
        int cantidad = (int) Math.max(0, Math.min(10, totalRegistros - (long) numero * 10));
        List<EntityModel<Alumno>> contenido = IntStream.range(0, cantidad)
            .mapToObj(indice -> EntityModel.of(new Alumno((long) indice, "Ana", "López", "2008-05-01", "MAT-" + indice, 3, "A", null)))
            .toList();
        return new PagedModel<>(new PageImpl<>(contenido, PageRequest.of(numero, 10), totalRegistros));
    }
}