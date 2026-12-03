package com.taskflow.api.controller;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tareas", description = "Operaciones CRUD y filtrado sobre tareas.")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(summary = "Listar tareas", description = "Obtiene todas las tareas o filtra por estado completed o texto en title.")
    @ApiResponse(responseCode = "200", description = "Listado de tareas obtenido correctamente.")
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks(
            @Parameter(description = "Filtrar por estado de completado.") @RequestParam(required = false) Boolean completed,
            @Parameter(description = "Buscar por coincidencia parcial en el título.") @RequestParam(required = false) String search) {
        return ResponseEntity.ok(taskService.getAllTasks(completed, search));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener tarea por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarea encontrada."),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada.")
    })
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PostMapping
    @Operation(summary = "Crear tarea")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tarea creada correctamente.",
                    headers = @Header(name = HttpHeaders.LOCATION, description = "URI del recurso creado.", schema = @Schema(type = "string"))),
            @ApiResponse(responseCode = "400", description = "Error de validación en los datos enviados.")
    })
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO request) {
        TaskResponseDTO created = taskService.createTask(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar tarea")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarea actualizada."),
            @ApiResponse(responseCode = "400", description = "Error de validación en los datos enviados."),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada.")
    })
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO request) {
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Marcar tarea como completada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarea marcada como completada."),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada.")
    })
    public ResponseEntity<TaskResponseDTO> markAsCompleted(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.markAsCompleted(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar tarea")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Tarea eliminada."),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada.")
    })
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
