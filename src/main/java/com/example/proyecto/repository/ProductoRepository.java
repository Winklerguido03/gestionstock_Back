package com.example.proyecto.repository;

import com.example.proyecto.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto,Long> {

    boolean existsByCategoriaIdCategoria(Long idCategoria);

    boolean existsByProveedorIdProveedor(Long idProveedor);

}
