
package com.epiis.mantenimiento_computadoras.dto.response;

import java.time.LocalDateTime;

public record RegistroMantenimientoResponseDTO(
    Long idRegistro,
    Long idSolicitud,
    Long idTecnico,
    String nombreTecnico,
    String diagnostico,
    String trabajoRealizado,
    String recomendaciones,
    LocalDateTime fechaRegistro
) {
}
