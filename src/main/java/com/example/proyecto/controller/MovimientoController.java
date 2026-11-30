package com.example.proyecto.controller;

import com.example.proyecto.dto.MovimientoRequestDTO;
import com.example.proyecto.dto.MovimientoResponseDTO;
import com.example.proyecto.model.Movimiento;
import com.example.proyecto.service.impl.MovimientoServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/movimientos")
public class MovimientoController {

    private final MovimientoServiceImpl movimientoService;

    public MovimientoController(MovimientoServiceImpl movimientoService) {
        this.movimientoService = movimientoService;
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody MovimientoRequestDTO dto) {
        try {
            movimientoService.registrarMovimiento(dto);
            return ResponseEntity.ok(Map.of("message", "Movimiento registrado correctamente"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<MovimientoResponseDTO>> obtenerHistorial() {
        return ResponseEntity.ok(movimientoService.listarHistorial());
    }

}
