package com.epiis.mantenimiento_computadoras.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void manejarValidacion_retornaMensajeDelCampo() {
        BindingResult resultado =
                new BeanPropertyBindingResult(new Object(), "objeto");

        resultado.addError(
                new FieldError("objeto", "nombre", "El nombre es obligatorio")
        );

        MethodArgumentNotValidException ex =
                mock(MethodArgumentNotValidException.class);

        when(ex.getBindingResult()).thenReturn(resultado);

        var respuesta = handler.manejarValidacion(ex);

        assertEquals(400, respuesta.getStatusCode().value());
        assertEquals(
                "El nombre es obligatorio",
                respuesta.getBody().get("mensaje")
        );
    }

    @Test
    void manejarValidacion_sinErrores_retornaMensajePredeterminado() {
        BindingResult resultado =
                new BeanPropertyBindingResult(new Object(), "objeto");

        MethodArgumentNotValidException ex =
                mock(MethodArgumentNotValidException.class);

        when(ex.getBindingResult()).thenReturn(resultado);

        var respuesta = handler.manejarValidacion(ex);

        assertEquals(
                "Los datos enviados no son válidos",
                respuesta.getBody().get("mensaje")
        );
    }

    @Test
    void manejarJsonInvalido_retornaBadRequest() {
        HttpMessageNotReadableException ex =
                mock(HttpMessageNotReadableException.class);

        var respuesta = handler.manejarJsonInvalido(ex);

        assertEquals(400, respuesta.getStatusCode().value());
        assertEquals(
                "El cuerpo de la petición no es válido",
                respuesta.getBody().get("mensaje")
        );
    }

    @Test
    void manejarEstado_retornaEstadoYMensaje() {
        ResponseStatusException ex =
                mock(ResponseStatusException.class);

        when(ex.getReason()).thenReturn("No tienes permiso");
        when(ex.getStatusCode()).thenReturn(HttpStatus.FORBIDDEN);

        var respuesta = handler.manejarEstado(ex);

        assertEquals(403, respuesta.getStatusCode().value());
        assertEquals(
                "No tienes permiso",
                respuesta.getBody().get("mensaje")
        );
    }

    @Test
    void manejarEstado_sinMotivo_retornaMensajePredeterminado() {
        ResponseStatusException ex =
                mock(ResponseStatusException.class);

        when(ex.getReason()).thenReturn(null);
        when(ex.getStatusCode()).thenReturn(HttpStatus.NOT_FOUND);

        var respuesta = handler.manejarEstado(ex);

        assertEquals(404, respuesta.getStatusCode().value());
        assertEquals(
                "No se pudo completar la operación",
                respuesta.getBody().get("mensaje")
        );
    }

    @Test
    void manejarIntegridad_retornaConflict() {
        DataIntegrityViolationException ex =
                new DataIntegrityViolationException("Duplicado");

        var respuesta = handler.manejarIntegridad(ex);

        assertEquals(409, respuesta.getStatusCode().value());
        assertEquals(
                "No se pudo completar la operación: hay datos duplicados o relacionados",
                respuesta.getBody().get("mensaje")
        );
    }

    @Test
    void manejarRuntime_retornaMensajeDeNegocio() {
        RuntimeException ex =
                new RuntimeException("El equipo no existe");

        var respuesta = handler.manejarRuntime(ex);

        assertEquals(400, respuesta.getStatusCode().value());
        assertEquals(
                "El equipo no existe",
                respuesta.getBody().get("mensaje")
        );
    }

    @Test
    void manejarRuntime_retornaErrorInternoParaNullPointer() {
        RuntimeException ex = new NullPointerException("Error interno");

        var respuesta = handler.manejarRuntime(ex);

        assertEquals(500, respuesta.getStatusCode().value());
        assertEquals(
                "Ocurrió un error interno en el servidor",
                respuesta.getBody().get("mensaje")
        );
    }
    
    @Test
    void manejarNegocio_retornaBadRequestConMensaje() {
        NegocioException ex = new NegocioException("Solicitud no encontrada");

        var respuesta = handler.manejarNegocio(ex);

        assertEquals(400, respuesta.getStatusCode().value());
        assertEquals("Solicitud no encontrada",
                respuesta.getBody().get("mensaje"));
    }
}
