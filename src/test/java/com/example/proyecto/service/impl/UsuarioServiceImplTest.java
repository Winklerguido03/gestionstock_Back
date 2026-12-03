package com.example.proyecto.service.impl;

import com.example.proyecto.model.Usuario;
import com.example.proyecto.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void loadUserByUsername_EncuentraPorEmail() {
        Usuario user = new Usuario();
        user.setEmail("admin@mail.com");
        user.setUsername("Admin");

        when(usuarioRepository.findByEmail("admin@mail.com")).thenReturn(Optional.of(user));

        var resultado = usuarioService.loadUserByUsername("admin@mail.com");

        assertEquals("Admin", resultado.getUsername());
    }

    @Test
    void loadUserByUsername_NoExiste_LanzaError() {
        when(usuarioRepository.findByEmail("no@mail.com")).thenReturn(Optional.empty());
        when(usuarioRepository.findByUsername("no@mail.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () ->
                usuarioService.loadUserByUsername("no@mail.com")
        );
    }

    @Test
    void buscarPorIdentificador_DevuelveUsuario() {
        Usuario user = new Usuario();
        user.setEmail("empleado@mail.com");

        when(usuarioRepository.findByEmail("empleado@mail.com")).thenReturn(Optional.of(user));

        var resultado = usuarioService.buscarPorIdentificador("empleado@mail.com");

        assertTrue(resultado.isPresent());
    }

}