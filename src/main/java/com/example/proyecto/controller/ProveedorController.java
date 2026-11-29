package com.example.proyecto.controller;

import com.example.proyecto.model.Proveedor;
import com.example.proyecto.repository.ProveedorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/proveedores")
public class ProveedorController {

    private final ProveedorRepository proveedorRepository;

    public ProveedorController(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    @GetMapping
    public List<Proveedor> listar() {
        return proveedorRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Proveedor proveedor) {
        if (proveedor.getNombreProveedor() == null || proveedor.getNombreProveedor().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "El nombre es obligatorio"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorRepository.save(proveedor));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Proveedor datos) {
        if (datos.getNombreProveedor() == null || datos.getNombreProveedor().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "El nombre del proveedor es obligatorio"));
        }
        return proveedorRepository.findById(id)
                .map(prov -> {
                    prov.setNombreProveedor(datos.getNombreProveedor().trim());
                    prov.setTelefono(datos.getTelefono());
                    prov.setEmail(datos.getEmail());
                    prov.setDireccion(datos.getDireccion());
                    return ResponseEntity.ok(proveedorRepository.save(prov));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
