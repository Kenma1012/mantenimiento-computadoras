package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.entity.Rol;
import com.epiis.mantenimiento_computadoras.entity.Usuario;
import com.epiis.mantenimiento_computadoras.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {
    @Mock UsuarioService usuarioService;
    @InjectMocks UsuarioController controller;

    private Usuario usuario(Long id) {
        Rol rol = new Rol(); rol.setIdRol(1L); rol.setNombre("ADMIN");
        Usuario u = new Usuario(); u.setIdUsuario(id); u.setRol(rol);
        u.setNombres("Ana"); u.setApellidos("Pérez"); u.setCorreo("ana@test.com");
        u.setActivo(true); u.setFechaCreacion(LocalDateTime.of(2026, 1, 1, 10, 0));
        u.setFechaActualizacion(LocalDateTime.of(2026, 1, 2, 10, 0));
        return u;
    }

    @Test void listarTodos_retornaUsuarios() {
        when(usuarioService.listarTodos()).thenReturn(List.of(usuario(1L), usuario(2L)));
        var r = controller.listarTodos();
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(2, r.getBody().size());
        assertEquals("ADMIN", r.getBody().get(0).nombreRol());
        verify(usuarioService).listarTodos();
    }

    @Test void listarTodos_listaVacia() {
        when(usuarioService.listarTodos()).thenReturn(List.of());
        assertTrue(controller.listarTodos().getBody().isEmpty());
    }

    @Test void buscarPorId_retornaUsuario() {
        when(usuarioService.buscarPorId(1L)).thenReturn(usuario(1L));
        var r = controller.buscarPorId(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(1L, r.getBody().idUsuario());
        assertEquals("ana@test.com", r.getBody().correo());
        assertTrue(r.getBody().activo());
        verify(usuarioService).buscarPorId(1L);
    }
}
