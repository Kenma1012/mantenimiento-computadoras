package com.epiis.mantenimiento_computadoras.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.epiis.mantenimiento_computadoras.dto.request.SolicitudMantenimientoRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.SolicitudMantenimientoResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.Cliente;
import com.epiis.mantenimiento_computadoras.entity.Equipo;
import com.epiis.mantenimiento_computadoras.entity.SolicitudMantenimiento;
import com.epiis.mantenimiento_computadoras.service.ClienteService;
import com.epiis.mantenimiento_computadoras.service.SolicitudMantenimientoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudMantenimientoController {

    private final SolicitudMantenimientoService solicitudService;
    private final ClienteService clienteService;

    public SolicitudMantenimientoController(
            SolicitudMantenimientoService solicitudService,
            ClienteService clienteService) {
        this.solicitudService = solicitudService;
        this.clienteService = clienteService;
    }

    @GetMapping
    public ResponseEntity<List<SolicitudMantenimientoResponseDTO>> listarTodas() {
        List<SolicitudMantenimientoResponseDTO> solicitudes = solicitudService.listarTodas()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(solicitudes);
    }

    // NUEVO: solicitudes del cliente que inició sesión
    @GetMapping("/mis-solicitudes")
    public ResponseEntity<List<SolicitudMantenimientoResponseDTO>> listarMisSolicitudes(
            Authentication authentication) {
    	

        // El correo sale del token JWT: el cliente no puede "pedir" las de otro
        Cliente cliente = clienteService
                .buscarPorCorreoUsuario(authentication.getName());

        List<SolicitudMantenimientoResponseDTO> solicitudes =
                solicitudService.listarPorCliente(cliente.getIdCliente())
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(solicitudes);
    }
    
 // Consultar las solicitudes asignadas al técnico autenticado
    @GetMapping("/mis-asignadas")
    public ResponseEntity<List<SolicitudMantenimientoResponseDTO>> listarMisAsignadas(
            Authentication authentication) {

        List<SolicitudMantenimientoResponseDTO> solicitudes =
                solicitudService.listarMisSolicitudesAsignadas(
                        authentication.getName()
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(solicitudes);
    }

    // Iniciar una solicitud asignada al técnico autenticado
    @PatchMapping("/{id}/iniciar")
    public ResponseEntity<SolicitudMantenimientoResponseDTO> iniciarSolicitud(
            @PathVariable Long id,
            Authentication authentication) {

        SolicitudMantenimiento solicitud =
                solicitudService.iniciarSolicitud(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(convertirDTO(solicitud));
    }
    
 // Finalizar una solicitud en proceso del técnico autenticado
    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<SolicitudMantenimientoResponseDTO> finalizarSolicitud(
            @PathVariable Long id,
            Authentication authentication) {

        SolicitudMantenimiento solicitud =
                solicitudService.finalizarSolicitud(id, authentication.getName());

        return ResponseEntity.ok(convertirDTO(solicitud));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudMantenimientoResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(convertirDTO(solicitudService.buscarPorId(id)));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<SolicitudMantenimientoResponseDTO>> listarPorEstado(
            @PathVariable String estado) {

        List<SolicitudMantenimientoResponseDTO> solicitudes =
                solicitudService.listarPorEstado(estado)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(solicitudes);
    }

    @GetMapping("/tecnico/{idTecnico}")
    public ResponseEntity<List<SolicitudMantenimientoResponseDTO>> listarPorTecnico(
            @PathVariable Long idTecnico) {

        List<SolicitudMantenimientoResponseDTO> solicitudes =
                solicitudService.listarPorTecnico(idTecnico)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(solicitudes);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<SolicitudMantenimientoResponseDTO>> buscarConFiltros(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String prioridad,
            @RequestParam(required = false) Long idTecnico,
            @RequestParam(required = false) String titulo) {

        List<SolicitudMantenimientoResponseDTO> solicitudes =
                solicitudService.buscarConFiltros(
                        estado,
                        prioridad,
                        idTecnico,
                        titulo
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(solicitudes);
    }

    // MODIFICADO: ahora lo usa el CLIENTE y se valida que el equipo sea suyo
    @PostMapping
    public ResponseEntity<SolicitudMantenimientoResponseDTO> registrar(
            @Valid @RequestBody SolicitudMantenimientoRequestDTO dto,
            Authentication authentication) {

        Cliente cliente = clienteService
                .buscarPorCorreoUsuario(authentication.getName());

        Equipo equipo = new Equipo();
        equipo.setIdEquipo(dto.idEquipo());

        SolicitudMantenimiento solicitud = new SolicitudMantenimiento();
        solicitud.setEquipo(equipo);
        solicitud.setTitulo(dto.titulo());
        solicitud.setDescripcion(dto.descripcion());
        // Si no envían prioridad, usar MEDIA (antes quedaba en null)
        solicitud.setPrioridad(
                dto.prioridad() != null ? dto.prioridad() : "MEDIA");
        solicitud.setEstado("PENDIENTE");

        SolicitudMantenimiento guardada =
                solicitudService.guardarParaCliente(
                        cliente.getIdCliente(), solicitud);

        return ResponseEntity.status(HttpStatus.CREATED).body(convertirDTO(guardada));
    }

    @PatchMapping("/{id}/asignar-tecnico/{idTecnico}")
    public ResponseEntity<SolicitudMantenimientoResponseDTO> asignarTecnico(
            @PathVariable Long id,
            @PathVariable Long idTecnico) {

        SolicitudMantenimiento actualizada =
                solicitudService.asignarTecnico(id, idTecnico);

        return ResponseEntity.ok(convertirDTO(actualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        solicitudService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private SolicitudMantenimientoResponseDTO convertirDTO(
            SolicitudMantenimiento solicitud) {

        Long idTecnico = null;
        String nombreTecnico = null;

        if (solicitud.getTecnico() != null) {
            idTecnico = solicitud.getTecnico().getIdTecnico();
            nombreTecnico = solicitud.getTecnico().getUsuario().getNombres() + " "
                    + solicitud.getTecnico().getUsuario().getApellidos();
        }

        return new SolicitudMantenimientoResponseDTO(
                solicitud.getIdSolicitud(),
                solicitud.getEquipo().getIdEquipo(),
                solicitud.getEquipo().getMarca(),
                solicitud.getEquipo().getModelo(),
                solicitud.getEquipo().getCliente().getUsuario().getNombres() + " "
                        + solicitud.getEquipo().getCliente().getUsuario().getApellidos(),
                idTecnico,
                nombreTecnico,
                solicitud.getTitulo(),
                solicitud.getDescripcion(),
                solicitud.getPrioridad(),
                solicitud.getEstado(),
                solicitud.getFechaSolicitud(),
                solicitud.getFechaAsignacion(),
                solicitud.getFechaFinalizacion()
        );
    }
}