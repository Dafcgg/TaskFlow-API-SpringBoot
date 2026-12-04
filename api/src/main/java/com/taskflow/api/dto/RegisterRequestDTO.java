package com.taskflow.api.dto;

import com.taskflow.api.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para el registro de un nuevo usuario")
public record RegisterRequestDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
        @Schema(description = "Nombre de usuario único", example = "dilan")
        String username,
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
        @Schema(description = "Contraseña de acceso", example = "dilan123")
        String password,
        @NotNull(message = "El rol es obligatorio. Valores permitidos: USER, ADMIN, DEV")
        @Schema(description = "Rol del usuario", implementation = String.class,
                allowableValues = {"USER", "ADMIN", "DEV"}, example = "DEV")
        Role role) {

    public RegisterRequestDTO {
        if (username != null) {
            username = username.trim();
        }
    }
}
