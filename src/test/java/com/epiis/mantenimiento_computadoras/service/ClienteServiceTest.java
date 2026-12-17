
package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.Cliente;
import com.epiis.mantenimiento_computadoras.repository.ClienteRepository;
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
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void listarTodos_DebeRetornarClientes() {
        List<Cliente> clientes =
                List.of(new Cliente(), new Cliente());

        when(clienteRepository.findAll()).thenReturn(clientes);

        List<Cliente> resultado = clienteService.listarTodos();

        assertEquals(2, resultado.size());
    }

    @Test
    void buscarPorId_CuandoExiste_DebeRetornarCliente() {
        Cliente cliente = new Cliente();

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertSame(cliente, clienteService.buscarPorId(1L));
    }

    @Test
    void buscarPorId_CuandoNoExiste_DebeLanzarExcepcion() {
        when(clienteRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> clienteService.buscarPorId(99L)
        );

        assertEquals("Cliente no encontrado", excepcion.getMessage());
    }

    @Test
    void buscarPorIdUsuario_CuandoExiste_DebeRetornarCliente() {
        Cliente cliente = new Cliente();

        when(clienteRepository.findByUsuario_IdUsuario(1L))
                .thenReturn(Optional.of(cliente));

        assertSame(cliente, clienteService.buscarPorIdUsuario(1L));
    }

    @Test
    void buscarPorIdUsuario_CuandoNoExiste_DebeLanzarExcepcion() {
        when(clienteRepository.findByUsuario_IdUsuario(99L))
                .thenReturn(Optional.empty());

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> clienteService.buscarPorIdUsuario(99L)
        );

        assertEquals(
                "No existe un cliente asociado a este usuario",
                excepcion.getMessage()
        );
    }

    @Test
    void buscarPorCorreoUsuario_CuandoExiste_DebeRetornarCliente() {
        Cliente cliente = new Cliente();

        when(clienteRepository.findByUsuario_Correo("cliente@gmail.com"))
                .thenReturn(Optional.of(cliente));

        assertSame(
                cliente,
                clienteService.buscarPorCorreoUsuario("cliente@gmail.com")
        );
    }

    @Test
    void buscarPorCorreoUsuario_CuandoNoExiste_DebeLanzarExcepcion() {
        when(clienteRepository.findByUsuario_Correo("inexistente@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> clienteService.buscarPorCorreoUsuario("inexistente@gmail.com")
        );
    }

    @Test
    void guardar_DebeRetornarClienteGuardado() {
        Cliente cliente = new Cliente();

        when(clienteRepository.save(cliente)).thenReturn(cliente);

        assertSame(cliente, clienteService.guardar(cliente));

        verify(clienteRepository).save(cliente);
    }

    @Test
    void eliminar_CuandoExiste_DebeEliminarCliente() {
        Cliente cliente = new Cliente();

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        clienteService.eliminar(1L);

        verify(clienteRepository).delete(cliente);
    }

    @Test
    void eliminar_CuandoNoExiste_NoDebeEliminar() {
        when(clienteRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> clienteService.eliminar(99L)
        );

        verify(clienteRepository, never()).delete(any());
    }

    @Test
    void actualizarDatosFacturacion_ConDniValido_DebeActualizarCliente() {
        Cliente cliente = new Cliente();

        when(clienteRepository.findByUsuario_Correo("cliente@gmail.com"))
                .thenReturn(Optional.of(cliente));
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        Cliente resultado = clienteService.actualizarDatosFacturacion(
                "cliente@gmail.com",
                "DNI",
                "12345678",
                null,
                "Abancay"
        );

        assertSame(cliente, resultado);
        assertEquals("DNI", cliente.getTipoDocumento());
        assertEquals("12345678", cliente.getNumeroDocumento());
        assertEquals("Abancay", cliente.getDireccion());

        verify(clienteRepository).save(cliente);
    }

    @Test
    void actualizarDatosFacturacion_ConRucValido_DebeActualizarCliente() {
        Cliente cliente = new Cliente();

        when(clienteRepository.findByUsuario_Correo("cliente@gmail.com"))
                .thenReturn(Optional.of(cliente));
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        clienteService.actualizarDatosFacturacion(
                "cliente@gmail.com",
                "ruc",
                "20123456789",
                "Empresa de Servicios SAC",
                "Abancay"
        );

        assertEquals("RUC", cliente.getTipoDocumento());
        assertEquals("20123456789", cliente.getNumeroDocumento());
        assertEquals("Empresa de Servicios SAC", cliente.getRazonSocial());
    }

    @Test
    void actualizarDatosFacturacion_ConTipoDocumentoNulo_DebeLanzarExcepcion() {
        when(clienteRepository.findByUsuario_Correo("cliente@gmail.com"))
                .thenReturn(Optional.of(new Cliente()));

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> clienteService.actualizarDatosFacturacion(
                        "cliente@gmail.com", null, "12345678", null, null
                )
        );

        assertEquals(
                "El tipo de documento debe ser DNI o RUC",
                excepcion.getMessage()
        );
    }

    @Test
    void actualizarDatosFacturacion_ConTipoDocumentoInvalido_DebeLanzarExcepcion() {
        when(clienteRepository.findByUsuario_Correo("cliente@gmail.com"))
                .thenReturn(Optional.of(new Cliente()));

        assertThrows(
                RuntimeException.class,
                () -> clienteService.actualizarDatosFacturacion(
                        "cliente@gmail.com", "PASAPORTE", "12345678", null, null
                )
        );
    }

    @Test
    void actualizarDatosFacturacion_ConDniIncorrecto_DebeLanzarExcepcion() {
        when(clienteRepository.findByUsuario_Correo("cliente@gmail.com"))
                .thenReturn(Optional.of(new Cliente()));

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> clienteService.actualizarDatosFacturacion(
                        "cliente@gmail.com", "DNI", "1234", null, null
                )
        );

        assertEquals("El DNI debe contener 8 dígitos", excepcion.getMessage());
    }

    @Test
    void actualizarDatosFacturacion_ConRucIncorrecto_DebeLanzarExcepcion() {
        when(clienteRepository.findByUsuario_Correo("cliente@gmail.com"))
                .thenReturn(Optional.of(new Cliente()));

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> clienteService.actualizarDatosFacturacion(
                        "cliente@gmail.com", "RUC", "12345678", "Empresa", null
                )
        );

        assertEquals("El RUC debe contener 11 dígitos", excepcion.getMessage());
    }

    @Test
    void actualizarDatosFacturacion_ConRucSinRazonSocial_DebeLanzarExcepcion() {
        when(clienteRepository.findByUsuario_Correo("cliente@gmail.com"))
                .thenReturn(Optional.of(new Cliente()));

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> clienteService.actualizarDatosFacturacion(
                        "cliente@gmail.com", "RUC", "20123456789", " ", null
                )
        );

        assertEquals(
                "La razón social es obligatoria para el RUC",
                excepcion.getMessage()
        );
    }
}
