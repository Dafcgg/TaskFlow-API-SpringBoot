package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos requeridos para crear o actualizar una tarea.")
public record TaskRequestDTO(
        @NotBlank(message = "El título de la tarea es obligatorio.")
        @Size(min = 3, max = 100, message = "El título debe tener entre 3 y 100 caracteres.")
        @Schema(description = "Título de la tarea.", example = "Preparar presentación")
        String title,

        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres.")
        @Schema(description = "Descripción detallada de la tarea.", example = "Incluir métricas del sprint")
        String description
) {
}
