package com.ierwinx.consumoapis.models;

public record Alumno(

    Long id,

    String nombre,
    
    String apellidos,
    
    String fechaNacimiento,
    
    String matricula,
    
    int grado,
    
    String grupo,

    String foto

) {

}