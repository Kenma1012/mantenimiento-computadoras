package com.epiis.mantenimiento_computadoras.controller;

import com.epiis.mantenimiento_computadoras.dto.request.ClienteFacturacionRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.request.ClienteRequestDTO;
import com.epiis.mantenimiento_computadoras.entity.Cliente;
import com.epiis.mantenimiento_computadoras.entity.Usuario;
import com.epiis.mantenimiento_computadoras.service.ClienteService;
import com.epiis.mantenimiento_computadoras.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {
    @Mock ClienteService clienteService;
    @Mock UsuarioService usuarioService;
    @Mock Authentication authentication;
    @InjectMocks ClienteController controller;

    private Cliente cliente(Long id) {
        Usuario u = new Usuario(); u.setIdUsuario(10L); u.setNombres("María");
        u.setApellidos("López"); u.setCorreo("maria@test.com");
        Cliente c = new Cliente(); c.setIdCliente(id); c.setUsuario(u);
        c.setTelefono("987654321"); c.setDireccion("Abancay");
        c.setTipoDocumento("DNI"); c.setNumeroDocumento("12345678"); c.setRazonSocial("María López");
        return c;
    }

    @Test void listarTodos_retornaClientes() {
        when(clienteService.listarTodos()).thenReturn(List.of(cliente(1L), cliente(2L)));
        var r = controller.listarTodos();
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(2, r.getBody().size());
        assertEquals("maria@test.com", r.getBody().get(0).correo());
        verify(clienteService).listarTodos();
    }

    @Test void listarTodos_listaVacia() {
        when(clienteService.listarTodos()).thenReturn(List.of());
        assertTrue(controller.listarTodos().getBody().isEmpty());
    }

    @Test void buscarPorId_retornaCliente() {
        when(clienteService.buscarPorId(1L)).thenReturn(cliente(1L));
        var r = controller.buscarPorId(1L);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(1L, r.getBody().idCliente());
        assertEquals("12345678", r.getBody().numeroDocumento());
    }

    @Test void buscarPorUsuario_retornaCliente() {
        when(clienteService.buscarPorIdUsuario(10L)).thenReturn(cliente(1L));
        var r = controller.buscarPorUsuario(10L);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(10L, r.getBody().idUsuario());
        verify(clienteService).buscarPorIdUsuario(10L);
    }

    @Test void registrar_retornaCreated() {
        when(usuarioService.buscarPorId(10L)).thenReturn(cliente(1L).getUsuario());
        when(clienteService.guardar(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0); c.setIdCliente(5L); return c;
        });
        var r = controller.registrar(new ClienteRequestDTO(10L, "987654321", "Abancay"));
        assertEquals(HttpStatus.CREATED, r.getStatusCode());
        assertEquals(5L, r.getBody().idCliente());
        assertEquals("Abancay", r.getBody().direccion());
        verify(usuarioService).buscarPorId(10L);
    }

    @Test void eliminar_retornaNoContent() {
        doNothing().when(clienteService).eliminar(1L);
        var r = controller.eliminar(1L);
        assertEquals(HttpStatus.NO_CONTENT, r.getStatusCode());
        verify(clienteService).eliminar(1L);
    }

    @Test void miPerfil_retornaPerfilAutenticado() {
        when(authentication.getName()).thenReturn("maria@test.com");
        when(clienteService.buscarPorCorreoUsuario("maria@test.com")).thenReturn(cliente(1L));
        var r = controller.miPerfil(authentication);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals("maria@test.com", r.getBody().correo());
        verify(clienteService).buscarPorCorreoUsuario("maria@test.com");
    }


@Test
void actualizarDatosFacturacion_retornaClienteActualizado() {
    when(authentication.getName()).thenReturn("maria@test.com");

    Cliente actualizado = cliente(1L);
    actualizado.setTipoDocumento("RUC");
    actualizado.setNumeroDocumento("20123456789");
    actualizado.setRazonSocial("Empresa SAC");
    actualizado.setDireccion("Abancay");

    when(clienteService.actualizarDatosFacturacion(
            eq("maria@test.com"),
            anyString(),
            anyString(),
            anyString(),
            anyString()
    )).thenReturn(actualizado);

    var dto = new ClienteFacturacionRequestDTO(
            "RUC",
            "20123456789",
            "Empresa SAC",
            "Abancay"
    );

    var respuesta = controller.actualizarDatosFacturacion(
            dto, authentication
    );

    assertEquals(HttpStatus.OK, respuesta.getStatusCode());
    assertEquals("RUC", respuesta.getBody().tipoDocumento());
    assertEquals("20123456789", respuesta.getBody().numeroDocumento());
    assertEquals("Empresa SAC", respuesta.getBody().razonSocial());

    verify(clienteService).actualizarDatosFacturacion(
            "maria@test.com",
            "RUC",
            "20123456789",
            "Empresa SAC",
            "Abancay"
    );
}
}
