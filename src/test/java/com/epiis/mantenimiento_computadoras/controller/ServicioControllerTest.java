
package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.dto.request.ServicioRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.ServicioResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.Servicio;
import com.epiis.mantenimiento_computadoras.service.ServicioService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioControllerTest {

    @Mock
    private ServicioService servicioService;

    @InjectMocks
    private ServicioController controller;

    private Servicio crearServicio(Long id, String nombre, Boolean activo) {
        Servicio servicio = new Servicio();
        servicio.setIdServicio(id);
        servicio.setNombre(nombre);
        servicio.setDescripcion("Servicio de mantenimiento");
        servicio.setPrecio(new BigDecimal("50.00"));
        servicio.setActivo(activo);
        return servicio;
    }

    @Test
    void listarTodos_DebeRetornarServicios() {
        when(servicioService.listarTodos()).thenReturn(
                List.of(crearServicio(1L, "Limpieza", true))
        );

        ResponseEntity<List<ServicioResponseDTO>> respuesta =
                controller.listarTodos();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1, respuesta.getBody().size());
        assertEquals("Limpieza", respuesta.getBody().get(0).getNombre());

        verify(servicioService).listarTodos();
    }

    @Test
    void listarActivos_DebeRetornarServiciosActivos() {
        when(servicioService.listarActivos()).thenReturn(
                List.of(crearServicio(1L, "Mantenimiento", true))
        );

        ResponseEntity<List<ServicioResponseDTO>> respuesta =
                controller.listarActivos();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1, respuesta.getBody().size());
        assertTrue(respuesta.getBody().get(0).getActivo());

        verify(servicioService).listarActivos();
    }

    @Test
    void buscarPorId_DebeRetornarServicio() {
        when(servicioService.buscarPorId(1L))
                .thenReturn(crearServicio(1L, "Reparación", true));

        ResponseEntity<ServicioResponseDTO> respuesta =
                controller.buscarPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("Reparación", respuesta.getBody().getNombre());
        assertEquals(1L, respuesta.getBody().getIdServicio());

        verify(servicioService).buscarPorId(1L);
    }

    @Test
    void buscarPorNombre_DebeRetornarCoincidencias() {
        when(servicioService.buscarPorNombre("limpieza")).thenReturn(
                List.of(crearServicio(1L, "Limpieza", true))
        );

        ResponseEntity<List<ServicioResponseDTO>> respuesta =
                controller.buscarPorNombre("limpieza");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1, respuesta.getBody().size());
        assertEquals("Limpieza", respuesta.getBody().get(0).getNombre());

        verify(servicioService).buscarPorNombre("limpieza");
    }

    @Test
    void guardar_SinEstado_DebeActivarServicioPorDefecto() {
        ServicioRequestDTO dto = new ServicioRequestDTO();
        dto.setNombre("Formateo");
        dto.setDescripcion("Formateo de computadora");
        dto.setPrecio(new BigDecimal("80.00"));
        dto.setActivo(null);

        when(servicioService.guardar(any(Servicio.class)))
                .thenAnswer(invocation -> {
                    Servicio servicio = invocation.getArgument(0);
                    servicio.setIdServicio(2L);
                    return servicio;
                });

        ResponseEntity<ServicioResponseDTO> respuesta =
                controller.guardar(dto);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals("Formateo", respuesta.getBody().getNombre());
        assertTrue(respuesta.getBody().getActivo());

        ArgumentCaptor<Servicio> captor =
                ArgumentCaptor.forClass(Servicio.class);

        verify(servicioService).guardar(captor.capture());
        assertTrue(captor.getValue().getActivo());
    }

    @Test
    void guardar_ConEstadoFalso_DebeRespetarEstado() {
        ServicioRequestDTO dto = new ServicioRequestDTO();
        dto.setNombre("Instalación");
        dto.setDescripcion("Instalación de programas");
        dto.setPrecio(new BigDecimal("40.00"));
        dto.setActivo(false);

        when(servicioService.guardar(any(Servicio.class)))
                .thenAnswer(invocation -> {
                    Servicio servicio = invocation.getArgument(0);
                    servicio.setIdServicio(3L);
                    return servicio;
                });

        ResponseEntity<ServicioResponseDTO> respuesta =
                controller.guardar(dto);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertFalse(respuesta.getBody().getActivo());
    }

    @Test
    void actualizar_DebeRetornarServicioActualizado() {
        ServicioRequestDTO dto = new ServicioRequestDTO();
        dto.setNombre("Mantenimiento preventivo");
        dto.setDescripcion("Actualización del servicio");
        dto.setPrecio(new BigDecimal("100.00"));

        when(servicioService.actualizar(eq(1L), any(Servicio.class)))
                .thenAnswer(invocation -> {
                    Servicio servicio = invocation.getArgument(1);
                    servicio.setIdServicio(1L);
                    servicio.setActivo(true);
                    return servicio;
                });

        ResponseEntity<ServicioResponseDTO> respuesta =
                controller.actualizar(1L, dto);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("Mantenimiento preventivo",
                respuesta.getBody().getNombre());
        assertEquals(new BigDecimal("100.00"),
                respuesta.getBody().getPrecio());

        verify(servicioService).actualizar(eq(1L), any(Servicio.class));
    }

    @Test
    void desactivar_DebeRetornarServicioDesactivado() {
        when(servicioService.desactivar(1L))
                .thenReturn(crearServicio(1L, "Limpieza", false));

        ResponseEntity<ServicioResponseDTO> respuesta =
                controller.desactivar(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertFalse(respuesta.getBody().getActivo());

        verify(servicioService).desactivar(1L);
    }

    @Test
    void activar_DebeRetornarServicioActivo() {
        when(servicioService.activar(1L))
                .thenReturn(crearServicio(1L, "Limpieza", true));

        ResponseEntity<ServicioResponseDTO> respuesta =
                controller.activar(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().getActivo());

        verify(servicioService).activar(1L);
    }
}
