package com.epiis.mantenimiento_computadoras.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.epiis.mantenimiento_computadoras.dto.request.TecnicoCrearRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.request.TecnicoRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.TecnicoResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.Tecnico;
import com.epiis.mantenimiento_computadoras.service.TecnicoService;
import com.epiis.mantenimiento_computadoras.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tecnicos")
public class TecnicoController {

    private final TecnicoService tecnicoService;
    private final UsuarioService usuarioService;

    public TecnicoController(TecnicoService tecnicoService,
                             UsuarioService usuarioService) {
        this.tecnicoService = tecnicoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<TecnicoResponseDTO>> listarTodos() {

        List<TecnicoResponseDTO> tecnicos = tecnicoService.listarTodos()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(tecnicos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TecnicoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(convertirDTO(tecnicoService.buscarPorId(id)));
    }

    // Convierte en técnico a un usuario que YA existe
    @PostMapping
    public ResponseEntity<TecnicoResponseDTO> registrar(
            @Valid @RequestBody TecnicoRequestDTO dto) {

        Tecnico tecnico = new Tecnico();
        tecnico.setUsuario(usuarioService.buscarPorId(dto.idUsuario()));
        tecnico.setEspecialidad(dto.especialidad());

        Tecnico guardado = tecnicoService.guardar(tecnico);

        return ResponseEntity.status(HttpStatus.CREATED).body(convertirDTO(guardado));
    }

    // NUEVO: crea la cuenta de usuario y el técnico en un solo paso
    @PostMapping("/registrar")
    public ResponseEntity<TecnicoResponseDTO> registrarConUsuario(
            @Valid @RequestBody TecnicoCrearRequestDTO dto) {


        Tecnico guardado = tecnicoService.crearConUsuario(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(convertirDTO(guardado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        tecnicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private TecnicoResponseDTO convertirDTO(Tecnico tecnico) {
        return new TecnicoResponseDTO(
                tecnico.getIdTecnico(),
                tecnico.getUsuario().getIdUsuario(),
                tecnico.getUsuario().getNombres(),
                tecnico.getUsuario().getApellidos(),
                tecnico.getUsuario().getCorreo(),
                tecnico.getEspecialidad()
        );
    }
}