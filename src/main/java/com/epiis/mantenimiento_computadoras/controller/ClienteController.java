
package com.epiis.mantenimiento_computadoras.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.epiis.mantenimiento_computadoras.dto.request.ClienteRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.ClienteResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.Cliente;
import com.epiis.mantenimiento_computadoras.service.ClienteService;
import com.epiis.mantenimiento_computadoras.service.UsuarioService;
import org.springframework.security.core.Authentication;
import com.epiis.mantenimiento_computadoras.dto.request.ClienteFacturacionRequestDTO;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final UsuarioService usuarioService;

    public ClienteController(
            ClienteService clienteService,
            UsuarioService usuarioService) {
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> listarTodos() {
        List<ClienteResponseDTO> clientes = clienteService.listarTodos()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                convertirDTO(clienteService.buscarPorId(id)));
    }

    // NUEVO: buscar cliente mediante el ID de su usuario
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<ClienteResponseDTO> buscarPorUsuario(
            @PathVariable Long idUsuario) {

        Cliente cliente = clienteService.buscarPorIdUsuario(idUsuario);

        return ResponseEntity.ok(convertirDTO(cliente));
    }

    @PostMapping
    public ResponseEntity<ClienteResponseDTO> registrar(
            @Valid @RequestBody ClienteRequestDTO dto) {

        Cliente cliente = new Cliente();
        cliente.setUsuario(usuarioService.buscarPorId(dto.idUsuario()));
        cliente.setTelefono(dto.telefono());
        cliente.setDireccion(dto.direccion());

        Cliente guardado = clienteService.guardar(cliente);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirDTO(guardado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private ClienteResponseDTO convertirDTO(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getIdCliente(),
                cliente.getUsuario().getIdUsuario(),
                cliente.getUsuario().getNombres(),
                cliente.getUsuario().getApellidos(),
                cliente.getUsuario().getCorreo(),
                cliente.getTelefono(),
                cliente.getDireccion(),
                cliente.getTipoDocumento(),
                cliente.getNumeroDocumento(),
                cliente.getRazonSocial()
        );
    }
    
    @PutMapping("/mi-perfil/facturacion")
    public ResponseEntity<ClienteResponseDTO> actualizarDatosFacturacion(
            @Valid @RequestBody ClienteFacturacionRequestDTO dto,
            Authentication authentication) {

        Cliente actualizado = clienteService.actualizarDatosFacturacion(
                authentication.getName(),
                dto.tipoDocumento(),
                dto.numeroDocumento(),
                dto.razonSocial(),
                dto.direccion()
        );

        return ResponseEntity.ok(convertirDTO(actualizado));
    }
    @GetMapping("/mi-perfil")
    public ResponseEntity<ClienteResponseDTO> miPerfil(
            Authentication authentication) {

        String correo = authentication.getName();

        Cliente cliente = clienteService.buscarPorCorreoUsuario(correo);

        return ResponseEntity.ok(convertirDTO(cliente));
    }
}
