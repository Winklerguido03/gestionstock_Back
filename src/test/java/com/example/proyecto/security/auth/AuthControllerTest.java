package com.example.proyecto.security.auth;

import com.example.proyecto.dto.EmpleadoRequestDTO;
import com.example.proyecto.enums.Rol;
import com.example.proyecto.model.Usuario;
import com.example.proyecto.repository.UsuarioRepository;
import com.example.proyecto.security.dto.AuthRequest;
import com.example.proyecto.security.dto.AuthResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthController authController;

    private Authentication authAdmin() {
        return new UsernamePasswordAuthenticationToken(
                "admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR"))
        );
    }

    private Authentication authEmpleado() {
        return new UsernamePasswordAuthenticationToken(
                "emp", null, List.of(new SimpleGrantedAuthority("ROLE_EMPLEADO"))
        );
    }

    @Test
    void login_DevuelveOk() {
        var req = new AuthRequest("admin@mail.com", "1234");
        when(authService.authenticate(req)).thenReturn(new AuthResponse("token-ok"));

        var res = authController.login(req);

        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void listarEmpleados_ComoAdmin_DevuelveLista() {
        Usuario empleado = new Usuario();
        empleado.setId(2L);
        empleado.setUsername("Juan");
        empleado.setEmail("juan@mail.com");
        empleado.setRol(Rol.EMPLEADO);

        when(usuarioRepository.findAll()).thenReturn(List.of(empleado));

        var res = authController.listarEmpleados(authAdmin());

        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void listarEmpleados_SinPermiso_DevuelveForbidden() {
        var res = authController.listarEmpleados(authEmpleado());

        assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
    }

    @Test
    void registrarEmpleado_ComoAdmin_CreaEmpleado() {
        var dto = new EmpleadoRequestDTO("Juan", "juan@mail.com", "1234");
        when(usuarioRepository.findByUsername("Juan")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("1234")).thenReturn("hash");

        var res = authController.registrarEmpleado(dto, authAdmin());

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void actualizarEmpleado_ComoAdmin_ActualizaDatos() {
        Usuario emp = new Usuario();
        emp.setId(2L);
        emp.setRol(Rol.EMPLEADO);
        var dto = new EmpleadoRequestDTO("Juan Perez", "juanp@mail.com", "5678");

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(emp));
        when(passwordEncoder.encode("5678")).thenReturn("nuevo-hash");

        var res = authController.actualizarEmpleado(2L, dto, authAdmin());

        assertEquals(HttpStatus.OK, res.getStatusCode());
        verify(usuarioRepository).save(emp);
    }

    @Test
    void eliminarEmpleado_ComoAdmin_EliminaCorrectamente() {
        Usuario emp = new Usuario();
        emp.setId(2L);
        emp.setRol(Rol.EMPLEADO);

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(emp));

        var res = authController.eliminarEmpleado(2L, authAdmin());

        assertEquals(HttpStatus.OK, res.getStatusCode());
        verify(usuarioRepository).delete(emp);
    }

}