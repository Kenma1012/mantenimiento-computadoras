package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.service.ComprobanteService;
import com.epiis.mantenimiento_computadoras.service.DetalleComprobanteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DetalleComprobanteControllerTest {
    @Mock DetalleComprobanteService detalleService;
    @Mock ComprobanteService comprobanteService;
    @Mock Authentication authentication;
    @InjectMocks DetalleComprobanteController controller;

    private DetalleComprobante crearDetalle() {
        Comprobante c = new Comprobante(); c.setIdComprobante(7L);
        DetalleSolicitud ds = new DetalleSolicitud(); ds.setIdDetalleSolicitud(8L);
        DetalleComprobante d = new DetalleComprobante(); d.setIdDetalleComprobante(1L); d.setComprobante(c); d.setDetalleSolicitud(ds);
        d.setDescripcion("Servicio técnico"); d.setCantidad(1); d.setPrecioUnitario(new BigDecimal("50.00")); d.setSubtotal(new BigDecimal("50.00"));
        return d;
    }
    @Test void listarPorComprobante_verificaVisibilidadYRetornaDetalles() {
        when(detalleService.listarPorComprobante(7L)).thenReturn(List.of(crearDetalle()));
        var r = controller.listarPorComprobante(7L, authentication);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals(1, r.getBody().size());
        assertEquals(7L, r.getBody().get(0).getIdComprobante());
        verify(comprobanteService).buscarVisible(7L, authentication);
    }
    @Test void buscarPorId_retornaDetalle() {
        when(detalleService.buscarPorId(1L)).thenReturn(crearDetalle());
        var r = controller.buscarPorId(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode()); assertEquals("Servicio técnico", r.getBody().getDescripcion());
        assertEquals(8L, r.getBody().getIdDetalleSolicitud());
    }
}
