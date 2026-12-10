package com.taskflow.api.dto;

import com.taskflow.api.model.Task;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Tarea registrada con su identificador, estado y fecha de creación.")
public record TaskResponseDTO(
        @Schema(description = "Identificador asignado a la tarea.", example = "42")
        Long id,
        @Schema(description = "Título de la tarea.", example = "Implementar autenticación JWT", maxLength = 100)
        String title,
        @Schema(description = "Detalles del trabajo previsto. El valor es null si no se especificaron.",
                example = "Configurar filtros de seguridad y generación de tokens", maxLength = 300, nullable = true)
        String description,
        @Schema(description = "Indica si la tarea está completada.", example = "false")
        boolean completed,
        @Schema(description = "Fecha y hora local de creación en formato ISO 8601, sin desplazamiento UTC.",
                implementation = String.class, example = "2026-11-30T09:15:00")
        LocalDateTime createdAt) {

    public static TaskResponseDTO fromEntity(Task task) {
        return new TaskResponseDTO(task.getId(), task.getTitle(), task.getDescription(),
                task.isCompleted(), task.getCreatedAt());
    }
}
