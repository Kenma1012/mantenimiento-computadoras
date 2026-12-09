
package com.epiis.mantenimiento_computadoras.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(

    @NotNull(message = "Debe seleccionar un usuario")
    Long idUsuario,

    @Size(max = 15)
    String telefono,

    @Size(max = 200)
    String direccion
) {
}
