package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.dto.request.RegistroMantenimientoRequestDTO;
import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.service.RegistroMantenimientoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistroMantenimientoControllerTest {
    @Mock RegistroMantenimientoService registroService;
    @Mock Authentication authentication;
    @InjectMocks RegistroMantenimientoController controller;

    private RegistroMantenimiento crearRegistro(Long id) {
        SolicitudMantenimiento solicitud = new SolicitudMantenimiento(); solicitud.setIdSolicitud(10L);
        Usuario usuario = new Usuario(); usuario.setNombres("Luis"); usuario.setApellidos("Rojas");
        Tecnico tecnico = new Tecnico(); tecnico.setIdTecnico(3L); tecnico.setUsuario(usuario);
        RegistroMantenimiento r = new RegistroMantenimiento(); r.setIdRegistro(id); r.setSolicitud(solicitud); r.setTecnico(tecnico);
        r.setDiagnostico("Falla de disco"); r.setTrabajoRealizado("Cambio de disco"); r.setRecomendaciones("Realizar respaldos");
        return r;
    }
    @Test void listarTodos_retornaRegistros() {
        when(registroService.listarTodos()).thenReturn(List.of(crearRegistro(1L)));
        var r = controller.listarTodos();
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals(1, r.getBody().size());
        assertEquals("Luis Rojas", r.getBody().get(0).nombreTecnico());
    }
    @Test void buscarPorId_retornaRegistro() {
        when(registroService.buscarPorId(1L)).thenReturn(crearRegistro(1L));
        var r = controller.buscarPorId(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals("Falla de disco", r.getBody().diagnostico());
    }
    @Test void listarPorSolicitud_retornaRegistros() {
        when(registroService.listarPorSolicitud(10L)).thenReturn(List.of(crearRegistro(1L)));
        var r = controller.listarPorSolicitud(10L);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals(1, r.getBody().size());
    }
    @Test void listarPorTecnico_retornaRegistros() {
        when(registroService.listarPorTecnico(3L)).thenReturn(List.of(crearRegistro(1L)));
        var r = controller.listarPorTecnico(3L);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals(3L, r.getBody().get(0).idTecnico());
    }
    @Test void registrar_usaCorreoAutenticadoYRetornaCreado() {
        when(authentication.getName()).thenReturn("luis@test.com");
        when(registroService.guardarComoTecnico(eq("luis@test.com"), eq(10L), any(RegistroMantenimiento.class)))
                .thenAnswer(inv -> { RegistroMantenimiento r=inv.getArgument(2); r.setIdRegistro(9L); r.setSolicitud(crearRegistro(1L).getSolicitud()); r.setTecnico(crearRegistro(1L).getTecnico()); return r; });
        RegistroMantenimientoRequestDTO dto = new RegistroMantenimientoRequestDTO(10L, "Diagnóstico", "Trabajo", "Consejo");
        var r = controller.registrar(dto, authentication);
        assertEquals(HttpStatus.CREATED, r.getStatusCode()); assertEquals(9L, r.getBody().idRegistro());
        assertEquals("Diagnóstico", r.getBody().diagnostico());
        verify(registroService).guardarComoTecnico(eq("luis@test.com"), eq(10L), any(RegistroMantenimiento.class));
    }
}
