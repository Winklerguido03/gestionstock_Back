package com.example.proyecto.controller;

import com.example.proyecto.dto.MovimientoRequestDTO;
import com.example.proyecto.dto.MovimientoResponseDTO;
import com.example.proyecto.service.impl.MovimientoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientoControllerTest {

    @Mock private MovimientoServiceImpl movimientoService;

    @InjectMocks private MovimientoController movimientoController;

    @Test
    void registrar_MovimientoValido_DevuelveOk() {
        var dto = new MovimientoRequestDTO(1L, "INGRESO", 10);

        var res = movimientoController.registrar(dto);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        verify(movimientoService).registrarMovimiento(dto);
    }

    @Test
    void registrar_ErrorValidacion_DevuelveBadRequest() {
        var dto = new MovimientoRequestDTO(1L, "EGRESO", 100);
        doThrow(new IllegalArgumentException("Stock insuficiente")).when(movimientoService).registrarMovimiento(dto);

        var res = movimientoController.registrar(dto);

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
    }

    @Test
    void obtenerHistorial_DevuelveLista() {
        var item = new MovimientoResponseDTO(1L, LocalDate.now(), "INGRESO", "Alfajor", 10, "Admin");
        when(movimientoService.listarHistorial()).thenReturn(List.of(item));

        var res = movimientoController.obtenerHistorial();

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, res.getBody().size());
    }
}
