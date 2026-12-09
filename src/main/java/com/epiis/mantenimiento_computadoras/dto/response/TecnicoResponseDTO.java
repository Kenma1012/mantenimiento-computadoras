
package com.epiis.mantenimiento_computadoras.dto.response;

public record TecnicoResponseDTO(
    Long idTecnico,
    Long idUsuario,
    String nombres,
    String apellidos,
    String correo,
    String especialidad
) {
}
