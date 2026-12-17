
package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.RegistroMantenimiento;
import com.epiis.mantenimiento_computadoras.entity.SolicitudMantenimiento;
import com.epiis.mantenimiento_computadoras.entity.Tecnico;
import com.epiis.mantenimiento_computadoras.repository.RegistroMantenimientoRepository;
import com.epiis.mantenimiento_computadoras.repository.SolicitudMantenimientoRepository;
import com.epiis.mantenimiento_computadoras.repository.TecnicoRepository;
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
class RegistroMantenimientoServiceTest {

    @Mock
    private RegistroMantenimientoRepository registroRepository;

    @Mock
    private SolicitudMantenimientoRepository solicitudRepository;

    @Mock
    private TecnicoRepository tecnicoRepository;

    @InjectMocks
    private RegistroMantenimientoService registroService;

    @Test
    void listarTodos_DebeRetornarRegistros() {
        when(registroRepository.findAll())
                .thenReturn(List.of(new RegistroMantenimiento()));

        assertEquals(1, registroService.listarTodos().size());
    }

    @Test
    void buscarPorId_CuandoExiste_DebeRetornarRegistro() {
        RegistroMantenimiento registro = new RegistroMantenimiento();

        when(registroRepository.findById(1L))
                .thenReturn(Optional.of(registro));

        assertSame(registro, registroService.buscarPorId(1L));
    }

    @Test
    void buscarPorId_CuandoNoExiste_DebeLanzarExcepcion() {
        when(registroRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> registroService.buscarPorId(99L)
        );

        assertEquals("Registro no encontrado", excepcion.getMessage());
    }

    @Test
    void listarPorSolicitud_DebeRetornarRegistros() {
        when(registroRepository.findBySolicitudIdSolicitud(1L))
                .thenReturn(List.of(new RegistroMantenimiento()));

        assertEquals(1, registroService.listarPorSolicitud(1L).size());
    }

    @Test
    void listarPorTecnico_DebeRetornarRegistros() {
        when(registroRepository.findByTecnicoIdTecnico(1L))
                .thenReturn(List.of(new RegistroMantenimiento()));

        assertEquals(1, registroService.listarPorTecnico(1L).size());
    }

    @Test
    void guardar_SinSolicitud_DebeLanzarExcepcion() {
        RegistroMantenimiento registro = new RegistroMantenimiento();

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> registroService.guardar(registro)
        );

        assertEquals("Debe especificar una solicitud", excepcion.getMessage());
        verify(registroRepository, never()).save(any());
    }

    @Test
    void guardar_SinIdSolicitud_DebeLanzarExcepcion() {
        RegistroMantenimiento registro = new RegistroMantenimiento();
        registro.setSolicitud(new SolicitudMantenimiento());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> registroService.guardar(registro)
        );

        assertEquals("Debe especificar una solicitud", excepcion.getMessage());
    }

    @Test
    void guardar_SinTecnico_DebeLanzarExcepcion() {
        RegistroMantenimiento registro = crearRegistro();

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> registroService.guardar(registro)
        );

        assertEquals("Debe especificar un técnico", excepcion.getMessage());
    }

    @Test
    void guardar_SinIdTecnico_DebeLanzarExcepcion() {
        RegistroMantenimiento registro = crearRegistro();
        registro.setTecnico(new Tecnico());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> registroService.guardar(registro)
        );

        assertEquals("Debe especificar un técnico", excepcion.getMessage());
    }

    @Test
    void guardar_ConSolicitudInexistente_DebeLanzarExcepcion() {
        RegistroMantenimiento registro = crearRegistro();
        registro.setTecnico(crearTecnico(2L));

        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> registroService.guardar(registro)
        );

        assertEquals("Solicitud no encontrada", excepcion.getMessage());
    }


@Test
void guardar_ConTecnicoInexistente_DebeLanzarExcepcion() {
    RegistroMantenimiento registro = crearRegistro();
    registro.setTecnico(crearTecnico(2L));

    when(solicitudRepository.findById(1L))
            .thenReturn(Optional.of(registro.getSolicitud()));

    when(tecnicoRepository.findById(2L))
            .thenReturn(Optional.empty());

    RuntimeException excepcion = assertThrows(
            RuntimeException.class,
            () -> registroService.guardar(registro)
    );

    assertEquals("Técnico no encontrado", excepcion.getMessage());
}



