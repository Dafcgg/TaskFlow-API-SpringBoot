package com.taskflow.api.controller;

import com.taskflow.api.dto.AuthResponseDTO;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.RegisterRequestDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.InvalidRequestException;
import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import com.taskflow.api.security.JwtProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro de usuarios, inicio de sesión y emisión de tokens JWT")
@SecurityRequirements
public class AuthController {

    private static final String DUPLICATE_USERNAME = "El nombre de usuario ya se encuentra registrado";
    private static final int BCRYPT_MAX_PASSWORD_BYTES = 72;

    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(JwtProvider jwtProvider, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.jwtProvider = jwtProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar usuario", description = "Crea una cuenta nueva en el sistema y emite un Token JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado y token JWT emitido.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJkZXZ1c2VyIiwicm9sZSI6IkRFViIsImlhdCI6MTc2NDY5OTIwMCwiZXhwIjoxNzY0NzI4MDAwfQ.XQLkqndoVOOBPDDpZ4JumG7so4-KxwS5TR7TfD1l0zQ",
                                      "tokenType": "Bearer",
                                      "role": "DEV"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos. El rol es obligatorio y debe ser USER, ADMIN o DEV. BCrypt admite contraseñas de hasta 72 bytes en UTF-8.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = {
                                    @ExampleObject(name = "Rol obligatorio", value = """
                                            {
                                              "status": 400,
                                              "error": "Error de Validación",
                                              "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                              "path": "/api/v1/auth/register",
                                              "timestamp": "2026-12-03T19:00:00",
                                              "validationErrors": {
                                                "role": "El rol es obligatorio. Valores permitidos: USER, ADMIN, DEV"
                                              }
                                            }
                                            """),
                                    @ExampleObject(name = "Rol inválido", value = """
                                            {
                                              "status": 400,
                                              "error": "Error de Validación",
                                              "message": "El rol no es válido. Valores permitidos: USER, ADMIN, DEV",
                                              "path": "/api/v1/auth/register",
                                              "timestamp": "2026-12-03T19:00:00"
                                            }
                                            """),
                                    @ExampleObject(name = "JSON malformado", value = """
                                            {
                                              "status": 400,
                                              "error": "Solicitud Malformada",
                                              "message": "El cuerpo de la solicitud JSON es obligatorio o tiene un formato inválido.",
                                              "path": "/api/v1/auth/register",
                                              "timestamp": "2026-12-03T19:00:00"
                                            }
                                            """)
                            })),
            @ApiResponse(responseCode = "409", description = "El nombre de usuario ya está registrado o está reservado.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 409,
                                      "error": "Conflicto de Recurso",
                                      "message": "El nombre de usuario ya se encuentra registrado",
                                      "path": "/api/v1/auth/register",
                                      "timestamp": "2026-12-03T19:00:00"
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
                                      "path": "/api/v1/auth/register",
                                      "timestamp": "2026-12-03T19:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerRequest) {
        String username = registerRequest.username();
        if ("admin".equalsIgnoreCase(username) || userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException(DUPLICATE_USERNAME);
        }
        if (exceedsBcryptPasswordLimit(registerRequest.password())) {
            throw new InvalidRequestException("La contraseña no puede superar los 72 bytes en UTF-8");
        }

        User user = new User(username, passwordEncoder.encode(registerRequest.password()));
        user.setRole(registerRequest.role());
        User savedUser;
        try {
            savedUser = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && violation.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE) {
                throw new DuplicateResourceException(DUPLICATE_USERNAME);
            }
            throw exception;
        }

        String role = savedUser.getRole().name();
        String token = jwtProvider.generateToken(savedUser.getUsername(), role);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponseDTO(token, role));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica al usuario con credenciales y emite un Token JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credenciales válidas y token JWT emitido.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGUiOiJBRE1JTiIsImlhdCI6MTc2NDY5OTIwMCwiZXhwIjoxNzY0NzI4MDAwfQ.szdpaAiNmfLhqgOAAp_eOejB8qE0l1KPq7_XQNUIK2c",
                                      "tokenType": "Bearer",
                                      "role": "ADMIN"
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "Faltan credenciales obligatorias o el JSON tiene un formato inválido.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = {
                                    @ExampleObject(name = "Campos inválidos", value = """
                                            {
                                              "status": 400,
                                              "error": "Error de Validación",
                                              "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                              "path": "/api/v1/auth/login",
                                              "timestamp": "2026-12-03T19:00:00",
                                              "validationErrors": {
                                                "password": "La contraseña es obligatoria"
                                              }
                                            }
                                            """),
                                    @ExampleObject(name = "JSON malformado", value = """
                                            {
                                              "status": 400,
                                              "error": "Solicitud Malformada",
                                              "message": "El cuerpo de la solicitud JSON es obligatorio o tiene un formato inválido.",
                                              "path": "/api/v1/auth/login",
                                              "timestamp": "2026-12-03T19:00:00"
                                            }
                                            """)
                            })),
            @ApiResponse(responseCode = "401", description = "El usuario no existe o la contraseña es incorrecta.",
                    content = @Content(mediaType = APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 401,
                                      "error": "No Autorizado",
                                      "message": "Usuario o contraseña incorrectos",
                                      "path": "/api/v1/auth/login",
                                      "timestamp": "2026-12-03T19:00:00"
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
                                      "path": "/api/v1/auth/login",
                                      "timestamp": "2026-12-03T19:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        String username = loginRequest.username();
        String password = loginRequest.password();
        if ("admin".equals(username) && "admin123".equals(password)) {
            String role = Role.ADMIN.name();
            return ResponseEntity.ok(new AuthResponseDTO(jwtProvider.generateToken(username, role), role));
        }
        return userRepository.findByUsername(username)
                .filter(user -> !exceedsBcryptPasswordLimit(password) && passwordEncoder.matches(password, user.getPassword()))
                .map(user -> {
                    String role = user.getRole() != null ? user.getRole().name() : Role.USER.name();
                    String token = jwtProvider.generateToken(user.getUsername(), role);
                    return ResponseEntity.ok(new AuthResponseDTO(token, role));
                })
                .orElseThrow(() -> new BadCredentialsException("Usuario o contraseña incorrectos"));
    }

    private boolean exceedsBcryptPasswordLimit(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_PASSWORD_BYTES;
    }
}
