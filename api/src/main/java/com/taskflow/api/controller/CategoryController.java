package com.taskflow.api.controller;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping({"/api/v1/categories", "/api/v1/category"})
@Tag(name = "Categorías", description = "Consulta, registro, actualización y eliminación de categorías en el catálogo de TaskFlow.")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "Listar categorías",
            description = "Devuelve el catálogo completo de categorías con su identificador, nombre y descripción.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categorías disponibles. Si el catálogo está vacío, devuelve una lista vacía.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = CategoryResponseDTO.class)),
                            examples = @ExampleObject(value = """
                                    [
                                      {
                                        "id": 4,
                                        "name": "Desarrollo Backend",
                                        "description": "Servicios REST, autenticación y acceso a datos"
                                      },
                                      {
                                        "id": 7,
                                        "name": "Aseguramiento de calidad",
                                        "description": "Pruebas de integración y revisión de regresiones"
                                      }
                                    ]
                                    """))),
            @ApiResponse(responseCode = "500", description = "Error Interno del Servidor",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 500,
                                      "error": "Error Interno del Servidor",
                                      "message": "Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.",
                                      "path": "/api/v1/categories",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<List<CategoryResponseDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @PostMapping
    @Operation(summary = "Crear una categoría",
            description = "Registra una categoría con un nombre único y una descripción opcional. La comparación de nombres ignora mayúsculas y minúsculas.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoría creada.",
                    headers = @Header(name = HttpHeaders.LOCATION,
                            description = "URI asignada a la categoría creada, basada en la ruta de la solicitud.",
                            schema = @Schema(type = "string", format = "uri"),
                            example = "http://localhost:8081/api/v1/categories/4"),
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CategoryResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "id": 4,
                                      "name": "Operaciones",
                                      "description": "Monitoreo, respaldos y mantenimiento de servicios"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "Falta el cuerpo o el nombre, el JSON es ilegible o algún campo supera su longitud máxima.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/categories",
                                      "timestamp": "2026-12-02T20:00:00",
                                      "validationErrors": {
                                        "name": "El nombre de la categoría no puede estar vacío"
                                      }
                                    }
                                    """))),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 409,
                                      "error": "Conflicto de Recurso",
                                      "message": "Ya existe una categoría con ese nombre",
                                      "path": "/api/v1/categories",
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
                                      "path": "/api/v1/categories",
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
                                      "path": "/api/v1/categories",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<CategoryResponseDTO> createCategory(@Valid @RequestBody CategoryRequestDTO requestDTO) {
        CategoryResponseDTO category = categoryService.createCategory(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment("{id}")
                .buildAndExpand(category.id())
                .toUri();
        return ResponseEntity.created(location).body(category);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una categoría",
            description = "Reemplaza el nombre y la descripción de una categoría existente. El nombre debe ser único y, si se omite la descripción o se envía null, se borra la anterior.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría actualizada.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CategoryResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "id": 4,
                                      "name": "Plataforma Backend",
                                      "description": "Servicios REST e integraciones para equipos internos"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "El ID o los datos de la categoría son inválidos, o falta el cuerpo para una categoría existente.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/categories/4",
                                      "timestamp": "2026-12-02T20:00:00",
                                      "validationErrors": {
                                        "name": "El nombre de la categoría no puede estar vacío"
                                      }
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con el ID indicado",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "No existe una categoría con el ID indicado",
                                      "path": "/api/v1/categories/999",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "409", description = "Otra categoría ya usa ese nombre.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 409,
                                      "error": "Conflicto de Recurso",
                                      "message": "Ya existe una categoría con ese nombre",
                                      "path": "/api/v1/categories/4",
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
                                      "path": "/api/v1/categories/4",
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
                                      "path": "/api/v1/categories/4",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<CategoryResponseDTO> updateCategory(
            @Parameter(description = "Identificador de la categoría que se actualizará.", example = "4")
            @PathVariable("id") Long id,
            @Valid @RequestBody(required = false) CategoryRequestDTO requestDTO) {
        return ResponseEntity.ok(categoryService.updateCategory(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una categoría",
            description = "Elimina de forma permanente la categoría con el ID indicado del catálogo.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoría eliminada. La respuesta no incluye cuerpo."),
            @ApiResponse(responseCode = "400", description = "El ID debe ser un número entero de 64 bits.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "El parámetro 'id' tiene un valor no válido.",
                                      "path": "/api/v1/categories/abc",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con el ID indicado",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "No existe una categoría con el ID indicado",
                                      "path": "/api/v1/categories/999",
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
                                      "path": "/api/v1/categories/4",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "Identificador de la categoría que se eliminará.", example = "4")
            @PathVariable("id") Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
