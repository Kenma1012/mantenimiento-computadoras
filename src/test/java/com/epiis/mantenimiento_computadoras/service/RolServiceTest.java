
package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.Rol;
import com.epiis.mantenimiento_computadoras.repository.RolRepository;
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
class RolServiceTest {

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private RolService rolService;

    @Test
    void listarTodos_DebeRetornarListaDeRoles() {
        List<Rol> roles = List.of(new Rol(), new Rol());

        when(rolRepository.findAll()).thenReturn(roles);

        List<Rol> resultado = rolService.listarTodos();

        assertEquals(2, resultado.size());
        verify(rolRepository).findAll();
    }

    @Test
    void buscarPorId_CuandoExiste_DebeRetornarRol() {
        Rol rol = new Rol();

        when(rolRepository.findById(1L))
                .thenReturn(Optional.of(rol));

        Rol resultado = rolService.buscarPorId(1L);

        assertSame(rol, resultado);
    }

    @Test
    void buscarPorId_CuandoNoExiste_DebeLanzarExcepcion() {
        when(rolRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> rolService.buscarPorId(99L)
        );

        assertEquals("Rol no encontrado", excepcion.getMessage());
    }

    @Test
    void buscarPorNombre_CuandoExiste_DebeRetornarRol() {
        Rol rol = new Rol();

        when(rolRepository.findByNombre("ADMIN"))
                .thenReturn(Optional.of(rol));

        Rol resultado = rolService.buscarPorNombre("ADMIN");

        assertSame(rol, resultado);
    }

    @Test
    void buscarPorNombre_CuandoNoExiste_DebeLanzarExcepcion() {
        when(rolRepository.findByNombre("INEXISTENTE"))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> rolService.buscarPorNombre("INEXISTENTE")
        );

        assertEquals("Rol no encontrado", excepcion.getMessage());
    }
}
