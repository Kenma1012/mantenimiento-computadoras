
package com.epiis.mantenimiento_computadoras.dto.response;

import java.time.LocalDateTime;

public record SolicitudMantenimientoResponseDTO(
    Long idSolicitud,
    Long idEquipo,
    String marcaEquipo,
    String modeloEquipo,
    String nombreCliente,
    Long idTecnico,
    String nombreTecnico,
    String titulo,
    String descripcion,
    String prioridad,
    String estado,
    LocalDateTime fechaSolicitud,
    LocalDateTime fechaAsignacion,
    LocalDateTime fechaFinalizacion
) {
}

