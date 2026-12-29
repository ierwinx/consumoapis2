package com.ierwinx.consumoapis.controllers;

import org.springframework.data.web.PagedModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.ierwinx.consumoapis.models.Alumno;
import com.ierwinx.consumoapis.models.AlumnoRequest;
import com.ierwinx.consumoapis.services.HomeService;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }
    
    @GetMapping("/")
    public String home(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
        int tamano = 10;
        int paginaSolicitada = Math.max(page, 0);
        PagedModel<EntityModel<Alumno>> resultado = homeService.getAll(paginaSolicitada, tamano);

        long totalPaginas = resultado.getMetadata().totalPages();
        if (totalPaginas > 0 && paginaSolicitada >= totalPaginas) {
            paginaSolicitada = (int) totalPaginas - 1;
            resultado = homeService.getAll(paginaSolicitada, tamano);
        }

        long paginaActual = resultado.getMetadata().number();
        long totalRegistros = resultado.getMetadata().totalElements();
        model.addAttribute("alumnos", resultado.getContent());
        model.addAttribute("paginaActual", paginaActual);
        model.addAttribute("totalPaginas", resultado.getMetadata().totalPages());
        model.addAttribute("totalRegistros", totalRegistros);
        model.addAttribute("inicioRegistro", totalRegistros == 0 ? 0 : paginaActual * tamano + 1);
        model.addAttribute("finRegistro", Math.min((paginaActual + 1) * tamano, totalRegistros));
        model.addAttribute("hayAnterior", paginaActual > 0);
        model.addAttribute("haySiguiente", paginaActual + 1 < resultado.getMetadata().totalPages());
        return "home";
    }

    @GetMapping("/alumno/eliminar/{id}")
    public String eliminar(@PathVariable("id") Long id, Model model) {
        model.addAttribute("eliminado", homeService.eliminar(id));
        return "eliminar";
    }

    @GetMapping("/alumno/ver/{id}")
    public String ver(@PathVariable("id") Long id, Model model) {
        model.addAttribute("alumno", homeService.detalle(id));
        return "detalle";
    }

    @GetMapping("/alumno/editar/{id}")
    public String editar(@PathVariable("id") Long id, @RequestParam(name = "error", defaultValue = "false") boolean error, Model model) {
        model.addAttribute("alumno", homeService.detalle(id));
        model.addAttribute("errorActualizacion", error);
        return "alumno-editar";
    }

    @PostMapping(value = "/alumno/actualizar/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String actualizar(@PathVariable("id") Long id, @ModelAttribute AlumnoRequest alumno) {
        if (homeService.actualizar(id, alumno)) {
            return "redirect:/";
        }
        return "redirect:/alumno/editar/" + id + "?error=true";
    }
    

}
