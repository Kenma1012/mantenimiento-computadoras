
package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.dto.request.LoginRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.request.RegistroRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.AuthResponseDTO;
import com.epiis.mantenimiento_computadoras.dto.response.UsuarioResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.Cliente;
import com.epiis.mantenimiento_computadoras.entity.Rol;
import com.epiis.mantenimiento_computadoras.entity.Usuario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private ClienteService clienteService;

    @Mock
    private RolService rolService;

    @InjectMocks
    private AuthService service;

    private Usuario usuario;
    private Rol rol;

    @BeforeEach
    void setUp() {
        rol = new Rol();
        rol.setIdRol(2L);
        rol.setNombre("CLIENTE");

        usuario = new Usuario();
        usuario.setIdUsuario(1L);
        usuario.setNombres("Juan");
        usuario.setApellidos("Perez");
        usuario.setCorreo("juan@gmail.com");
        usuario.setPasswordHash("password-cifrado");
        usuario.setActivo(true);
        usuario.setRol(rol);
    }

    @Test
    void iniciarSesionCorrectamente() {
        LoginRequestDTO dto =
                new LoginRequestDTO("juan@gmail.com", "12345678");

        when(usuarioService.buscarPorCorreoOpcional("juan@gmail.com"))
                .thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("12345678", "password-cifrado"))
                .thenReturn(true);
        when(jwtService.generarToken("juan@gmail.com", "CLIENTE"))
                .thenReturn("token-prueba");

        AuthResponseDTO resultado = service.iniciarSesion(dto);

        assertNotNull(resultado);
        assertEquals("token-prueba", resultado.token());
        assertEquals("Bearer", resultado.tipo());
        assertNotNull(resultado.usuario());
        assertEquals("juan@gmail.com", resultado.usuario().correo());
        assertEquals("CLIENTE", resultado.usuario().nombreRol());

        verify(jwtService).generarToken("juan@gmail.com", "CLIENTE");
    }

    @Test
    void iniciarSesionConCorreoInexistente() {
        LoginRequestDTO dto =
                new LoginRequestDTO("noexiste@gmail.com", "12345678");

        when(usuarioService.buscarPorCorreoOpcional("noexiste@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> service.iniciarSesion(dto)
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generarToken(anyString(), anyString());
    }

    @Test
    void iniciarSesionConUsuarioDesactivado() {
        usuario.setActivo(false);

        LoginRequestDTO dto =
                new LoginRequestDTO("juan@gmail.com", "12345678");

        when(usuarioService.buscarPorCorreoOpcional("juan@gmail.com"))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                DisabledException.class,
                () -> service.iniciarSesion(dto)
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generarToken(anyString(), anyString());
    }

    @Test
    void iniciarSesionConContrasenaIncorrecta() {
        LoginRequestDTO dto =
                new LoginRequestDTO("juan@gmail.com", "incorrecta");

        when(usuarioService.buscarPorCorreoOpcional("juan@gmail.com"))
                .thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("incorrecta", "password-cifrado"))
                .thenReturn(false);

        assertThrows(
                BadCredentialsException.class,
                () -> service.iniciarSesion(dto)
        );

        verify(jwtService, never()).generarToken(anyString(), anyString());
    }

    @Test
    void registrarClienteCorrectamente() {
        RegistroRequestDTO dto = new RegistroRequestDTO(
                "Maria",
                "Lopez",
                "maria@gmail.com",
                "12345678",
                "987654321",
                "Abancay"
        );

        when(usuarioService.existeCorreo("maria@gmail.com"))
                .thenReturn(false);
        when(rolService.buscarPorNombre("CLIENTE"))
                .thenReturn(rol);
        when(passwordEncoder.encode("12345678"))
                .thenReturn("password-cifrado");

        when(usuarioService.guardar(any(Usuario.class)))
                .thenAnswer(invocation -> {
                    Usuario nuevo = invocation.getArgument(0);
                    nuevo.setIdUsuario(5L);
                    return nuevo;
                });

        when(clienteService.guardar(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponseDTO resultado = service.registrarCliente(dto);

        assertNotNull(resultado);
        assertEquals(5L, resultado.idUsuario());
        assertEquals(2L, resultado.idRol());
        assertEquals("CLIENTE", resultado.nombreRol());
        assertEquals("Maria", resultado.nombres());
        assertEquals("Lopez", resultado.apellidos());
        assertEquals("maria@gmail.com", resultado.correo());
        assertTrue(resultado.activo());

        verify(passwordEncoder).encode("12345678");
        verify(usuarioService).guardar(any(Usuario.class));
        verify(clienteService).guardar(any(Cliente.class));
    }

    @Test
    void registrarClienteConCorreoDuplicado() {
        RegistroRequestDTO dto = new RegistroRequestDTO(
                "Maria",
                "Lopez",
                "maria@gmail.com",
                "12345678",
                "987654321",
                "Abancay"
        );

        when(usuarioService.existeCorreo("maria@gmail.com"))
                .thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.registrarCliente(dto)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());

        verify(rolService, never()).buscarPorNombre(anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(usuarioService, never()).guardar(any(Usuario.class));
        verify(clienteService, never()).guardar(any(Cliente.class));
    }
}
