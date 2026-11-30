package com.example.proyecto.dto;

import java.time.LocalDate;

public record MovimientoResponseDTO(
        Long idMovimiento,
        LocalDate fecha,
        String tipo,
        String nombreProducto,
        Integer cantidad,
        String nombreUsuario
) {
}
