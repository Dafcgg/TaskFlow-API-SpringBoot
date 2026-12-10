package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.TEXT_PLAIN_VALUE;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Salud", description = "Comprobación básica de que TaskFlow responde a solicitudes HTTP.")
public class HealthCheckController {

    @GetMapping
    @Operation(summary = "Consultar el estado del servicio",
            description = "Confirma que la API responde y devuelve su nombre y la hora local del servidor. La comprobación se limita al servicio HTTP.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado del servicio al momento de la consulta.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(type = "object", description = "Estado básico de TaskFlow.",
                                    requiredProperties = {"status", "service", "timestamp"}),
                            schemaProperties = {
                                    @SchemaProperty(name = "status", schema = @Schema(type = "string",
                                            description = "Estado reportado por el servicio.", example = "UP")),
                                    @SchemaProperty(name = "service", schema = @Schema(type = "string",
                                            description = "Nombre del servicio que responde.", example = "Taskflow API")),
                                    @SchemaProperty(name = "timestamp", schema = @Schema(type = "string",
                                            description = "Fecha y hora local del servidor en formato ISO 8601.",
                                            example = "2026-11-30T09:30:00.123"))
                            },
                            examples = @ExampleObject(value = """
                                    {
                                      "status": "UP",
                                      "service": "Taskflow API",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "500", description = "Error Interno del Servidor",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 500,
                                      "error": "Error Interno del Servidor",
                                      "message": "Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.",
                                      "path": "/api/v1/health",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public Map<String, Object> checkHealth() {
        return Map.of(
                "status", "UP",
                "service", "Taskflow API",
                "timestamp", LocalDateTime.now()
        );
    }

    @GetMapping("/message")
    @Operation(summary = "Obtener el mensaje de bienvenida",
            description = "Devuelve el saludo de TaskFlow como texto plano para comprobar rápidamente el acceso al servicio.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mensaje de bienvenida.",
                    content = @Content(mediaType = TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", description = "Saludo que devuelve TaskFlow."),
                            examples = @ExampleObject(value = """
                                    "Bienvenido"
                                    """))),
            @ApiResponse(responseCode = "500", description = "Error Interno del Servidor",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 500,
                                      "error": "Error Interno del Servidor",
                                      "message": "Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.",
                                      "path": "/api/v1/health/message",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public String getMessage() {
        return "Bienvenido";
    }

}
