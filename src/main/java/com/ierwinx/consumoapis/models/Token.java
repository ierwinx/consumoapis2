package com.ierwinx.consumoapis.models;

public record Token(
    
    String token,
    String tipo,
    long expiraEnSegundos

) {}
