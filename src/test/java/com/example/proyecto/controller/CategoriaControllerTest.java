package com.example.proyecto.controller;

import com.example.proyecto.model.Categoria;
import com.example.proyecto.repository.CategoriaRepository;
import com.example.proyecto.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock private ProductoRepository productoRepository;

    @InjectMocks
    private CategoriaController categoriaController;

    @Test
    void listar_DevuelveCategorias() {
        Categoria cat = new Categoria();
        cat.setNombreCategoria("Golosinas");
        when(categoriaRepository.findAll()).thenReturn(List.of(cat));

        var lista = categoriaController.listar();

        assertEquals(1, lista.size());
    }

    @Test
    void crear_ValidaYGuarda() {
        Categoria cat = new Categoria();
        cat.setNombreCategoria("Golosinas");
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(cat);

        var res = categoriaController.crear(cat);

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
    }

    @Test
    void eliminar_ConProductosAsociados_DevuelveBadRequest() {
        when(categoriaRepository.existsById(1L)).thenReturn(true);
        when(productoRepository.existsByCategoriaIdCategoria(1)).thenReturn(true);

        var res = categoriaController.eliminar(1L);

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        verify(categoriaRepository, never()).deleteById(any());
    }

    @Test
    void eliminar_SinProductos_EliminaCorrectamente() {
        when(categoriaRepository.existsById(1L)).thenReturn(true);
        when(productoRepository.existsByCategoriaIdCategoria(1)).thenReturn(false);

        var res = categoriaController.eliminar(1L);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        verify(categoriaRepository).deleteById(1L);
    }

}