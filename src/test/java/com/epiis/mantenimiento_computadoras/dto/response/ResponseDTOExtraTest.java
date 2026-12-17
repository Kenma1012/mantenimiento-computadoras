
package com.epiis.mantenimiento_computadoras.dto.response;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ResponseDTOExtraTest {

    @Test
    void comprobanteResponseDTO_gettersYSetters() {
        ComprobanteResponseDTO dto = new ComprobanteResponseDTO();
        LocalDateTime fecha = LocalDateTime.now();

        dto.setIdComprobante(1L);
        dto.setIdSolicitud(2L);
        dto.setIdCliente(3L);
        dto.setTipoComprobante("FACTURA");
        dto.setSerie("F001");
        dto.setNumero("000001");
        dto.setTipoDocumentoCliente("RUC");
        dto.setNumeroDocumentoCliente("20123456789");
        dto.setRazonSocialCliente("Empresa de prueba");
        dto.setDireccionCliente("Abancay");
        dto.setSubtotal(new BigDecimal("100.00"));
        dto.setIgv(new BigDecimal("18.00"));
        dto.setTotal(new BigDecimal("118.00"));
        dto.setFechaEmision(fecha);
        dto.setEstado("EMITIDO");

        assertEquals(1L, dto.getIdComprobante());
        assertEquals(2L, dto.getIdSolicitud());
        assertEquals(3L, dto.getIdCliente());
        assertEquals("FACTURA", dto.getTipoComprobante());
        assertEquals("F001", dto.getSerie());
        assertEquals("000001", dto.getNumero());
        assertEquals("RUC", dto.getTipoDocumentoCliente());
        assertEquals("20123456789", dto.getNumeroDocumentoCliente());
        assertEquals("Empresa de prueba", dto.getRazonSocialCliente());
        assertEquals("Abancay", dto.getDireccionCliente());
        assertEquals(new BigDecimal("100.00"), dto.getSubtotal());
        assertEquals(new BigDecimal("18.00"), dto.getIgv());
        assertEquals(new BigDecimal("118.00"), dto.getTotal());
        assertEquals(fecha, dto.getFechaEmision());
        assertEquals("EMITIDO", dto.getEstado());
    }

    @Test
    void detalleComprobanteResponseDTO_gettersYSetters() {
        DetalleComprobanteResponseDTO dto =
                new DetalleComprobanteResponseDTO();

        dto.setIdDetalleComprobante(1L);
        dto.setIdComprobante(2L);
        dto.setIdDetalleSolicitud(3L);
        dto.setDescripcion("Mantenimiento preventivo");
        dto.setCantidad(2);
        dto.setPrecioUnitario(new BigDecimal("50.00"));
        dto.setSubtotal(new BigDecimal("100.00"));

        assertEquals(1L, dto.getIdDetalleComprobante());
        assertEquals(2L, dto.getIdComprobante());
        assertEquals(3L, dto.getIdDetalleSolicitud());
        assertEquals("Mantenimiento preventivo", dto.getDescripcion());
        assertEquals(2, dto.getCantidad());
        assertEquals(new BigDecimal("50.00"), dto.getPrecioUnitario());
        assertEquals(new BigDecimal("100.00"), dto.getSubtotal());
    }

    @Test
    void detalleSolicitudResponseDTO_gettersYSetters() {
        DetalleSolicitudResponseDTO dto =
                new DetalleSolicitudResponseDTO();

        dto.setIdDetalleSolicitud(1L);
        dto.setIdSolicitud(2L);
        dto.setIdServicio(3L);
        dto.setNombreServicio("Limpieza interna");
        dto.setDescripcion("Limpieza de componentes");
        dto.setCantidad(1);
        dto.setPrecioUnitario(new BigDecimal("80.00"));
        dto.setSubtotal(new BigDecimal("80.00"));

        assertEquals(1L, dto.getIdDetalleSolicitud());
        assertEquals(2L, dto.getIdSolicitud());
        assertEquals(3L, dto.getIdServicio());
        assertEquals("Limpieza interna", dto.getNombreServicio());
        assertEquals("Limpieza de componentes", dto.getDescripcion());
        assertEquals(1, dto.getCantidad());
        assertEquals(new BigDecimal("80.00"), dto.getPrecioUnitario());
        assertEquals(new BigDecimal("80.00"), dto.getSubtotal());
    }
}
