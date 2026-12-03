package com.example.proyecto.service.impl;

import com.example.proyecto.dto.MovimientoRequestDTO;
import com.example.proyecto.enums.Tipo;
import com.example.proyecto.model.*;
import com.example.proyecto.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceImplTest {

    @Mock private MovimientoStockRepository movimientoRepository;
    @Mock private DetalleMovimientoRepository detalleMovimientoRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private UsuarioRepository usuarioRepository;

    @InjectMocks private MovimientoServiceImpl movimientoService;

    private Producto producto;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setIdProducto(1L);
        producto.setNombreProducto("Coca Cola 2L");
        producto.setStock(50);

        usuario = new Usuario();
        usuario.setUsername("Admin");
        usuario.setEmail("admin@mail.com");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin@mail.com", null, List.of())
        );
    }

    @Test
    void ingresoSumaStock() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findByEmail("admin@mail.com")).thenReturn(Optional.of(usuario));

        movimientoService.registrarMovimiento(new MovimientoRequestDTO(1L, "INGRESO", 10));

        assertEquals(60, producto.getStock());
        verify(productoRepository).save(producto);
    }

    @Test
    void egresoRestaStock() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findByEmail("admin@mail.com")).thenReturn(Optional.of(usuario));

        movimientoService.registrarMovimiento(new MovimientoRequestDTO(1L, "EGRESO", 20));

        assertEquals(30, producto.getStock());
        verify(productoRepository).save(producto);
    }

    @Test
    void egresoSinStockLanzaError() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findByEmail("admin@mail.com")).thenReturn(Optional.of(usuario));

        assertThrows(IllegalArgumentException.class, () ->
                movimientoService.registrarMovimiento(new MovimientoRequestDTO(1L, "EGRESO", 100))
        );
    }

    @Test
    void listarHistorialDevuelveMovimientos() {
        Movimiento mov = new Movimiento();
        mov.setIdMovimiento(1L);
        mov.setFecha(LocalDate.now());
        mov.setTipo(Tipo.INGRESO);
        mov.setUsuario(usuario);

        DetalleMovimiento det = new DetalleMovimiento();
        det.setMovimiento(mov);
        det.setProducto(producto);
        det.setCantidad(10);

        when(detalleMovimientoRepository.findAll()).thenReturn(List.of(det));

        var lista = movimientoService.listarHistorial();

        assertEquals(1, lista.size());
        assertEquals("Coca Cola 2L", lista.get(0).nombreProducto());
    }
}
