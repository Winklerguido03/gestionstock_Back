package com.example.proyecto.controller;

import com.example.proyecto.model.Proveedor;
import com.example.proyecto.repository.ProductoRepository;
import com.example.proyecto.repository.ProveedorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProveedorControllerTest {

    @Mock private ProveedorRepository proveedorRepository;
    @Mock private ProductoRepository productoRepository;

    @InjectMocks private ProveedorController proveedorController;

    @Test
    void listar_DevuelveProveedores() {
        Proveedor prov = new Proveedor();
        prov.setNombreProveedor("Dulce Norte");
        when(proveedorRepository.findAll()).thenReturn(List.of(prov));

        var lista = proveedorController.listar();

        assertEquals(1, lista.size());
    }

    @Test
    void crear_Valido_DevuelveCreated() {
        Proveedor prov = new Proveedor();
        prov.setNombreProveedor("Dulce Norte");
        when(proveedorRepository.save(any(Proveedor.class))).thenReturn(prov);

        var res = proveedorController.crear(prov);

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
    }

    @Test
    void actualizar_Valido_DevuelveOk() {
        Proveedor existente = new Proveedor();
        Proveedor datos = new Proveedor();
        datos.setNombreProveedor("Dulce Sur");

        when(proveedorRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(proveedorRepository.save(any(Proveedor.class))).thenReturn(existente);

        var res = proveedorController.actualizar(1L, datos);

        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void eliminar_ConProductos_DevuelveBadRequest() {
        when(proveedorRepository.existsById(1L)).thenReturn(true);
        when(productoRepository.existsByProveedorIdProveedor(1)).thenReturn(true);

        var res = proveedorController.eliminar(1L);

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        verify(proveedorRepository, never()).deleteById(any());
    }

    @Test
    void eliminar_SinProductos_EliminaCorrectamente() {
        when(proveedorRepository.existsById(1L)).thenReturn(true);
        when(productoRepository.existsByProveedorIdProveedor(1)).thenReturn(false);

        var res = proveedorController.eliminar(1L);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        verify(proveedorRepository).deleteById(1L);
    }
}
