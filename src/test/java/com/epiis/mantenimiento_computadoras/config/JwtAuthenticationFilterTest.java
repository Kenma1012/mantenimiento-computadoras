
package com.epiis.mantenimiento_computadoras.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.epiis.mantenimiento_computadoras.service.JwtService;

class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private JwtAuthenticationFilter filter;
    private FilterChain filterChain;
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        filter = new JwtAuthenticationFilter(jwtService);
        filterChain = mock(FilterChain.class);
        response = mock(HttpServletResponse.class);

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void sinToken_continuaFiltro() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    @Test
    void conAutorizacionBasica_noProcesaToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic abc123");

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    @Test
    void tokenInvalido_noAutenticaUsuario() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-invalido");

        when(jwtService.validarToken("token-invalido"))
                .thenReturn(false);

        filter.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(jwtService).validarToken("token-invalido");
        verify(jwtService, never()).extraerCorreo(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void tokenValido_autenticaUsuario() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-valido");

        when(jwtService.validarToken("token-valido")).thenReturn(true);
        when(jwtService.extraerCorreo("token-valido"))
                .thenReturn("tecnico@gmail.com");
        when(jwtService.extraerRol("token-valido"))
                .thenReturn("TECNICO");

        filter.doFilter(request, response, filterChain);

        var autenticacion =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(autenticacion);
        assertEquals("tecnico@gmail.com", autenticacion.getPrincipal());
        assertTrue(
                autenticacion.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_TECNICO"))
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void usuarioYaAutenticado_noVuelveAAutenticar() throws Exception {
        var autenticacionExistente =
                new UsernamePasswordAuthenticationToken(
                        "admin@gmail.com", null
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacionExistente);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-valido");

        when(jwtService.validarToken("token-valido")).thenReturn(true);

        filter.doFilter(request, response, filterChain);

        assertSame(
                autenticacionExistente,
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(jwtService, never()).extraerCorreo(anyString());
        verify(jwtService, never()).extraerRol(anyString());
    }

    @Test
    void excepcionAlValidarToken_limpiaContexto() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-error");

        when(jwtService.validarToken("token-error"))
                .thenThrow(new RuntimeException("Token incorrecto"));

        filter.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }
}
