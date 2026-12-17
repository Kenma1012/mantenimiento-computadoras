package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.dto.request.DetalleSolicitudRequestDTO;
import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.service.DetalleSolicitudService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DetalleSolicitudControllerTest {
    @Mock DetalleSolicitudService service;
    @InjectMocks DetalleSolicitudController controller;

    private DetalleSolicitud crearDetalle() {
        SolicitudMantenimiento solicitud = new SolicitudMantenimiento(); solicitud.setIdSolicitud(10L);
        Servicio servicio = new Servicio(); servicio.setIdServicio(20L); servicio.setNombre("Limpieza");
        DetalleSolicitud d = new DetalleSolicitud(); d.setIdDetalleSolicitud(1L); d.setSolicitud(solicitud); d.setServicio(servicio);
        d.setDescripcion("Limpieza interna"); d.setCantidad(2); d.setPrecioUnitario(new BigDecimal("30.00")); d.setSubtotal(new BigDecimal("60.00"));
        return d;
    }
    @Test void listarPorSolicitud_retornaDetalles() {
        when(service.listarPorSolicitud(10L)).thenReturn(List.of(crearDetalle()));
        var r = controller.listarPorSolicitud(10L);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals(1, r.getBody().size());
        assertEquals("Limpieza", r.getBody().get(0).getNombreServicio());
        assertEquals(new BigDecimal("60.00"), r.getBody().get(0).getSubtotal());
    }
    @Test void agregarServicio_retornaCreado() {
        DetalleSolicitudRequestDTO dto = new DetalleSolicitudRequestDTO(); dto.setIdSolicitud(10L); dto.setIdServicio(20L); dto.setCantidad(2);
        when(service.agregarServicio(10L, 20L, 2)).thenReturn(crearDetalle());
        var r = controller.agregarServicio(dto);
        assertEquals(HttpStatus.CREATED, r.getStatusCode()); assertEquals(1L, r.getBody().getIdDetalleSolicitud());
        verify(service).agregarServicio(10L, 20L, 2);
    }
    @Test void eliminar_retornaMensaje() {
        var r = controller.eliminar(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals("Detalle de solicitud eliminado correctamente", r.getBody());
        verify(service).eliminar(1L);
    }
}
