
package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DetalleSolicitudServiceTest {

    @Mock
    private DetalleSolicitudRepository detalleSolicitudRepository;

    @Mock
    private SolicitudMantenimientoRepository solicitudRepository;

    @Mock
    private ServicioRepository servicioRepository;

    @Mock
    private ComprobanteRepository comprobanteRepository;

    @Mock
    private DetalleComprobanteRepository detalleComprobanteRepository;

    @InjectMocks
    private DetalleSolicitudService service;

    private SolicitudMantenimiento solicitud;
    private Servicio servicio;

    @BeforeEach
    void setUp() {
        solicitud = new SolicitudMantenimiento();
        solicitud.setIdSolicitud(1L);
        solicitud.setEstado("PENDIENTE");

        servicio = new Servicio();
        servicio.setIdServicio(2L);
        servicio.setNombre("Mantenimiento preventivo");
        servicio.setPrecio(new BigDecimal("50.00"));
        servicio.setActivo(true);
    }

    @Test
    void listarPorSolicitudCorrectamente() {
        DetalleSolicitud detalle = new DetalleSolicitud();

        when(solicitudRepository.existsById(1L)).thenReturn(true);
        when(detalleSolicitudRepository.findBySolicitud_IdSolicitud(1L))
                .thenReturn(List.of(detalle));

        List<DetalleSolicitud> resultado = service.listarPorSolicitud(1L);

        assertEquals(1, resultado.size());
        verify(detalleSolicitudRepository)
                .findBySolicitud_IdSolicitud(1L);
    }

    @Test
    void listarPorSolicitudInexistente() {
        when(solicitudRepository.existsById(1L)).thenReturn(false);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.listarPorSolicitud(1L)
        );

        assertEquals("Solicitud no encontrada", ex.getMessage());
    }

    @Test
    void agregarServicioCorrectamente() {
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));
        when(servicioRepository.findById(2L))
                .thenReturn(Optional.of(servicio));
        when(comprobanteRepository
                .existsBySolicitud_IdSolicitudAndEstado(1L, "EMITIDO"))
                .thenReturn(false);

        when(detalleSolicitudRepository.save(any(DetalleSolicitud.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DetalleSolicitud resultado =
                service.agregarServicio(1L, 2L, 3);

        assertNotNull(resultado);
        assertEquals("Mantenimiento preventivo", resultado.getDescripcion());
        assertEquals(3, resultado.getCantidad());
        assertEquals(new BigDecimal("50.00"), resultado.getPrecioUnitario());
        assertEquals(new BigDecimal("150.00"), resultado.getSubtotal());
        assertSame(solicitud, resultado.getSolicitud());
        assertSame(servicio, resultado.getServicio());

        verify(detalleSolicitudRepository).save(any(DetalleSolicitud.class));
    }

    @Test
    void agregarServicioConSolicitudInexistente() {
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.agregarServicio(1L, 2L, 1)
        );

        assertEquals("Solicitud no encontrada", ex.getMessage());
    }

    @Test
    void agregarServicioInexistente() {
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));
        when(servicioRepository.findById(2L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.agregarServicio(1L, 2L, 1)
        );

        assertEquals("Servicio no encontrado", ex.getMessage());
    }

    @Test
    void agregarServicioConComprobanteVigente() {
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));
        when(servicioRepository.findById(2L))
                .thenReturn(Optional.of(servicio));
        when(comprobanteRepository
                .existsBySolicitud_IdSolicitudAndEstado(1L, "EMITIDO"))
                .thenReturn(true);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.agregarServicio(1L, 2L, 1)
        );

        assertTrue(ex.getMessage().contains("comprobante vigente"));
        verify(detalleSolicitudRepository, never())
                .save(any(DetalleSolicitud.class));
    }

    @Test
    void agregarServicioASolicitudCancelada() {
        solicitud.setEstado("CANCELADO");

        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));
        when(servicioRepository.findById(2L))
                .thenReturn(Optional.of(servicio));
        when(comprobanteRepository
                .existsBySolicitud_IdSolicitudAndEstado(1L, "EMITIDO"))
                .thenReturn(false);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.agregarServicio(1L, 2L, 1)
        );

        assertEquals(
                "No se pueden agregar servicios a una solicitud cancelada",
                ex.getMessage()
        );
    }

    @Test
    void agregarServicioConCantidadCero() {
        verificarCantidadInvalida(0);
    }

    @Test
    void agregarServicioConCantidadNegativa() {
        verificarCantidadInvalida(-1);
    }

    @Test
    void agregarServicioConCantidadNula() {
        verificarCantidadInvalida(null);
    }

    private void verificarCantidadInvalida(Integer cantidad) {
        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));
        when(servicioRepository.findById(2L))
                .thenReturn(Optional.of(servicio));
        when(comprobanteRepository
                .existsBySolicitud_IdSolicitudAndEstado(1L, "EMITIDO"))
                .thenReturn(false);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.agregarServicio(1L, 2L, cantidad)
        );

        assertEquals("La cantidad debe ser mayor que cero", ex.getMessage());
    }

    @Test
    void agregarServicioInactivo() {
        servicio.setActivo(false);

        when(solicitudRepository.findById(1L))
                .thenReturn(Optional.of(solicitud));
        when(servicioRepository.findById(2L))
                .thenReturn(Optional.of(servicio));
        when(comprobanteRepository
                .existsBySolicitud_IdSolicitudAndEstado(1L, "EMITIDO"))
                .thenReturn(false);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.agregarServicio(1L, 2L, 1)
        );

        assertEquals("El servicio no está activo", ex.getMessage());
    }

    @Test
    void eliminarDetalleCorrectamente() {
        DetalleSolicitud detalle = new DetalleSolicitud();
        detalle.setIdDetalleSolicitud(5L);
        detalle.setSolicitud(solicitud);

        when(detalleSolicitudRepository.findById(5L))
                .thenReturn(Optional.of(detalle));
        when(comprobanteRepository
                .existsBySolicitud_IdSolicitudAndEstado(1L, "EMITIDO"))
                .thenReturn(false);
        when(detalleComprobanteRepository
                .findByDetalleSolicitud_IdDetalleSolicitud(5L))
                .thenReturn(List.of());

        assertDoesNotThrow(() -> service.eliminar(5L));

        verify(detalleSolicitudRepository).delete(detalle);
    }

    @Test
    void eliminarDetalleInexistente() {
        when(detalleSolicitudRepository.findById(5L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.eliminar(5L)
        );

        assertEquals("Detalle no encontrado", ex.getMessage());
    }

    @Test
    void eliminarDetalleConComprobanteVigente() {
        DetalleSolicitud detalle = new DetalleSolicitud();
        detalle.setSolicitud(solicitud);

        when(detalleSolicitudRepository.findById(5L))
                .thenReturn(Optional.of(detalle));
        when(comprobanteRepository
                .existsBySolicitud_IdSolicitudAndEstado(1L, "EMITIDO"))
                .thenReturn(true);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.eliminar(5L)
        );

        assertTrue(ex.getMessage().contains("comprobante vigente"));
        verify(detalleSolicitudRepository, never()).delete(any());
    }

    @Test
    void eliminarDetalleConHistorialEnComprobanteAnulado() {
        DetalleSolicitud detalle = new DetalleSolicitud();
        detalle.setSolicitud(solicitud);

        when(detalleSolicitudRepository.findById(5L))
                .thenReturn(Optional.of(detalle));
        when(comprobanteRepository
                .existsBySolicitud_IdSolicitudAndEstado(1L, "EMITIDO"))
                .thenReturn(false);
        when(detalleComprobanteRepository
                .findByDetalleSolicitud_IdDetalleSolicitud(5L))
                .thenReturn(List.of(new DetalleComprobante()));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.eliminar(5L)
        );

        assertTrue(ex.getMessage().contains("se conserva como historial"));
        verify(detalleSolicitudRepository, never()).delete(any());
    }
}
