package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos requeridos para crear o actualizar una tarea.")
public record TaskRequestDTO(
        @Schema(description = "Título de la tarea.", example = "Preparar presentación")
        String title,
        @Schema(description = "Descripción detallada de la tarea.", example = "Incluir métricas del sprint")
        String description
) {
}
