package com.example.proyecto.controller;

import com.example.proyecto.dto.ProductoRequestDTO;
import com.example.proyecto.dto.ProductoResponseDTO;
import com.example.proyecto.service.impl.ProductoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock private ProductoServiceImpl productoService;

    @InjectMocks private ProductoController productoController;

    private final ProductoResponseDTO productoResp = new ProductoResponseDTO(
            1L, "Alfajor Chocolate", BigDecimal.valueOf(500), BigDecimal.valueOf(800), 20, 1L, "Golosinas", 1L, "Dulce Norte"
    );

    @Test
    void listarProductos_DevuelveLista() {
        when(productoService.listarTodos()).thenReturn(List.of(productoResp));

        var res = productoController.listarProductos();

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, res.getBody().size());
    }

    @Test
    void crear_Valido_DevuelveCreated() {
        var req = new ProductoRequestDTO("Alfajor Chocolate", BigDecimal.valueOf(500), BigDecimal.valueOf(800), 20, 1L, 1L);
        when(productoService.crearProducto(req)).thenReturn(productoResp);

        var res = productoController.crear(req);

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
    }

    @Test
    void crear_ErrorValidacion_DevuelveBadRequest() {
        var req = new ProductoRequestDTO("", BigDecimal.TEN, BigDecimal.TEN, 5, 1L, 1L);
        when(productoService.crearProducto(req)).thenThrow(new IllegalArgumentException("Nombre obligatorio"));

        var res = productoController.crear(req);

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
    }

    @Test
    void actualizar_Valido_DevuelveOk() {
        var req = new ProductoRequestDTO("Caramelos", BigDecimal.valueOf(300), BigDecimal.valueOf(600), 50, 1L, 1L);
        when(productoService.actualizarProducto(1L, req)).thenReturn(productoResp);

        var res = productoController.actualizar(1L, req);

        assertEquals(HttpStatus.OK, res.getStatusCode());
    }
}
