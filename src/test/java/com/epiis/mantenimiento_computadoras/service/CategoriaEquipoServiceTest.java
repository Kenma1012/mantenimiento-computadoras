package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.CategoriaEquipo;
import com.epiis.mantenimiento_computadoras.repository.CategoriaEquipoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaEquipoServiceTest {

    @Mock
    private CategoriaEquipoRepository categoriaRepository;

    @InjectMocks
    private CategoriaEquipoService categoriaService;

    @Test
    void listarTodos_DebeRetornarCategorias() {
        List<CategoriaEquipo> categorias =
                List.of(new CategoriaEquipo(), new CategoriaEquipo());

        when(categoriaRepository.findAll()).thenReturn(categorias);

        List<CategoriaEquipo> resultado = categoriaService.listarTodos();

        assertEquals(2, resultado.size());
        verify(categoriaRepository).findAll();
    }

    @Test
    void buscarPorId_CuandoExiste_DebeRetornarCategoria() {
        CategoriaEquipo categoria = new CategoriaEquipo();

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        CategoriaEquipo resultado = categoriaService.buscarPorId(1L);

        assertSame(categoria, resultado);
    }

    @Test
    void buscarPorId_CuandoNoExiste_DebeLanzarExcepcion() {
        when(categoriaRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> categoriaService.buscarPorId(99L)
        );

        assertEquals("Categoría no encontrada", excepcion.getMessage());
    }

    @Test
    void guardar_DebeRetornarCategoriaGuardada() {
        CategoriaEquipo categoria = new CategoriaEquipo();

        when(categoriaRepository.save(categoria)).thenReturn(categoria);

        CategoriaEquipo resultado = categoriaService.guardar(categoria);

        assertSame(categoria, resultado);
        verify(categoriaRepository).save(categoria);
    }

    @Test
    void eliminar_CuandoExiste_DebeEliminarCategoria() {
        CategoriaEquipo categoria = new CategoriaEquipo();

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        categoriaService.eliminar(1L);

        verify(categoriaRepository).delete(categoria);
    }

    @Test
    void eliminar_CuandoNoExiste_DebeLanzarExcepcion() {
        when(categoriaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> categoriaService.eliminar(99L)
        );

        verify(categoriaRepository, never()).delete(any());
    }
}
