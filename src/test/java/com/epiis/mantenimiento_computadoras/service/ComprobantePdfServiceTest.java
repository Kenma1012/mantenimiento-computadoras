package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.repository.ComprobanteRepository;
import com.epiis.mantenimiento_computadoras.repository.DetalleComprobanteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComprobantePdfServiceTest {
    @Mock ComprobanteRepository comprobanteRepository;
    @Mock DetalleComprobanteRepository detalleRepository;
    @InjectMocks ComprobantePdfService service;

    private Comprobante comprobante() {
        SolicitudMantenimiento solicitud = new SolicitudMantenimiento();
        solicitud.setIdSolicitud(7L);
        Comprobante c = new Comprobante();
        c.setIdComprobante(1L);
        c.setSolicitud(solicitud);
        c.setTipoComprobante("BOLETA");
        c.setSerie("B001");
        c.setNumero("00000001");
        c.setEstado("EMITIDO");
        c.setFechaEmision(LocalDateTime.of(2026, 12, 10, 10, 30));
        c.setRazonSocialCliente("Ana Perez");
        c.setTipoDocumentoCliente("DNI");
        c.setNumeroDocumentoCliente("12345678");
        c.setDireccionCliente("Abancay");
        c.setSubtotal(new BigDecimal("100.00"));
        c.setIgv(new BigDecimal("18.00"));
        c.setTotal(new BigDecimal("118.00"));
        return c;
    }

    @Test
    void generarPdf_debeRetornarArchivoPdf() {
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(comprobante()));
        DetalleComprobante detalle = new DetalleComprobante();
        detalle.setDescripcion("Mantenimiento preventivo");
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(new BigDecimal("50.00"));
        detalle.setSubtotal(new BigDecimal("100.00"));
        when(detalleRepository.findByComprobante_IdComprobante(1L)).thenReturn(List.of(detalle));

        byte[] pdf = service.generarPdf(1L);

        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
        assertEquals('%', (char) pdf[0]);
        assertEquals('P', (char) pdf[1]);
        verify(detalleRepository).findByComprobante_IdComprobante(1L);
    }

    @Test
    void generarPdf_sinDetallesTambienGeneraArchivo() {
        when(comprobanteRepository.findById(2L)).thenReturn(Optional.of(comprobante()));
        when(detalleRepository.findByComprobante_IdComprobante(2L)).thenReturn(List.of());
        byte[] pdf = service.generarPdf(2L);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    @Test
    void generarPdf_comprobanteInexistenteLanzaExcepcion() {
        when(comprobanteRepository.findById(99L)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.generarPdf(99L));
        assertEquals("No existe el comprobante", ex.getMessage());
    }
}
