package com.ierwinx.consumoapis.models;

import org.springframework.web.multipart.MultipartFile;

public record AlumnoRequest(

    String nombre,

    String apellidos,

    String fechaNacimiento,

    String matricula,

    int grado,

    String grupo,

    MultipartFile foto

) {

}