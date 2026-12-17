package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.dto.request.TecnicoCrearRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.request.TecnicoRequestDTO;
import com.epiis.mantenimiento_computadoras.entity.Tecnico;
import com.epiis.mantenimiento_computadoras.entity.Usuario;
import com.epiis.mantenimiento_computadoras.service.TecnicoService;
import com.epiis.mantenimiento_computadoras.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TecnicoControllerTest {
    @Mock TecnicoService tecnicoService;
    @Mock UsuarioService usuarioService;
    @InjectMocks TecnicoController controller;

    private Tecnico tecnico(Long id) {
        Usuario u = new Usuario(); u.setIdUsuario(20L); u.setNombres("Carlos");
        u.setApellidos("Ramos"); u.setCorreo("carlos@test.com");
        Tecnico t = new Tecnico(); t.setIdTecnico(id); t.setUsuario(u); t.setEspecialidad("Hardware");
        return t;
    }

    @Test void listarTodos_retornaTecnicos() {
        when(tecnicoService.listarTodos()).thenReturn(List.of(tecnico(1L), tecnico(2L)));
        var r = controller.listarTodos();
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(2, r.getBody().size());
        assertEquals("Hardware", r.getBody().get(0).especialidad());
        verify(tecnicoService).listarTodos();
    }

    @Test void listarTodos_listaVacia() {
        when(tecnicoService.listarTodos()).thenReturn(List.of());
        assertTrue(controller.listarTodos().getBody().isEmpty());
    }

    @Test void buscarPorId_retornaTecnico() {
        when(tecnicoService.buscarPorId(1L)).thenReturn(tecnico(1L));
        var r = controller.buscarPorId(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals("Carlos", r.getBody().nombres());
        assertEquals("carlos@test.com", r.getBody().correo());
    }

    @Test void registrar_retornaCreated() {
        when(usuarioService.buscarPorId(20L)).thenReturn(tecnico(1L).getUsuario());
        when(tecnicoService.guardar(any(Tecnico.class))).thenAnswer(inv -> {
            Tecnico t = inv.getArgument(0); t.setIdTecnico(4L); return t;
        });
        var r = controller.registrar(new TecnicoRequestDTO(20L, "Hardware"));
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        assertEquals(4L, r.getBody().idTecnico());
        verify(tecnicoService).guardar(any(Tecnico.class));
    }

    @Test void registrarConUsuario_retornaCreated() {
        var dto = new TecnicoCrearRequestDTO("Carlos", "Ramos", "carlos@test.com", "clave123", "Hardware");
        when(tecnicoService.crearConUsuario(dto)).thenReturn(tecnico(7L));
        var r = controller.registrarConUsuario(dto);
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        assertEquals(7L, r.getBody().idTecnico());
        verify(tecnicoService).crearConUsuario(dto);
    }

    @Test void eliminar_retornaNoContent() {
        doNothing().when(tecnicoService).eliminar(1L);
        var r = controller.eliminar(1L);
        assertEquals(HttpStatus.NO_CONTENT, r.getStatusCode());
        verify(tecnicoService).eliminar(1L);
    }
}
