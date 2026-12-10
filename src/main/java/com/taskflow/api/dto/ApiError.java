package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cuerpo JSON de error que genera Spring Boot para solicitudes fallidas.")
public record ApiError(
        @Schema(description = "Fecha y hora del error con desplazamiento UTC.", format = "date-time",
                example = "2026-11-30T14:30:00.123+00:00")
        String timestamp,
        @Schema(description = "Código de estado HTTP.", example = "400")
        int status,
        @Schema(description = "Nombre estándar del estado HTTP.", example = "Bad Request")
        String error,
        @Schema(description = "Ruta de la solicitud que produjo el error.", example = "/api/v1/tasks/abc")
        String path) {
}
