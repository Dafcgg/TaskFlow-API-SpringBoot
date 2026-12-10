package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskStatsResponse;
import com.taskflow.api.service.TaskStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/api/v1/stats")
@ConditionalOnProperty(prefix = "taskflow.stats", name = "enabled", havingValue = "true")
@Tag(name = "Estadísticas", description = "Totales de tareas y datos del entorno de ejecución.")
public class StatsController {

    private final TaskStatsService taskStatsService;

    public StatsController(TaskStatsService taskStatsService) {
        this.taskStatsService = taskStatsService;
    }

    @GetMapping
    @Operation(summary = "Consultar estadísticas de tareas",
            description = "Calcula el total de tareas, las completadas y las pendientes. Está disponible cuando taskflow.stats.enabled es true.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Totales, nombre del entorno y hora local del cálculo.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TaskStatsResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "totalTasks": 12,
                                      "completedTasks": 5,
                                      "pendingTasks": 7,
                                      "environment": "Desarrollo Local",
                                      "generatedAt": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "La ruta no está disponible si las estadísticas están desactivadas.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "La ruta solicitada no está disponible.",
                                      "path": "/api/v1/stats",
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
                                      "path": "/api/v1/stats",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public TaskStatsResponse getStats() {
        return taskStatsService.calculateStats();
    }
}
