package com.example.proyecto.service.impl;

import com.example.proyecto.dto.ProductoRequestDTO;
import com.example.proyecto.model.Categoria;
import com.example.proyecto.model.Producto;
import com.example.proyecto.model.Proveedor;
import com.example.proyecto.repository.CategoriaRepository;
import com.example.proyecto.repository.ProductoRepository;
import com.example.proyecto.repository.ProveedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

        @Mock private ProductoRepository productoRepository;
        @Mock private ProveedorRepository proveedorRepository;
        @Mock private CategoriaRepository categoriaRepository;

        @InjectMocks private ProductoServiceImpl productoService;

        private Categoria categoria;
        private Proveedor proveedor;
        private Producto producto;

        @BeforeEach
        void setUp() {
            categoria = new Categoria();
            categoria.setIdCategoria(1L);
            categoria.setNombreCategoria("Golosinas");

            proveedor = new Proveedor();
            proveedor.setIdProveedor(1L);
            proveedor.setNombreProveedor("Dulce Norte");

            producto = new Producto();
            producto.setIdProducto(1L);
            producto.setNombreProducto("Alfajor Chocolate");
            producto.setPrecioCompra(BigDecimal.valueOf(500));
            producto.setPrecioVenta(BigDecimal.valueOf(800));
            producto.setStock(20);
            producto.setCategoria(categoria);
            producto.setProveedor(proveedor);
        }

        @Test
        void listarTodos() {
            when(productoRepository.findAll()).thenReturn(List.of(producto));

            var lista = productoService.listarTodos();

            assertEquals(1, lista.size());
            assertEquals("Alfajor Chocolate", lista.get(0).nombreProducto());
        }

        @Test
        void crearProducto() {
            var dto = new ProductoRequestDTO("Alfajor Chocolate", BigDecimal.valueOf(500), BigDecimal.valueOf(800), 20, 1L, 1L);
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
            when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedor));
            when(productoRepository.save(any(Producto.class))).thenReturn(producto);

            var resultado = productoService.crearProducto(dto);

            assertEquals("Alfajor Chocolate", resultado.nombreProducto());
            verify(productoRepository).save(any(Producto.class));
        }

        @Test
        void actualizarProducto() {
            var dto = new ProductoRequestDTO("Caramelos", BigDecimal.valueOf(300), BigDecimal.valueOf(600), 50, 1L, 1L);
            when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
            when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedor));
            when(productoRepository.save(any(Producto.class))).thenReturn(producto);

            var resultado = productoService.actualizarProducto(1L, dto);

            assertEquals("Caramelos", resultado.nombreProducto());
            assertEquals(50, resultado.stock());
        }
    }
