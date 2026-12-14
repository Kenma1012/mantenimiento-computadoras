package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SolicitudMantenimientoServiceExtraTest {

    @Mock SolicitudMantenimientoRepository solicitudRepository;
    @Mock EquipoRepository equipoRepository;
    @Mock TecnicoRepository tecnicoRepository;
    @Mock SolicitudMantenimientoCriteriaRepository criteriaRepository;
    @Mock RegistroMantenimientoRepository registroRepository;

    @InjectMocks SolicitudMantenimientoService service;

    private SolicitudMantenimiento solicitud(Long id, String estado, Tecnico tecnico) {
        SolicitudMantenimiento s = new SolicitudMantenimiento();
        s.setIdSolicitud(id);
        s.setEstado(estado);
        s.setTecnico(tecnico);
        return s;
    }

    private Tecnico tecnico(Long id) {
        Tecnico t = new Tecnico();
        t.setIdTecnico(id);
        return t;
    }

    @Test
    void guardarParaCliente_sinEquipo_lanzaExcepcion() {
        SolicitudMantenimiento s = new SolicitudMantenimiento();
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.guardarParaCliente(1L, s));
        assertEquals("Debe especificar un equipo", ex.getMessage());
        verifyNoInteractions(equipoRepository, solicitudRepository);
    }

    @Test
    void guardarParaCliente_equipoSinId_lanzaExcepcion() {
        SolicitudMantenimiento s = new SolicitudMantenimiento();
        s.setEquipo(new Equipo());
        assertEquals("Debe especificar un equipo", assertThrows(RuntimeException.class,
                () -> service.guardarParaCliente(1L, s)).getMessage());
    }

    @Test
    void guardarParaCliente_equipoDeOtroCliente_lanzaForbidden() {
        Cliente cliente = new Cliente(); cliente.setIdCliente(2L);
        Equipo equipo = new Equipo(); equipo.setIdEquipo(8L); equipo.setCliente(cliente);
        SolicitudMantenimiento s = new SolicitudMantenimiento(); s.setEquipo(equipo);
        when(equipoRepository.findById(8L)).thenReturn(Optional.of(equipo));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.guardarParaCliente(1L, s));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(solicitudRepository, never()).save(any());
    }

    @Test
    void guardarParaCliente_equipoPropio_guardaSolicitud() {
        Cliente cliente = new Cliente(); cliente.setIdCliente(1L);
        Equipo equipo = new Equipo(); equipo.setIdEquipo(8L); equipo.setCliente(cliente);
        SolicitudMantenimiento s = new SolicitudMantenimiento(); s.setEquipo(equipo);
        when(equipoRepository.findById(8L)).thenReturn(Optional.of(equipo));
        when(solicitudRepository.save(s)).thenReturn(s);

        assertSame(s, service.guardarParaCliente(1L, s));
        verify(solicitudRepository).save(s);
    }

    @Test
    void asignarTecnico_solicitudFinalizada_noPermiteAsignar() {
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "FINALIZADO", null)));
        assertThrows(RuntimeException.class, () -> service.asignarTecnico(1L, 2L));
        verifyNoInteractions(tecnicoRepository);
    }

    @Test
    void asignarTecnico_solicitudCancelada_noPermiteAsignar() {
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "CANCELADO", null)));
        assertThrows(RuntimeException.class, () -> service.asignarTecnico(1L, 2L));
        verify(solicitudRepository, never()).save(any());
    }

    @Test
    void asignarTecnico_tecnicoNoExiste_lanzaExcepcion() {
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "PENDIENTE", null)));
        when(tecnicoRepository.findById(2L)).thenReturn(Optional.empty());
        assertEquals("Técnico no encontrado", assertThrows(RuntimeException.class,
                () -> service.asignarTecnico(1L, 2L)).getMessage());
    }

    @Test
    void asignarTecnico_correctamente_cambiaEstado() {
        SolicitudMantenimiento s = solicitud(1L, "PENDIENTE", null);
        Tecnico t = tecnico(2L);
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(s));
        when(tecnicoRepository.findById(2L)).thenReturn(Optional.of(t));
        when(solicitudRepository.save(s)).thenReturn(s);

        SolicitudMantenimiento resultado = service.asignarTecnico(1L, 2L);
        assertEquals("ASIGNADO", resultado.getEstado());
        assertSame(t, resultado.getTecnico());
        assertNotNull(resultado.getFechaAsignacion());
    }

    @Test
    void listarMisSolicitudesAsignadas_perfilNoExiste_lanzaNotFound() {
        when(tecnicoRepository.findByUsuario_Correo("x@test.com")).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.listarMisSolicitudesAsignadas("x@test.com"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void listarMisSolicitudesAsignadas_perfilExiste_retornaLista() {
        Tecnico t = tecnico(7L);
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(t));
        when(solicitudRepository.findByTecnicoIdTecnicoOrderByFechaAsignacionDesc(7L))
                .thenReturn(List.of(solicitud(1L, "ASIGNADO", t)));
        assertEquals(1, service.listarMisSolicitudesAsignadas("t@test.com").size());
    }

    @Test
    void iniciarSolicitud_solicitudDeOtroTecnico_lanzaForbidden() {
        Tecnico autenticado = tecnico(7L);
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(autenticado));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "ASIGNADO", tecnico(8L))));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.iniciarSolicitud(1L, "t@test.com"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void iniciarSolicitud_estadoNoAsignado_lanzaConflict() {
        Tecnico t = tecnico(7L);
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(t));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "PENDIENTE", t)));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.iniciarSolicitud(1L, "t@test.com"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void iniciarSolicitud_asignada_cambiaAEnProceso() {
        Tecnico t = tecnico(7L);
        SolicitudMantenimiento s = solicitud(1L, "ASIGNADO", t);
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(t));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(s));
        when(solicitudRepository.save(s)).thenReturn(s);
        assertEquals("EN_PROCESO", service.iniciarSolicitud(1L, "t@test.com").getEstado());
    }

    @Test
    void finalizarSolicitud_sinDiagnostico_lanzaConflict() {
        Tecnico t = tecnico(7L);
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(t));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "EN_PROCESO", t)));
        when(registroRepository.findFirstBySolicitud_IdSolicitudOrderByIdRegistroDesc(1L))
                .thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.finalizarSolicitud(1L, "t@test.com"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void finalizarSolicitud_conDiagnostico_finalizaSolicitud() {
        Tecnico t = tecnico(7L);
        SolicitudMantenimiento s = solicitud(1L, "EN_PROCESO", t);
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(t));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(s));
        when(registroRepository.findFirstBySolicitud_IdSolicitudOrderByIdRegistroDesc(1L))
                .thenReturn(Optional.of(new RegistroMantenimiento()));
        when(solicitudRepository.save(s)).thenReturn(s);
        SolicitudMantenimiento resultado = service.finalizarSolicitud(1L, "t@test.com");
        assertEquals("FINALIZADO", resultado.getEstado());
        assertNotNull(resultado.getFechaFinalizacion());
    }
    @Test
    void asignarTecnico_solicitudEnProceso_noPermiteAsignar() {
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud(1L, "EN_PROCESO", null)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.asignarTecnico(1L, 2L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(solicitudRepository, never()).save(any());
    }

    @Test
    void asignarTecnico_tecnicoDesactivado_noPermiteAsignar() {
        Usuario usuario = new Usuario();
        usuario.setActivo(false);
        Tecnico t = tecnico(2L);
        t.setUsuario(usuario);

        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud(1L, "PENDIENTE", null)));
        when(tecnicoRepository.findById(2L)).thenReturn(Optional.of(t));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.asignarTecnico(1L, 2L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(solicitudRepository, never()).save(any());
    }
}
