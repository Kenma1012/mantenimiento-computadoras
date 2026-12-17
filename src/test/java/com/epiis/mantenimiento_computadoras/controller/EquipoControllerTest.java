package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.dto.request.EquipoRequestDTO;
import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.service.ClienteService;
import com.epiis.mantenimiento_computadoras.service.EquipoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipoControllerTest {
    @Mock EquipoService equipoService;
    @Mock ClienteService clienteService;
    @Mock Authentication authentication;
    @InjectMocks EquipoController controller;

    private Equipo crearEquipo(Long id) {
        Usuario usuario = new Usuario(); usuario.setNombres("Ana"); usuario.setApellidos("Perez");
        Cliente cliente = new Cliente(); cliente.setIdCliente(1L); cliente.setUsuario(usuario);
        CategoriaEquipo categoria = new CategoriaEquipo(); categoria.setIdCategoria(2L); categoria.setNombre("LAPTOP");
        Equipo equipo = new Equipo(); equipo.setIdEquipo(id); equipo.setCliente(cliente); equipo.setCategoria(categoria);
        equipo.setMarca("Lenovo"); equipo.setModelo("ThinkPad"); equipo.setNumeroSerie("SN-001");
        return equipo;
    }

    @Test void listarTodos_retornaEquipos() {
        when(equipoService.listarTodos()).thenReturn(List.of(crearEquipo(1L)));
        ResponseEntity<?> r = controller.listarTodos();
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals(1, ((List<?>)r.getBody()).size());
        verify(equipoService).listarTodos();
    }
    @Test void buscarPorId_retornaEquipo() {
        when(equipoService.buscarPorId(1L)).thenReturn(crearEquipo(1L));
        var r = controller.buscarPorId(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals("Lenovo", r.getBody().marca());
    }
    @Test void listarPorCliente_retornaEquipos() {
        when(equipoService.listarPorCliente(1L)).thenReturn(List.of(crearEquipo(1L)));
        var r = controller.listarPorCliente(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals(1, r.getBody().size());
    }
    @Test void listarMisEquipos_usaCorreoAutenticado() {
        when(authentication.getName()).thenReturn("ana@test.com");
        Cliente c = new Cliente(); c.setIdCliente(1L);
        when(clienteService.buscarPorCorreoUsuario("ana@test.com")).thenReturn(c);
        when(equipoService.listarPorCliente(1L)).thenReturn(List.of(crearEquipo(1L)));
        var r = controller.listarMisEquipos(authentication);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals(1, r.getBody().size());
        verify(clienteService).buscarPorCorreoUsuario("ana@test.com");
    }

    @Test
    void registrar_creaEquipo() {
    EquipoRequestDTO dto = new EquipoRequestDTO(
            1L, 2L, "HP", "Pavilion", "HP-22"
    );

    when(equipoService.guardar(any(Equipo.class)))
            .thenAnswer(inv -> {
                Equipo equipo = inv.getArgument(0);

                Usuario usuario = new Usuario();
                usuario.setNombres("Ana");
                usuario.setApellidos("Perez");

                Cliente cliente = new Cliente();
                cliente.setIdCliente(1L);
                cliente.setUsuario(usuario);

                CategoriaEquipo categoria = new CategoriaEquipo();
                categoria.setIdCategoria(2L);
                categoria.setNombre("LAPTOP");

                equipo.setIdEquipo(5L);
                equipo.setCliente(cliente);
                equipo.setCategoria(categoria);

                return equipo;
            });

    var respuesta = controller.registrar(dto);

    assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
    assertEquals("HP", respuesta.getBody().marca());
    assertEquals("Pavilion", respuesta.getBody().modelo());

    verify(equipoService).guardar(any(Equipo.class));
}

    @Test void eliminar_retornaNoContent() {
        doNothing().when(equipoService).eliminar(4L);
        var r = controller.eliminar(4L);
        assertEquals(HttpStatus.NO_CONTENT, r.getStatusCode()); verify(equipoService).eliminar(4L);
    }
}
