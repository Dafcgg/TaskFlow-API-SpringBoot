package com.taskflow.api.controller;

import com.taskflow.api.dto.ApiResponseDTO;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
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

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(value = "/api/v1/tasks", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Tareas", description = "Creación, búsqueda, actualización, finalización y eliminación de tareas.")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Se requiere un token JWT válido.",
                content = @Content(mediaType = APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = ErrorResponseDTO.class),
                        examples = @ExampleObject(value = """
                                {
                                  "status": 401,
                                  "error": "No Autorizado",
                                  "message": "Acceso denegado: debes iniciar sesión y enviar un token JWT válido.",
                                  "path": "/api/v1/tasks",
                                  "timestamp": "2026-12-03T20:00:00"
                                }
                                """))),
        @ApiResponse(responseCode = "403", description = "Solo los roles ADMIN y DEV pueden acceder a las tareas.",
                content = @Content(mediaType = APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = ErrorResponseDTO.class),
                        examples = @ExampleObject(value = """
                                {
                                  "status": 403,
                                  "error": "Acceso Denegado",
                                  "message": "No puedes acceder a este recurso con el rol USER. Solo los roles ADMIN y DEV están autorizados.",
                                  "path": "/api/v1/tasks",
                                  "timestamp": "2026-12-03T20:00:00"
                                }
                                """)))
})
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(summary = "Listar tareas",
            description = "Devuelve las tareas registradas. Los filtros de estado y título se pueden combinar.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tareas que coinciden con los filtros. Si no hay coincidencias, data contiene una lista vacía.",
                    useReturnTypeSchema = true,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 200,
                                      "message": "Acceso permitido: listado de tareas obtenido correctamente.",
                                      "role": "DEV",
                                      "data": [
                                        {
                                          "id": 42,
                                          "title": "Implementar autenticación JWT",
                                          "description": "Configurar filtros de seguridad y generación de tokens",
                                          "completed": false,
                                          "createdAt": "2026-11-30T09:15:00"
                                        },
                                        {
                                          "id": 58,
                                          "title": "Verificar respaldo de MySQL",
                                          "description": "Restaurar una copia en el entorno de pruebas",
                                          "completed": true,
                                          "createdAt": "2026-12-01T15:40:00"
                                        }
                                      ],
                                      "timestamp": "2026-12-03T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "El filtro completed contiene un valor no válido como booleano.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "El parámetro 'completed' tiene un valor no válido.",
                                      "path": "/api/v1/tasks",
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
                                      "path": "/api/v1/tasks",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<ApiResponseDTO<List<TaskResponseDTO>>> getTasks(
            @Parameter(description = "Filtra por estado. Usa true para las completadas y false para las pendientes.",
                    example = "false")
            @RequestParam(name = "completed", required = false) Boolean completed,
            @Parameter(description = "Busca parte del título sin distinguir mayúsculas de minúsculas. Se ignora si queda vacío tras recortar los espacios exteriores.",
                    example = "autenticación")
            @RequestParam(name = "search", required = false) String search,
            @Parameter(description = "Alias del filtro por título. Se usa únicamente si se omite search.",
                    example = "autenticación")
            @RequestParam(name = "searchTitle", required = false) String searchTitle) {
        List<TaskResponseDTO> tasks = taskService.getAllTasks(completed, search != null ? search : searchTitle);
        return ResponseEntity.ok(new ApiResponseDTO<>(200, "Acceso permitido: listado de tareas obtenido correctamente.",
                getAuthenticatedRole(), tasks));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una tarea por ID",
            description = "Devuelve el título, la descripción, el estado y la fecha de creación de la tarea solicitada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarea encontrada.", useReturnTypeSchema = true,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 200,
                                      "message": "Acceso permitido: tarea encontrada.",
                                      "role": "DEV",
                                      "data": {
                                        "id": 42,
                                        "title": "Implementar autenticación JWT",
                                        "description": "Configurar filtros de seguridad y generación de tokens",
                                        "completed": false,
                                        "createdAt": "2026-11-30T09:15:00"
                                      },
                                      "timestamp": "2026-12-03T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "El ID debe ser un número entero de 64 bits.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "El parámetro 'id' tiene un valor no válido.",
                                      "path": "/api/v1/tasks/abc",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "No existe una tarea con el ID indicado",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "No existe una tarea con el ID indicado",
                                      "path": "/api/v1/tasks/999",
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
                                      "path": "/api/v1/tasks/42",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<ApiResponseDTO<TaskResponseDTO>> getTaskById(
            @Parameter(description = "Identificador de la tarea que se desea consultar.", example = "42")
            @PathVariable("id") Long id) {
        TaskResponseDTO task = taskService.getTaskById(id);
        return ResponseEntity.ok(new ApiResponseDTO<>(200, "Acceso permitido: tarea encontrada.",
                getAuthenticatedRole(), task));
    }

    @PostMapping
    @Operation(summary = "Crear una tarea",
            description = "Registra una tarea pendiente a partir de su título y descripción. El servicio asigna el ID y la fecha de creación.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tarea creada con estado pendiente.", useReturnTypeSchema = true,
                    headers = @Header(name = HttpHeaders.LOCATION, description = "URI de la tarea creada.",
                            schema = @Schema(type = "string", format = "uri"),
                            example = "http://localhost:8081/api/v1/tasks/42"),
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 201,
                                      "message": "Acceso permitido: tarea creada correctamente.",
                                      "role": "DEV",
                                      "data": {
                                        "id": 42,
                                        "title": "Diseñar el informe semanal",
                                        "description": "Incluir el avance de tareas por categoría",
                                        "completed": false,
                                        "createdAt": "2026-12-02T19:45:00"
                                      },
                                      "timestamp": "2026-12-02T19:45:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "El cuerpo es obligatorio y debe contener datos de tarea válidos.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/tasks",
                                      "timestamp": "2026-12-02T20:00:00",
                                      "validationErrors": {
                                        "title": "El título de la tarea no puede estar vacío"
                                      }
                                    }
                                    """))),
            @ApiResponse(responseCode = "415", description = "El tipo de contenido no es compatible.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 415,
                                      "error": "Tipo de Contenido No Compatible",
                                      "message": "Envía el cuerpo de la solicitud como application/json.",
                                      "path": "/api/v1/tasks",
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
                                      "path": "/api/v1/tasks",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<ApiResponseDTO<TaskResponseDTO>> createTask(@Valid @RequestBody TaskRequestDTO requestDTO) {
        TaskResponseDTO task = taskService.createTask(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment("{id}")
                .buildAndExpand(task.id())
                .toUri();
        return ResponseEntity.created(location).body(new ApiResponseDTO<>(201, "Acceso permitido: tarea creada correctamente.",
                getAuthenticatedRole(), task));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar el título y la descripción de una tarea",
            description = "Requiere un cuerpo para actualizar una tarea existente. Si se omite la descripción o se envía null, se borra la anterior. El estado y la fecha de creación se conservan.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarea actualizada.", useReturnTypeSchema = true,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 200,
                                      "message": "Acceso permitido: tarea actualizada correctamente.",
                                      "role": "ADMIN",
                                      "data": {
                                        "id": 42,
                                        "title": "Implementar autenticación JWT",
                                        "description": "Agregar rotación de claves y documentar los tiempos de expiración",
                                        "completed": false,
                                        "createdAt": "2026-11-30T09:15:00"
                                      },
                                      "timestamp": "2026-12-03T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "El ID o los datos de la tarea son inválidos, o falta el cuerpo para una tarea existente.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/tasks/42",
                                      "timestamp": "2026-12-02T20:00:00",
                                      "validationErrors": {
                                        "title": "El título de la tarea no puede estar vacío"
                                      }
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "No existe una tarea con el ID indicado",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "No existe una tarea con el ID indicado",
                                      "path": "/api/v1/tasks/999",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "415", description = "El tipo de contenido no es compatible.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 415,
                                      "error": "Tipo de Contenido No Compatible",
                                      "message": "Envía el cuerpo de la solicitud como application/json.",
                                      "path": "/api/v1/tasks/42",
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
                                      "path": "/api/v1/tasks/42",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<ApiResponseDTO<TaskResponseDTO>> updateTask(
            @Parameter(description = "Identificador de la tarea cuyo título y descripción se reemplazarán.", example = "42")
            @PathVariable("id") Long id,
            @Valid @RequestBody(required = false) TaskRequestDTO requestDTO) {
        TaskResponseDTO updatedTask = taskService.updateTask(id, requestDTO);
        return ResponseEntity.ok(new ApiResponseDTO<>(200, "Acceso permitido: tarea actualizada correctamente.",
                getAuthenticatedRole(), updatedTask));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Marcar una tarea como completada",
            description = "Cambia el estado de la tarea a completada. Si ya estaba completada, devuelve la tarea con ese mismo estado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarea con completed en true.", useReturnTypeSchema = true,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 200,
                                      "message": "Acceso permitido: tarea marcada como completada.",
                                      "role": "DEV",
                                      "data": {
                                        "id": 42,
                                        "title": "Implementar autenticación JWT",
                                        "description": "Configurar filtros de seguridad y generación de tokens",
                                        "completed": true,
                                        "createdAt": "2026-11-30T09:15:00"
                                      },
                                      "timestamp": "2026-12-03T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "El ID debe ser un número entero de 64 bits.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "El parámetro 'id' tiene un valor no válido.",
                                      "path": "/api/v1/tasks/abc/complete",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "No existe una tarea con el ID indicado",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "No existe una tarea con el ID indicado",
                                      "path": "/api/v1/tasks/999/complete",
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
                                      "path": "/api/v1/tasks/42/complete",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<ApiResponseDTO<TaskResponseDTO>> completeTask(
            @Parameter(description = "Identificador de la tarea que se marcará como completada.", example = "42")
            @PathVariable("id") Long id) {
        TaskResponseDTO completedTask = taskService.markAsCompleted(id);
        return ResponseEntity.ok(new ApiResponseDTO<>(200, "Acceso permitido: tarea marcada como completada.",
                getAuthenticatedRole(), completedTask));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una tarea",
            description = "Elimina de forma permanente la tarea identificada por el ID de la ruta.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarea eliminada.", useReturnTypeSchema = true,
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 200,
                                      "message": "Acceso permitido: tarea eliminada correctamente.",
                                      "role": "ADMIN",
                                      "timestamp": "2026-12-03T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "El ID debe ser un número entero de 64 bits.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "El parámetro 'id' tiene un valor no válido.",
                                      "path": "/api/v1/tasks/abc",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "No existe una tarea con el ID indicado",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "No existe una tarea con el ID indicado",
                                      "path": "/api/v1/tasks/999",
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
                                      "path": "/api/v1/tasks/42",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<ApiResponseDTO<Void>> deleteTask(
            @Parameter(description = "Identificador de la tarea que se eliminará.", example = "42")
            @PathVariable("id") Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(new ApiResponseDTO<>(200, "Acceso permitido: tarea eliminada correctamente.",
                getAuthenticatedRole(), null));
    }

    private String getAuthenticatedRole() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .findFirst().orElse(null);
    }
}
