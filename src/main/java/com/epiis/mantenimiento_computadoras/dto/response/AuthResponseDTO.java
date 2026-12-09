
package com.epiis.mantenimiento_computadoras.dto.response;

public record AuthResponseDTO(
    String token,
    String tipo,
    UsuarioResponseDTO usuario
) {
}
