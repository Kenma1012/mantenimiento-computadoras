

package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.Usuario;
import com.epiis.mantenimiento_computadoras.repository.UsuarioRepository;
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
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void listarTodos_DebeRetornarUsuarios() {
        List<Usuario> usuarios = List.of(new Usuario(), new Usuario());
        when(usuarioRepository.findAll()).thenReturn(usuarios);

        List<Usuario> resultado = usuarioService.listarTodos();

        assertEquals(2, resultado.size());
        verify(usuarioRepository).findAll();
    }

    @Test
    void buscarPorId_CuandoExiste_DebeRetornarUsuario() {
        Usuario usuario = new Usuario();
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        Usuario resultado = usuarioService.buscarPorId(1L);

        assertSame(usuario, resultado);
    }

    @Test
    void buscarPorId_CuandoNoExiste_DebeLanzarExcepcion() {
        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> usuarioService.buscarPorId(99L)
        );

        assertEquals("Usuario no encontrado", excepcion.getMessage());
    }

    @Test
    void buscarPorCorreo_CuandoExiste_DebeRetornarUsuario() {
        Usuario usuario = new Usuario();
        when(usuarioRepository.findByCorreo("usuario@gmail.com"))
                .thenReturn(Optional.of(usuario));

        Usuario resultado =
                usuarioService.buscarPorCorreo("usuario@gmail.com");

        assertSame(usuario, resultado);
    }

    @Test
    void buscarPorCorreo_CuandoNoExiste_DebeLanzarExcepcion() {
        when(usuarioRepository.findByCorreo("inexistente@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> usuarioService.buscarPorCorreo("inexistente@gmail.com")
        );
    }

    @Test
    void buscarPorCorreoOpcional_DebeRetornarOptional() {
        Usuario usuario = new Usuario();
        when(usuarioRepository.findByCorreo("usuario@gmail.com"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                usuarioService.buscarPorCorreoOpcional("usuario@gmail.com");

        assertTrue(resultado.isPresent());
        assertSame(usuario, resultado.get());
    }

    @Test
    void existeCorreo_DebeRetornarVerdadero() {
        when(usuarioRepository.existsByCorreo("usuario@gmail.com"))
                .thenReturn(true);

        assertTrue(usuarioService.existeCorreo("usuario@gmail.com"));
    }

    @Test
    void guardar_DebeRetornarUsuarioGuardado() {
        Usuario usuario = new Usuario();
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        Usuario resultado = usuarioService.guardar(usuario);

        assertSame(usuario, resultado);
        verify(usuarioRepository).save(usuario);
    }
}
