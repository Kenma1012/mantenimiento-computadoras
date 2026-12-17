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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistroMantenimientoServiceExtraTest {

    @Mock RegistroMantenimientoRepository registroRepository;
    @Mock SolicitudMantenimientoRepository solicitudRepository;
    @Mock TecnicoRepository tecnicoRepository;

    @InjectMocks RegistroMantenimientoService service;

    private Tecnico tecnico(Long id) {
        Tecnico t = new Tecnico(); t.setIdTecnico(id); return t;
    }

    private SolicitudMantenimiento solicitud(Long id, String estado, Tecnico tecnico) {
        SolicitudMantenimiento s = new SolicitudMantenimiento();
        s.setIdSolicitud(id); s.setEstado(estado); s.setTecnico(tecnico); return s;
    }

    @Test
    void guardarComoTecnico_perfilNoExiste_retornaNotFound() {
        when(tecnicoRepository.findByUsuario_Correo("x@test.com")).thenReturn(Optional.empty());
        RegistroMantenimiento registro = new RegistroMantenimiento();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.guardarComoTecnico("x@test.com", 1L, registro));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verifyNoInteractions(solicitudRepository);
    }

    @Test
    void guardarComoTecnico_solicitudNoExiste_retornaNotFound() {
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(tecnico(4L)));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.empty());
        RegistroMantenimiento registro = new RegistroMantenimiento();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.guardarComoTecnico("t@test.com", 1L, registro));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void guardarComoTecnico_solicitudSinTecnicoAsignado_retornaForbidden() {
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(tecnico(4L)));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "EN_PROCESO", null)));
        RegistroMantenimiento registro = new RegistroMantenimiento();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.guardarComoTecnico("t@test.com", 1L, registro));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void guardarComoTecnico_asignadaAOtroTecnico_retornaForbidden() {
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(tecnico(4L)));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "EN_PROCESO", tecnico(9L))));
        RegistroMantenimiento registro = new RegistroMantenimiento();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.guardarComoTecnico("t@test.com", 1L, registro));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void guardarComoTecnico_estadoNoEnProceso_retornaConflict() {
        Tecnico t = tecnico(4L);
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(t));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud(1L, "ASIGNADO", t)));
        RegistroMantenimiento registro = new RegistroMantenimiento();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.guardarComoTecnico("t@test.com", 1L, registro));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verifyNoInteractions(registroRepository);
    }

    @Test
    void guardarComoTecnico_solicitudEnProceso_guardaRegistro() {
        Tecnico t = tecnico(4L);
        SolicitudMantenimiento s = solicitud(1L, "EN_PROCESO", t);
        RegistroMantenimiento registro = new RegistroMantenimiento();
        when(tecnicoRepository.findByUsuario_Correo("t@test.com")).thenReturn(Optional.of(t));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(s));
        when(registroRepository.save(registro)).thenReturn(registro);

        RegistroMantenimiento resultado = service.guardarComoTecnico("t@test.com", 1L, registro);

        assertSame(registro, resultado);
        assertSame(s, registro.getSolicitud());
        assertSame(t, registro.getTecnico());
        verify(registroRepository).save(registro);
    }
}
