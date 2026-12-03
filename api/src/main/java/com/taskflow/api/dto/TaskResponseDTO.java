package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Representación de una tarea registrada.")
public record TaskResponseDTO(
        @Schema(description = "Identificador único de la tarea.", example = "1")
        Long id,
        @Schema(description = "Título de la tarea.", example = "Preparar presentación")
        String title,
        @Schema(description = "Descripción de la tarea.", example = "Incluir métricas del sprint")
        String description,
        @Schema(description = "Indica si la tarea fue completada.", example = "false")
        boolean completed,
        @Schema(description = "Fecha y hora de creación.", example = "2026-12-02T20:00:00")
        LocalDateTime createdAt
) {
}
