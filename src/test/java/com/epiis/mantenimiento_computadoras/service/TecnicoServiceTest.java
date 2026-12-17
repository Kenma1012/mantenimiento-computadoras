
package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.dto.request.TecnicoCrearRequestDTO;
import com.epiis.mantenimiento_computadoras.entity.Rol;
import com.epiis.mantenimiento_computadoras.entity.Tecnico;
import com.epiis.mantenimiento_computadoras.entity.Usuario;
import com.epiis.mantenimiento_computadoras.repository.TecnicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TecnicoServiceTest {

    @Mock
    private TecnicoRepository tecnicoRepository;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private RolService rolService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private TecnicoService tecnicoService;

    @Test
    void listarTodos_DebeRetornarTecnicos() {
        when(tecnicoRepository.findAll())
                .thenReturn(List.of(new Tecnico(), new Tecnico()));

        assertEquals(2, tecnicoService.listarTodos().size());
    }

    @Test
    void buscarPorId_CuandoExiste_DebeRetornarTecnico() {
        Tecnico tecnico = new Tecnico();

        when(tecnicoRepository.findById(1L))
                .thenReturn(Optional.of(tecnico));

        assertSame(tecnico, tecnicoService.buscarPorId(1L));
    }

    @Test
    void buscarPorId_CuandoNoExiste_DebeLanzarExcepcion() {
        when(tecnicoRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> tecnicoService.buscarPorId(99L)
        );

        assertEquals("Técnico no encontrado", excepcion.getMessage());
    }

    @Test
    void guardar_DebeGuardarTecnico() {
        Tecnico tecnico = new Tecnico();

        when(tecnicoRepository.save(tecnico)).thenReturn(tecnico);

        assertSame(tecnico, tecnicoService.guardar(tecnico));

        verify(tecnicoRepository).save(tecnico);
    }

    @Test
    void crearConUsuario_CuandoCorreoExiste_DebeLanzarExcepcion() {
        TecnicoCrearRequestDTO dto = crearDTO();

        when(usuarioService.existeCorreo(dto.correo()))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> tecnicoService.crearConUsuario(dto)
        );

        verify(rolService, never()).buscarPorNombre(anyString());
        verify(tecnicoRepository, never()).save(any());
    }

    @Test
    void crearConUsuario_ConDatosValidos_DebeCrearTecnico() {
        TecnicoCrearRequestDTO dto = crearDTO();

        Rol rol = new Rol();
        Usuario usuarioGuardado = new Usuario();

        when(usuarioService.existeCorreo(dto.correo()))
                .thenReturn(false);
        when(rolService.buscarPorNombre("TECNICO"))
                .thenReturn(rol);
        when(passwordEncoder.encode(dto.password()))
                .thenReturn("password-encriptado");
        when(usuarioService.guardar(any(Usuario.class)))
                .thenReturn(usuarioGuardado);

        Tecnico tecnicoGuardado = new Tecnico();
        when(tecnicoRepository.save(any(Tecnico.class)))
                .thenReturn(tecnicoGuardado);

        Tecnico resultado = tecnicoService.crearConUsuario(dto);

        assertSame(tecnicoGuardado, resultado);

        verify(passwordEncoder).encode(dto.password());
        verify(usuarioService).guardar(argThat(usuario ->
                usuario.getCorreo().equals(dto.correo())
                        && usuario.getPasswordHash().equals("password-encriptado")
                        && usuario.getRol() == rol
                        && usuario.getActivo()
        ));

        verify(tecnicoRepository).save(argThat(tecnico ->
                tecnico.getUsuario() == usuarioGuardado
                        && tecnico.getEspecialidad().equals(dto.especialidad())
        ));
    }

    @Test
    void eliminar_CuandoExiste_DebeEliminarTecnico() {
        Tecnico tecnico = new Tecnico();

        when(tecnicoRepository.findById(1L))
                .thenReturn(Optional.of(tecnico));

        tecnicoService.eliminar(1L);

        verify(tecnicoRepository).delete(tecnico);
    }

    @Test
    void eliminar_CuandoNoExiste_NoDebeEliminar() {
        when(tecnicoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> tecnicoService.eliminar(99L)
        );

        verify(tecnicoRepository, never()).delete(any());
    }

    private TecnicoCrearRequestDTO crearDTO() {
        return new TecnicoCrearRequestDTO(
                "Juan",
                "Pérez",
                "juan@gmail.com",
                "123456",
                "Hardware"
        );
    }
}
