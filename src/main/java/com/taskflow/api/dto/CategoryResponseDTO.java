package com.taskflow.api.dto;

import com.taskflow.api.model.Category;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoría registrada con el identificador asignado por TaskFlow.")
public record CategoryResponseDTO(
        @Schema(description = "Identificador asignado a la categoría.", example = "4")
        Long id,
        @Schema(description = "Nombre de la categoría.", example = "Desarrollo Backend", maxLength = 50)
        String name,
        @Schema(description = "Propósito de la categoría. El valor es null si no se especificó.",
                example = "Servicios REST, autenticación y acceso a datos", maxLength = 255, nullable = true)
        String description) {

    public static CategoryResponseDTO fromEntity(Category category) {
        return new CategoryResponseDTO(category.getId(), category.getName(), category.getDescription());
    }
}
