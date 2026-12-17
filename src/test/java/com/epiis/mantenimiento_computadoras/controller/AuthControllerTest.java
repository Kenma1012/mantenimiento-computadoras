
package com.epiis.mantenimiento_computadoras.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;

import com.epiis.mantenimiento_computadoras.dto.request.LoginRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.request.RegistroRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.AuthResponseDTO;
import com.epiis.mantenimiento_computadoras.dto.response.UsuarioResponseDTO;
import com.epiis.mantenimiento_computadoras.service.AuthService;

class AuthControllerTest {

    private AuthService authService;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        controller = new AuthController(authService);
    }

    @Test
    void iniciarSesion_correctamente() {
        LoginRequestDTO dto =
                new LoginRequestDTO("cliente@gmail.com", "12345678");

        UsuarioResponseDTO usuario = new UsuarioResponseDTO(
                1L, 3L, "CLIENTE", "Juan", "Perez",
                "cliente@gmail.com", true,
                LocalDateTime.now(), LocalDateTime.now()
        );

        AuthResponseDTO respuesta =
                new AuthResponseDTO("token123", "Bearer", usuario);

        when(authService.iniciarSesion(dto)).thenReturn(respuesta);

        var resultado = controller.iniciarSesion(dto);

        assertEquals(HttpStatus.OK, resultado.getStatusCode());
        assertNotNull(resultado.getBody());
        assertEquals(respuesta, resultado.getBody());

        verify(authService).iniciarSesion(dto);
    }

    @Test
    void iniciarSesion_credencialesIncorrectas() {
        LoginRequestDTO dto =
                new LoginRequestDTO("cliente@gmail.com", "incorrecta");

        when(authService.iniciarSesion(dto))
                .thenThrow(new BadCredentialsException("Credenciales incorrectas"));

        var resultado = controller.iniciarSesion(dto);

        assertEquals(HttpStatus.UNAUTHORIZED, resultado.getStatusCode());
        assertNotNull(resultado.getBody());
        verify(authService).iniciarSesion(dto);
    }

    @Test
    void registrarCliente_correctamente() {
        RegistroRequestDTO dto = new RegistroRequestDTO(
                "Juan", "Perez", "juan@gmail.com",
                "12345678", "987654321", "Abancay"
        );

        UsuarioResponseDTO usuario = new UsuarioResponseDTO(
                2L, 3L, "CLIENTE", "Juan", "Perez",
                "juan@gmail.com", true,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(authService.registrarCliente(dto)).thenReturn(usuario);

        var resultado = controller.registrarCliente(dto);

        assertEquals(HttpStatus.CREATED, resultado.getStatusCode());
        assertNotNull(resultado.getBody());
        assertEquals(usuario, resultado.getBody());

        verify(authService).registrarCliente(dto);
    }
}
