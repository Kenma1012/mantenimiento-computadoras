
package com.epiis.mantenimiento_computadoras.service;

import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import com.epiis.mantenimiento_computadoras.entity.Servicio;
import com.epiis.mantenimiento_computadoras.repository.ServicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private ServicioService servicioService;

    @Test
    void listarTodos_DebeRetornarServicios() {
        when(servicioRepository.findAll())
                .thenReturn(List.of(new Servicio(), new Servicio()));

        assertEquals(2, servicioService.listarTodos().size());
    }

    @Test
    void listarActivos_DebeRetornarServiciosActivos() {
        when(servicioRepository.findByActivoTrue())
                .thenReturn(List.of(new Servicio()));

        assertEquals(1, servicioService.listarActivos().size());
    }

    @Test
    void buscarPorId_CuandoExiste_DebeRetornarServicio() {
        Servicio servicio = new Servicio();

        when(servicioRepository.findById(1L))
                .thenReturn(Optional.of(servicio));

        assertSame(servicio, servicioService.buscarPorId(1L));
    }

    @Test
    void buscarPorId_CuandoNoExiste_DebeLanzarExcepcion() {
        when(servicioRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> servicioService.buscarPorId(99L)
        );

        assertEquals("Servicio no encontrado", excepcion.getMessage());
    }

    @Test
    void buscarPorNombre_DebeRetornarResultados() {
        when(servicioRepository.findByNombreContainingIgnoreCase("limpieza"))
                .thenReturn(List.of(new Servicio()));

        assertEquals(1, servicioService.buscarPorNombre("limpieza").size());
    }

    @Test
    void guardar_ConDatosValidos_DebeGuardarServicio() {
        Servicio servicio = crearServicio(" Limpieza ", "50.00");

        when(servicioRepository.existsByNombreIgnoreCase("Limpieza"))
                .thenReturn(false);
        when(servicioRepository.save(servicio)).thenReturn(servicio);

        Servicio resultado = servicioService.guardar(servicio);

        assertSame(servicio, resultado);
        assertEquals("Limpieza", resultado.getNombre());
        verify(servicioRepository).save(servicio);
    }

    @Test
    void guardar_ConNombreNulo_DebeLanzarExcepcion() {
        Servicio servicio = crearServicio(null, "50.00");

        assertThrows(
                ResponseStatusException.class,
                () -> servicioService.guardar(servicio)
        );

        verify(servicioRepository, never()).save(any());
    }

    @Test
    void guardar_ConNombreVacio_DebeLanzarExcepcion() {
        Servicio servicio = crearServicio("  ", "50.00");

        assertThrows(
                ResponseStatusException.class,
                () -> servicioService.guardar(servicio)
        );

        verify(servicioRepository, never()).save(any());
    }

    @Test
    void guardar_ConPrecioNulo_DebeLanzarExcepcion() {
        Servicio servicio = crearServicio("Limpieza", null);

        assertThrows(
                ResponseStatusException.class,
                () -> servicioService.guardar(servicio)
        );
    }

    @Test
    void guardar_ConPrecioNegativo_DebeLanzarExcepcion() {
        Servicio servicio = crearServicio("Limpieza", "-10.00");

        assertThrows(
                ResponseStatusException.class,
                () -> servicioService.guardar(servicio)
        );
    }

    @Test
    void guardar_ConNombreDuplicado_DebeLanzarExcepcion() {
        Servicio servicio = crearServicio("Limpieza", "50.00");

        when(servicioRepository.existsByNombreIgnoreCase("Limpieza"))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> servicioService.guardar(servicio)
        );

        verify(servicioRepository, never()).save(any());
    }

    @Test
    void actualizar_ConDatosValidos_DebeActualizarServicio() {
        Servicio existente = crearServicio("Limpieza", "30.00");
        Servicio datos = crearServicio("Mantenimiento", "80.00");
        datos.setDescripcion("Servicio actualizado");

        when(servicioRepository.findById(1L))
                .thenReturn(Optional.of(existente));
        when(servicioRepository.existsByNombreIgnoreCaseAndIdServicioNot(
                "Mantenimiento", 1L)).thenReturn(false);
        when(servicioRepository.save(existente)).thenReturn(existente);

        Servicio resultado = servicioService.actualizar(1L, datos);

        assertSame(existente, resultado);
        assertEquals("Mantenimiento", resultado.getNombre());
        assertEquals("Servicio actualizado", resultado.getDescripcion());
        assertEquals(new BigDecimal("80.00"), resultado.getPrecio());
    }

    @ParameterizedTest
    @CsvSource(value = {"' ', 80.00", "Mantenimiento, NULL", "Mantenimiento, -5.00"}, nullValues = "NULL")
    void actualizar_ConDatosInvalidos_DebeLanzarExcepcion(String nombre, String precio) {
        Servicio existente = crearServicio("Limpieza", "30.00");
        Servicio datos = crearServicio(nombre, precio);

        when(servicioRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        assertThrows(
                ResponseStatusException.class,
                () -> servicioService.actualizar(1L, datos)
        );
    }

    @Test
    void actualizar_ConNombreDuplicado_DebeLanzarExcepcion() {
        Servicio existente = crearServicio("Limpieza", "30.00");
        Servicio datos = crearServicio("Mantenimiento", "80.00");

        when(servicioRepository.findById(1L))
                .thenReturn(Optional.of(existente));
        when(servicioRepository.existsByNombreIgnoreCaseAndIdServicioNot(
                "Mantenimiento", 1L)).thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> servicioService.actualizar(1L, datos)
        );
    }

    @Test
    void desactivar_DebeCambiarEstadoYGuardar() {
        Servicio servicio = crearServicio("Limpieza", "30.00");

        when(servicioRepository.findById(1L))
                .thenReturn(Optional.of(servicio));
        when(servicioRepository.save(servicio)).thenReturn(servicio);

        Servicio resultado = servicioService.desactivar(1L);

        assertFalse(resultado.getActivo());
        verify(servicioRepository).save(servicio);
    }

    @Test
    void activar_DebeCambiarEstadoYGuardar() {
        Servicio servicio = crearServicio("Limpieza", "30.00");
        servicio.setActivo(false);

        when(servicioRepository.findById(1L))
                .thenReturn(Optional.of(servicio));
        when(servicioRepository.save(servicio)).thenReturn(servicio);

        Servicio resultado = servicioService.activar(1L);

        assertTrue(resultado.getActivo());
        verify(servicioRepository).save(servicio);
    }

    private Servicio crearServicio(String nombre, String precio) {
        Servicio servicio = new Servicio();
        servicio.setNombre(nombre);
        servicio.setPrecio(precio == null ? null : new BigDecimal(precio));
        servicio.setActivo(true);
        return servicio;
    }
}
