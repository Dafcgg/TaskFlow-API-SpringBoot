package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos requeridos para crear una categoría.")
public record CategoryRequestDTO(
        @Schema(description = "Nombre único de la categoría.", example = "Trabajo")
        String name,
        @Schema(description = "Descripción de la categoría.", example = "Proyectos laborales y entregables")
        String description
) {
}
