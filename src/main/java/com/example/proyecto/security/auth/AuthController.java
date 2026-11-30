package com.example.proyecto.security.auth;

import com.example.proyecto.dto.EmpleadoRequestDTO;
import com.example.proyecto.enums.Rol;
import com.example.proyecto.model.Usuario;
import com.example.proyecto.repository.UsuarioRepository;
import com.example.proyecto.security.dto.AuthRequest;
import com.example.proyecto.security.dto.AuthResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

   private final AuthService authService;
   private final UsuarioRepository usuarioRepository;
   private final Authentication authentication;
   private final PasswordEncoder passwordEncoder;


    public AuthController(AuthService authService, UsuarioRepository usuarioRepository, Authentication authentication, Usuario usuario, PasswordEncoder passwordEncoder) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
        this.authentication = authentication;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @PostMapping("/empleados")
    public ResponseEntity<?> registrarEmpleado(@RequestBody EmpleadoRequestDTO dto, Authentication authentication) {
        // 1. Verificar que quien hace la petición sea ADMIN
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
        if (!esAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Solo un administrador puede registrar empleados"));
        }

        // 2. Validar datos básicos
        if (dto.username() == null || dto.username().isBlank() || dto.password() == null || dto.password().length() < 4) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Usuario obligatorio y contraseña de al menos 4 caracteres"));
        }

        if (usuarioRepository.findByUsername(dto.username().trim()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Ese nombre de usuario ya existe"));
        }

        // 3. Crear usuario con rol EMPLEADO y contraseña encriptada
        Usuario nuevoEmpleado = new Usuario();
        nuevoEmpleado.setUsername(dto.username().trim());
        nuevoEmpleado.setPassword(passwordEncoder.encode(dto.password()));
        nuevoEmpleado.setRol(Rol.EMPLEADO); // Ajusta al nombre de tu Enum (ej: Rol.EMPLEADO)

        usuarioRepository.save(nuevoEmpleado);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Empleado registrado correctamente"));
    }
}
