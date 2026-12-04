package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de autenticación con Token JWT")
public record AuthResponseDTO(
        @Schema(description = "Token JWT firmado digitalmente", example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,
        @Schema(description = "Tipo de esquema de autorización", example = "Bearer")
        String tokenType,
        @Schema(description = "Rol asignado al usuario", example = "ADMIN")
        String role) {

    public AuthResponseDTO(String token, String role) {
        this(token, "Bearer", role);
    }
}
