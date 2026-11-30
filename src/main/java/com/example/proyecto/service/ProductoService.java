package com.example.proyecto.service;

import com.example.proyecto.dto.ProductoRequestDTO;
import com.example.proyecto.dto.ProductoResponseDTO;

public interface ProductoService {

    ProductoResponseDTO actualizarProducto(Long id, ProductoRequestDTO dto);

}