@Test
void guardar_ConDatosValidos_DebeGuardarRegistro() {
    RegistroMantenimiento registro = crearRegistro();
    registro.setTecnico(crearTecnico(2L));

    SolicitudMantenimiento solicitud = new SolicitudMantenimiento();
    solicitud.setIdSolicitud(1L);

    Tecnico tecnico = new Tecnico();
    tecnico.setIdTecnico(2L);

    when(solicitudRepository.findById(1L))
            .thenReturn(Optional.of(solicitud));

    when(tecnicoRepository.findById(2L))
            .thenReturn(Optional.of(tecnico));

    when(registroRepository.save(registro)).thenReturn(registro);

    RegistroMantenimiento resultado = registroService.guardar(registro);

    assertSame(registro, resultado);
    assertSame(solicitud, resultado.getSolicitud());
    assertSame(tecnico, resultado.getTecnico());
}


    @Test
    void guardarComoTecnico_SinPerfil_DebeLanzarNotFound() {
        RegistroMantenimiento registro = new RegistroMantenimiento();

        when(tecnicoRepository.findByUsuario_Correo("tecnico@gmail.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> registroService.guardarComoTecnico(
                        "tecnico@gmail.com", 1L, registro
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, excepcion.getStatusCode());
    }

    @Test
    void guardarComoTecnico_SinSolicitud_DebeLanzarNotFound() {
        RegistroMantenimiento registro = new RegistroMantenimiento();
        Tecnico tecnico = crearTecnico(2L);

        when(tecnicoRepository.findByUsuario_Correo("tecnico@gmail.com"))
                .thenReturn(Optional.of(tecnico));
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> registroService.guardarComoTecnico(
                        "tecnico@gmail.com", 1L, registro
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, excepcion.getStatusCode());
    }

    @Test
    void guardarComoTecnico_SolicitudSinTecnico_DebeLanzarForbidden() {
        RegistroMantenimiento registro = new RegistroMantenimiento();
        Tecnico tecnico = crearTecnico(2L);
        SolicitudMantenimiento solicitud = new SolicitudMantenimiento();

        when(tecnicoRepository.findByUsuario_Correo("tecnico@gmail.com"))
                .thenReturn(Optional.of(tecnico));
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> registroService.guardarComoTecnico(
                        "tecnico@gmail.com", 1L, registro
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, excepcion.getStatusCode());
    }

    @Test
    void guardarComoTecnico_AsignadoAOtroTecnico_DebeLanzarForbidden() {
        RegistroMantenimiento registro = new RegistroMantenimiento();
        Tecnico tecnico = crearTecnico(2L);
        SolicitudMantenimiento solicitud = crearSolicitud(3L, "EN_PROCESO");

        when(tecnicoRepository.findByUsuario_Correo("tecnico@gmail.com"))
                .thenReturn(Optional.of(tecnico));
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> registroService.guardarComoTecnico(
                        "tecnico@gmail.com", 1L, registro
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, excepcion.getStatusCode());
    }

    @Test
    void guardarComoTecnico_SolicitudNoEstaEnProceso_DebeLanzarConflict() {
        RegistroMantenimiento registro = new RegistroMantenimiento();
        Tecnico tecnico = crearTecnico(2L);
        SolicitudMantenimiento solicitud = crearSolicitud(2L, "PENDIENTE");

        when(tecnicoRepository.findByUsuario_Correo("tecnico@gmail.com"))
                .thenReturn(Optional.of(tecnico));
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> registroService.guardarComoTecnico(
                        "tecnico@gmail.com", 1L, registro
                )
        );

        assertEquals(HttpStatus.CONFLICT, excepcion.getStatusCode());
    }

    @Test
    void guardarComoTecnico_ConDatosValidos_DebeGuardarRegistro() {
        RegistroMantenimiento registro = new RegistroMantenimiento();
        Tecnico tecnico = crearTecnico(2L);
        SolicitudMantenimiento solicitud = crearSolicitud(2L, "EN_PROCESO");

        when(tecnicoRepository.findByUsuario_Correo("tecnico@gmail.com"))
                .thenReturn(Optional.of(tecnico));
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));
        when(registroRepository.save(registro)).thenReturn(registro);

        RegistroMantenimiento resultado = registroService.guardarComoTecnico(
                "tecnico@gmail.com", 1L, registro
        );

        assertSame(registro, resultado);
        assertSame(tecnico, resultado.getTecnico());
        assertSame(solicitud, resultado.getSolicitud());

        verify(registroRepository).save(registro);
    }

    private RegistroMantenimiento crearRegistro() {
        RegistroMantenimiento registro = new RegistroMantenimiento();

        SolicitudMantenimiento solicitud = new SolicitudMantenimiento();
        solicitud.setIdSolicitud(1L);

        registro.setSolicitud(solicitud);
        return registro;
    }

    private Tecnico crearTecnico(Long id) {
        Tecnico tecnico = new Tecnico();
        tecnico.setIdTecnico(id);
        return tecnico;
    }

    private SolicitudMantenimiento crearSolicitud(
            Long idTecnico, String estado) {

        Tecnico tecnico = crearTecnico(idTecnico);

        SolicitudMantenimiento solicitud = new SolicitudMantenimiento();
        solicitud.setTecnico(tecnico);
        solicitud.setEstado(estado);

        return solicitud;
    }
}
