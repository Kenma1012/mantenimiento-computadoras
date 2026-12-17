
package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.DetalleComprobante;
import com.epiis.mantenimiento_computadoras.repository.ComprobanteRepository;
import com.epiis.mantenimiento_computadoras.repository.DetalleComprobanteRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DetalleComprobanteServiceTest {

    @Mock
    private DetalleComprobanteRepository detalleComprobanteRepository;

    @Mock
    private ComprobanteRepository comprobanteRepository;

    @InjectMocks
    private DetalleComprobanteService service;

    @Test
    void listarPorComprobanteCorrectamente() {
        DetalleComprobante detalle = new DetalleComprobante();

        when(comprobanteRepository.existsById(1L)).thenReturn(true);
        when(detalleComprobanteRepository
                .findByComprobante_IdComprobante(1L))
                .thenReturn(List.of(detalle));

        List<DetalleComprobante> resultado =
                service.listarPorComprobante(1L);

        assertEquals(1, resultado.size());
        verify(detalleComprobanteRepository)
                .findByComprobante_IdComprobante(1L);
    }

    @Test
    void listarPorComprobanteInexistente() {
        when(comprobanteRepository.existsById(1L)).thenReturn(false);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.listarPorComprobante(1L)
        );

        assertEquals("Comprobante no encontrado", ex.getMessage());

        verify(detalleComprobanteRepository, never())
                .findByComprobante_IdComprobante(anyLong());
    }

    @Test
    void buscarPorIdCorrectamente() {
        DetalleComprobante detalle = new DetalleComprobante();
        detalle.setIdDetalleComprobante(10L);

        when(detalleComprobanteRepository.findById(10L))
                .thenReturn(Optional.of(detalle));

        DetalleComprobante resultado = service.buscarPorId(10L);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getIdDetalleComprobante());
    }

    @Test
    void buscarPorIdInexistente() {
        when(detalleComprobanteRepository.findById(10L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> service.buscarPorId(10L)
        );

        assertEquals(
                "Detalle de comprobante no encontrado",
                ex.getMessage()
        );
    }
}
