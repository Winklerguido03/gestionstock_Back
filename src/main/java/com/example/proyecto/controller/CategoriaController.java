package com.example.proyecto.controller;

import com.example.proyecto.model.Categoria;
import com.example.proyecto.repository.CategoriaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Categoria categoria) {
        if (categoria.getNombreCategoria() == null || categoria.getNombreCategoria().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "El nombre es obligatorio"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaRepository.save(categoria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Categoria datos) {
        if (datos.getNombreCategoria() == null || datos.getNombreCategoria().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "El nombre de la categoría es obligatorio"));
        }
        return categoriaRepository.findById(id)
                .map(cat -> {
                    cat.setNombreCategoria(datos.getNombreCategoria().trim());
                    return ResponseEntity.ok(categoriaRepository.save(cat));
                })
                .orElse(ResponseEntity.notFound().build());
    }

}


