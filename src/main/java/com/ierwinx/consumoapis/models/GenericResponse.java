package com.ierwinx.consumoapis.models;

import java.util.List;

public record GenericResponse<T>(

    String mensaje,
    
    T datos,

    List<ErrorDetalle> errores

) { }