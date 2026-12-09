package com.epiis.mantenimiento_computadoras.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.epiis.mantenimiento_computadoras.dto.request.EquipoRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.EquipoResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.CategoriaEquipo;
import com.epiis.mantenimiento_computadoras.entity.Cliente;
import com.epiis.mantenimiento_computadoras.entity.Equipo;
import com.epiis.mantenimiento_computadoras.service.ClienteService;
import com.epiis.mantenimiento_computadoras.service.EquipoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final EquipoService equipoService;
    private final ClienteService clienteService;

    public EquipoController(
            EquipoService equipoService,
            ClienteService clienteService) {

        this.equipoService = equipoService;
        this.clienteService = clienteService;
    }

    // Listar todos los equipos
    @GetMapping
    public ResponseEntity<List<EquipoResponseDTO>> listarTodos() {

        List<EquipoResponseDTO> equipos = equipoService.listarTodos()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(equipos);
    }

    // Buscar equipo por ID
    @GetMapping("/{id}")
    public ResponseEntity<EquipoResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                convertirDTO(equipoService.buscarPorId(id))
        );
    }

    // Listar equipos de un cliente por su ID
    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<EquipoResponseDTO>> listarPorCliente(
            @PathVariable Long idCliente) {

        List<EquipoResponseDTO> equipos = equipoService
                .listarPorCliente(idCliente)
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(equipos);
    }

    // Listar los equipos del cliente que inició sesión
    @GetMapping("/mis-equipos")
    public ResponseEntity<List<EquipoResponseDTO>> listarMisEquipos(
            Authentication authentication) {

        String correo = authentication.getName();

        Cliente cliente = clienteService.buscarPorCorreoUsuario(correo);

        List<EquipoResponseDTO> equipos = equipoService
                .listarPorCliente(cliente.getIdCliente())
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(equipos);
    }

    // Registrar un equipo
    @PostMapping
    public ResponseEntity<EquipoResponseDTO> registrar(
            @Valid @RequestBody EquipoRequestDTO dto) {

        Cliente cliente = new Cliente();
        cliente.setIdCliente(dto.idCliente());

        CategoriaEquipo categoria = new CategoriaEquipo();
        categoria.setIdCategoria(dto.idCategoria());

        Equipo equipo = new Equipo();
        equipo.setCliente(cliente);
        equipo.setCategoria(categoria);
        equipo.setMarca(dto.marca());
        equipo.setModelo(dto.modelo());
        equipo.setNumeroSerie(dto.numeroSerie());

        Equipo guardado = equipoService.guardar(equipo);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertirDTO(guardado));
    }

    // Eliminar un equipo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        equipoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }

    // Convertir entidad a DTO
    private EquipoResponseDTO convertirDTO(Equipo equipo) {

        return new EquipoResponseDTO(
                equipo.getIdEquipo(),
                equipo.getCliente().getIdCliente(),
                equipo.getCliente().getUsuario().getNombres() + " "
                        + equipo.getCliente().getUsuario().getApellidos(),
                equipo.getCategoria().getIdCategoria(),
                equipo.getCategoria().getNombre(),
                equipo.getMarca(),
                equipo.getModelo(),
                equipo.getNumeroSerie()
        );
    }
}
