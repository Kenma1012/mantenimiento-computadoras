package com.epiis.mantenimiento_computadoras.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.epiis.mantenimiento_computadoras.dto.request.RegistroMantenimientoRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.RegistroMantenimientoResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.RegistroMantenimiento;
import com.epiis.mantenimiento_computadoras.service.RegistroMantenimientoService;
import org.springframework.security.core.Authentication;


import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/registros-mantenimiento")
public class RegistroMantenimientoController {

    private final RegistroMantenimientoService registroService;

    public RegistroMantenimientoController(
            RegistroMantenimientoService registroService) {
        this.registroService = registroService;
    }

    @GetMapping
    public ResponseEntity<List<RegistroMantenimientoResponseDTO>> listarTodos() {
        List<RegistroMantenimientoResponseDTO> registros = registroService.listarTodos()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(registros);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistroMantenimientoResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(convertirDTO(registroService.buscarPorId(id)));
    }

    @GetMapping("/solicitud/{idSolicitud}")
    public ResponseEntity<List<RegistroMantenimientoResponseDTO>> listarPorSolicitud(
            @PathVariable Long idSolicitud) {

        List<RegistroMantenimientoResponseDTO> registros =
                registroService.listarPorSolicitud(idSolicitud)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(registros);
    }

    @GetMapping("/tecnico/{idTecnico}")
    public ResponseEntity<List<RegistroMantenimientoResponseDTO>> listarPorTecnico(
            @PathVariable Long idTecnico) {

        List<RegistroMantenimientoResponseDTO> registros =
                registroService.listarPorTecnico(idTecnico)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(registros);
    }

    @PostMapping
    public ResponseEntity<RegistroMantenimientoResponseDTO> registrar(
            @Valid @RequestBody RegistroMantenimientoRequestDTO dto,
            Authentication authentication) {

        RegistroMantenimiento registro = new RegistroMantenimiento();
        registro.setDiagnostico(dto.diagnostico());
        registro.setTrabajoRealizado(dto.trabajoRealizado());
        registro.setRecomendaciones(dto.recomendaciones());

        RegistroMantenimiento guardado = registroService.guardarComoTecnico(
                authentication.getName(), dto.idSolicitud(), registro);

        return ResponseEntity.status(HttpStatus.CREATED).body(convertirDTO(guardado));
    }
  
    private RegistroMantenimientoResponseDTO convertirDTO(
            RegistroMantenimiento registro) {

        return new RegistroMantenimientoResponseDTO(
                registro.getIdRegistro(),
                registro.getSolicitud().getIdSolicitud(),
                registro.getTecnico().getIdTecnico(),
                registro.getTecnico().getUsuario().getNombres() + " "
                        + registro.getTecnico().getUsuario().getApellidos(),
                registro.getDiagnostico(),
                registro.getTrabajoRealizado(),
                registro.getRecomendaciones(),
                registro.getFechaRegistro()
        );
    }
}