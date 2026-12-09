
package com.epiis.mantenimiento_computadoras.dto.response;

import java.time.LocalDateTime;

public record UsuarioResponseDTO(
    Long idUsuario,
    Long idRol,
    String nombreRol,
    String nombres,
    String apellidos,
    String correo,
    Boolean activo,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaActualizacion
) {
}
