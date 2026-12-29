package com.ierwinx.consumoapis.models;

import java.util.List;

public record PagedResponse<T>(

    List<T> content,

    PageMetadata page

) {

    public record PageMetadata(

        int size,

        long totalElements,

        int totalPages,

        int number

    ) { }

}