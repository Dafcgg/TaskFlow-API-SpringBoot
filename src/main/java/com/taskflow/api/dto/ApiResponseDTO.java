package com.taskflow.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta estándar de operación exitosa")
public record ApiResponseDTO<T>(
        @Schema(example = "200") int status,
        @Schema(example = "Acceso permitido: consulta realizada correctamente.") String message,
        @Schema(example = "DEV") String role,
        T data,
        LocalDateTime timestamp) {

    public ApiResponseDTO(int status, String message, String role, T data) {
        this(status, message, role, data, LocalDateTime.now());
    }
}
