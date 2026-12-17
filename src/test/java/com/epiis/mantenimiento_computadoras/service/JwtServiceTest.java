package com.epiis.mantenimiento_computadoras.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Base64;

class JwtServiceTest {
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString(
                "clave-secreta-para-pruebas-jwt-de-32-bytes".getBytes());
        jwtService = new JwtService(secret, 3600000);
    }

    @Test
    void generarToken_debeCrearTokenNoVacio() {
        String token = jwtService.generarToken("ana@test.com", "CLIENTE");
        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void extraerCorreo_debeRetornarCorreoDelToken() {
        String token = jwtService.generarToken("ana@test.com", "CLIENTE");
        assertEquals("ana@test.com", jwtService.extraerCorreo(token));
    }

    @Test
    void extraerRol_debeRetornarRolDelToken() {
        String token = jwtService.generarToken("ana@test.com", "ADMIN");
        assertEquals("ADMIN", jwtService.extraerRol(token));
    }

    @Test
    void validarToken_tokenCorrectoRetornaTrue() {
        String token = jwtService.generarToken("ana@test.com", "CLIENTE");
        assertTrue(jwtService.validarToken(token));
    }

    @Test
    void validarToken_tokenInvalidoRetornaFalse() {
        assertFalse(jwtService.validarToken("token.invalido"));
    }
}
