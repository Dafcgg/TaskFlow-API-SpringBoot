package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar o actualizar una categoría en el catálogo de TaskFlow.")
public record CategoryRequestDTO(
        @NotBlank(message = "El nombre de la categoría no puede estar vacío")
        @Size(max = 50, message = "El nombre de la categoría no puede superar los 50 caracteres")
        @Schema(description = "Nombre único de la categoría, sin distinguir mayúsculas de minúsculas.",
                example = "Desarrollo Backend", maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Size(max = 255, message = "La descripción de la categoría no puede superar los 255 caracteres")
        @Schema(description = "Descripción opcional del propósito de la categoría.",
                example = "Servicios REST, autenticación y acceso a datos", maxLength = 255, nullable = true)
        String description) {
}
