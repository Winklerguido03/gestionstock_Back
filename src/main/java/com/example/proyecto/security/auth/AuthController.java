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
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

   private final AuthService authService;
   private final UsuarioRepository usuarioRepository;
   private final PasswordEncoder passwordEncoder;

    public AuthController(AuthService authService, UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @GetMapping("/empleados")
    public ResponseEntity<?> listarEmpleados(Authentication authentication) {
        if (!esAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Solo un administrador puede ver los empleados"));
        }

        var empleados = usuarioRepository.findAll().stream()
                .filter(u -> u.getRol() == Rol.EMPLEADO)
                .map(u -> Map.of(
                        "id", u.getId(),
                        "username", u.getUsername(),
                        "email", u.getEmail(),
                        "role", u.getRol().name()
                ))
                .toList();

        return ResponseEntity.ok(empleados);
    }

    @PostMapping("/empleados")
    public ResponseEntity<?> registrarEmpleado(@RequestBody EmpleadoRequestDTO dto, Authentication authentication) {
        // 1. Verificar que quien hace la petición sea ADMIN
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR") || a.getAuthority().equals("ADMINISTRADOR"));
        if (!esAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Solo un administrador puede registrar empleados"));
        }

        // 2. Validar datos básicos
        if (dto.username() == null || dto.username().isBlank()
                || dto.email() == null || dto.email().isBlank()
                || dto.password() == null || dto.password().length() < 4) {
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
        nuevoEmpleado.setEmail(dto.email().trim());
        nuevoEmpleado.setPassword(passwordEncoder.encode(dto.password()));
        nuevoEmpleado.setRol(Rol.EMPLEADO);

        usuarioRepository.save(nuevoEmpleado);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Empleado registrado correctamente"));
    }

    @PutMapping("/empleados/{id}")
    public ResponseEntity<?> actualizarEmpleado(
            @PathVariable Long id,
            @RequestBody EmpleadoRequestDTO dto,
            Authentication authentication) {

        if (!esAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Solo un administrador puede editar empleados"));
        }

        return usuarioRepository.findById(id).map(emp -> {
            if (dto.username() == null || dto.username().isBlank() || dto.email() == null || dto.email().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Nombre y email son obligatorios"));
            }

            emp.setUsername(dto.username().trim());
            emp.setEmail(dto.email().trim());

            if (dto.password() != null && !dto.password().isBlank()) {
                if (dto.password().length() < 4) {
                    return ResponseEntity.badRequest().body(Map.of("message", "La contraseña debe tener al menos 4 caracteres"));
                }
                emp.setPassword(passwordEncoder.encode(dto.password()));
            }

            usuarioRepository.save(emp);
            return ResponseEntity.ok(Map.of("message", "Empleado actualizado correctamente"));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/empleados/{id}")
    public ResponseEntity<?> eliminarEmpleado(@PathVariable Long id, Authentication authentication) {
        if (!esAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Solo un administrador puede eliminar empleados"));
        }

        return usuarioRepository.findById(id).map(emp -> {
            if (emp.getRol() != Rol.EMPLEADO) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "No se puede eliminar una cuenta de administrador"));
            }
            try {
                usuarioRepository.delete(emp);
                return ResponseEntity.ok(Map.of("message", "Empleado eliminado correctamente"));
            } catch (Exception e) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "No se puede eliminar el empleado porque tiene movimientos registrados en el historial."));
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    private boolean esAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().toUpperCase().contains("ADMIN"));
    }
}

