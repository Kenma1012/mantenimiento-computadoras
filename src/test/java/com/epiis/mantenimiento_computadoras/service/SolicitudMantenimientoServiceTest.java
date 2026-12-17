package com.epiis.mantenimiento_computadoras.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.repository.*;

@ExtendWith(MockitoExtension.class)
class SolicitudMantenimientoServiceTest {

    @Mock SolicitudMantenimientoRepository solicitudRepository;
    @Mock EquipoRepository equipoRepository;
    @InjectMocks SolicitudMantenimientoService service;

    @Test
    void fallaSiElEquipoNoExiste() {
        Equipo equipo = new Equipo();
        equipo.setIdEquipo(5L);
        SolicitudMantenimiento solicitud = new SolicitudMantenimiento();
        solicitud.setEquipo(equipo);
        when(equipoRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> service.guardarParaCliente(1L, solicitud));
    }
}