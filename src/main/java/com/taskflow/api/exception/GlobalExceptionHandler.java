package com.taskflow.api.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.taskflow.api.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "Recurso No Encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponseDTO> handleRouteNotFound(HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "Recurso No Encontrado", "La ruta solicitada no está disponible.", request);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidRequest(
            InvalidRequestException ex, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "Error de Validación", ex.getMessage(), request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnreadableBody(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        if (ex.getCause() instanceof JsonMappingException mappingException
                && mappingException.getPath().stream().anyMatch(field -> "role".equals(field.getFieldName()))) {
            return error(HttpStatus.BAD_REQUEST, "Error de Validación",
                    "El rol no es válido. Valores permitidos: USER, ADMIN, DEV", request);
        }
        return error(HttpStatus.BAD_REQUEST, "Solicitud Malformada",
                "El cuerpo de la solicitud JSON es obligatorio o tiene un formato inválido.", request);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDTO> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {
        return error(HttpStatus.UNAUTHORIZED, "No Autorizado", ex.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccessDenied(HttpServletRequest request) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentRole = authentication == null ? "DESCONOCIDO" : authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.replaceFirst("^ROLE_", ""))
                .findFirst().orElse("DESCONOCIDO");
        return error(HttpStatus.FORBIDDEN, "Acceso Denegado", "No puedes acceder a este recurso con el rol "
                + currentRole + ". Solo los roles ADMIN y DEV están autorizados.", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidParameter(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "Error de Validación",
                "El parámetro '" + ex.getName() + "' tiene un valor no válido.", request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.UNSUPPORTED_MEDIA_TYPE;
        ErrorResponseDTO body = new ErrorResponseDTO(status.value(), "Tipo de Contenido No Compatible",
                "Envía el cuerpo de la solicitud como application/json.", request.getRequestURI());
        return ResponseEntity.status(status).headers(ex.getHeaders()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            if ("NotBlank".equals(fieldError.getCode())) {
                errors.put(fieldError.getField(), fieldError.getDefaultMessage());
            } else {
                errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
            }
        }

        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new ErrorResponseDTO(status.value(), "Error de Validación",
                "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                request.getRequestURI(), LocalDateTime.now(), errors));
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponseDTO> handleDuplicateResource(
            DuplicateResourceException ex, HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "Conflicto de Recurso", ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpectedException(Exception ex, HttpServletRequest request)
            throws Exception {
        if (ex instanceof ErrorResponse) {
            throw ex;
        }

        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error Interno del Servidor",
                "Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.", request);
    }

    private ResponseEntity<ErrorResponseDTO> error(
            HttpStatus status, String title, String message, HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(new ErrorResponseDTO(status.value(), title, message, request.getRequestURI()));
    }
}
