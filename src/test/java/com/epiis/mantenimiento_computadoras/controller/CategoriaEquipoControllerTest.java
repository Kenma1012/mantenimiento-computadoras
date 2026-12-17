package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.dto.request.CategoriaEquipoRequestDTO;
import com.epiis.mantenimiento_computadoras.entity.CategoriaEquipo;
import com.epiis.mantenimiento_computadoras.service.CategoriaEquipoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaEquipoControllerTest {
    @Mock CategoriaEquipoService categoriaService;
    @InjectMocks CategoriaEquipoController controller;

    private CategoriaEquipo categoria(Long id, String nombre) {
        CategoriaEquipo c = new CategoriaEquipo();
        c.setIdCategoria(id); c.setNombre(nombre); c.setDescripcion("Descripción " + nombre);
        return c;
    }

    @Test void listarTodos_retornaLista() {
        when(categoriaService.listarTodos()).thenReturn(List.of(categoria(1L, "Laptop"), categoria(2L, "Desktop")));
        var r = controller.listarTodos();
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(2, r.getBody().size());
        assertEquals("Laptop", r.getBody().get(0).nombre());
        verify(categoriaService).listarTodos();
    }

    @Test void listarTodos_listaVacia() {
        when(categoriaService.listarTodos()).thenReturn(List.of());
        var r = controller.listarTodos();
        assertTrue(r.getBody().isEmpty());
    }

    @Test void buscarPorId_retornaCategoria() {
        when(categoriaService.buscarPorId(1L)).thenReturn(categoria(1L, "Laptop"));
        var r = controller.buscarPorId(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals("Laptop", r.getBody().nombre());
        assertEquals(1L, r.getBody().idCategoria());
    }

    @Test void registrar_retornaCreated() {
        var dto = new CategoriaEquipoRequestDTO("Impresora", "Equipos de impresión");
        when(categoriaService.guardar(any(CategoriaEquipo.class))).thenAnswer(inv -> {
            CategoriaEquipo c = inv.getArgument(0); c.setIdCategoria(3L); return c;
        });
        var r = controller.registrar(dto);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        assertEquals("Impresora", r.getBody().nombre());
        verify(categoriaService).guardar(any(CategoriaEquipo.class));
    }

    @Test void eliminar_retornaNoContent() {
        doNothing().when(categoriaService).eliminar(1L);
        ResponseEntity<Void> r = controller.eliminar(1L);
        assertEquals(HttpStatus.NO_CONTENT, r.getStatusCode());
        assertNull(r.getBody());
        verify(categoriaService).eliminar(1L);
    }
}
