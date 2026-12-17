
package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.CategoriaEquipo;
import com.epiis.mantenimiento_computadoras.entity.Cliente;
import com.epiis.mantenimiento_computadoras.entity.Equipo;
import com.epiis.mantenimiento_computadoras.repository.CategoriaEquipoRepository;
import com.epiis.mantenimiento_computadoras.repository.ClienteRepository;
import com.epiis.mantenimiento_computadoras.repository.EquipoRepository;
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
class EquipoServiceTest {

    @Mock
    private EquipoRepository equipoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private CategoriaEquipoRepository categoriaRepository;

    @InjectMocks
    private EquipoService equipoService;

    @Test
    void listarTodos_DebeRetornarEquipos() {
        List<Equipo> equipos = List.of(new Equipo(), new Equipo());

        when(equipoRepository.findAll()).thenReturn(equipos);

        List<Equipo> resultado = equipoService.listarTodos();

        assertEquals(2, resultado.size());
    }

    @Test
    void buscarPorId_CuandoExiste_DebeRetornarEquipo() {
        Equipo equipo = new Equipo();

        when(equipoRepository.findById(1L))
                .thenReturn(Optional.of(equipo));

        assertSame(equipo, equipoService.buscarPorId(1L));
    }

    @Test
    void buscarPorId_CuandoNoExiste_DebeLanzarExcepcion() {
        when(equipoRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> equipoService.buscarPorId(99L)
        );

        assertEquals("Equipo no encontrado", excepcion.getMessage());
    }

    @Test
    void listarPorCliente_DebeRetornarEquiposDelCliente() {
        List<Equipo> equipos = List.of(new Equipo());

        when(equipoRepository.findByClienteIdCliente(1L))
                .thenReturn(equipos);

        List<Equipo> resultado = equipoService.listarPorCliente(1L);

        assertEquals(1, resultado.size());
        verify(equipoRepository).findByClienteIdCliente(1L);
    }

    @Test
    void guardar_SinCliente_DebeLanzarExcepcion() {
        Equipo equipo = new Equipo();

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> equipoService.guardar(equipo)
        );

        assertEquals("Debe especificar un cliente", excepcion.getMessage());
        verify(equipoRepository, never()).save(any());
    }

    @Test
    void guardar_SinIdCliente_DebeLanzarExcepcion() {
        Equipo equipo = new Equipo();
        equipo.setCliente(new Cliente());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> equipoService.guardar(equipo)
        );

        assertEquals("Debe especificar un cliente", excepcion.getMessage());
    }

    @Test
    void guardar_SinCategoria_DebeLanzarExcepcion() {
        Equipo equipo = new Equipo();

        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);
        equipo.setCliente(cliente);

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> equipoService.guardar(equipo)
        );

        assertEquals("Debe especificar una categoría", excepcion.getMessage());
    }

    @Test
    void guardar_SinIdCategoria_DebeLanzarExcepcion() {
        Equipo equipo = new Equipo();

        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);

        equipo.setCliente(cliente);
        equipo.setCategoria(new CategoriaEquipo());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> equipoService.guardar(equipo)
        );

        assertEquals("Debe especificar una categoría", excepcion.getMessage());
    }

    @Test
    void guardar_ConClienteInexistente_DebeLanzarExcepcion() {
        Equipo equipo = crearEquipoValido();

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> equipoService.guardar(equipo)
        );

        assertEquals("Cliente no encontrado", excepcion.getMessage());
    }

    @Test
    void guardar_ConCategoriaInexistente_DebeLanzarExcepcion() {
        Equipo equipo = crearEquipoValido();

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(equipo.getCliente()));

        when(categoriaRepository.findById(2L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> equipoService.guardar(equipo)
        );

        assertEquals("Categoría no encontrada", excepcion.getMessage());
    }

    @Test
    void guardar_ConDatosValidos_DebeGuardarEquipo() {
        Equipo equipo = crearEquipoValido();

        Cliente clienteGuardado = new Cliente();
        clienteGuardado.setIdCliente(1L);

        CategoriaEquipo categoriaGuardada = new CategoriaEquipo();
        categoriaGuardada.setIdCategoria(2L);

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(clienteGuardado));

        when(categoriaRepository.findById(2L))
                .thenReturn(Optional.of(categoriaGuardada));

        when(equipoRepository.save(equipo)).thenReturn(equipo);

        Equipo resultado = equipoService.guardar(equipo);

        assertSame(equipo, resultado);
        assertSame(clienteGuardado, resultado.getCliente());
        assertSame(categoriaGuardada, resultado.getCategoria());

        verify(equipoRepository).save(equipo);
    }

    @Test
    void eliminar_CuandoExiste_DebeEliminarEquipo() {
        Equipo equipo = new Equipo();

        when(equipoRepository.findById(1L))
                .thenReturn(Optional.of(equipo));

        equipoService.eliminar(1L);

        verify(equipoRepository).delete(equipo);
    }

    @Test
    void eliminar_CuandoNoExiste_NoDebeEliminar() {
        when(equipoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> equipoService.eliminar(99L)
        );

        verify(equipoRepository, never()).delete(any());
    }

    private Equipo crearEquipoValido() {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);

        CategoriaEquipo categoria = new CategoriaEquipo();
        categoria.setIdCategoria(2L);

        Equipo equipo = new Equipo();
        equipo.setCliente(cliente);
        equipo.setCategoria(categoria);

        return equipo;
    }
}
