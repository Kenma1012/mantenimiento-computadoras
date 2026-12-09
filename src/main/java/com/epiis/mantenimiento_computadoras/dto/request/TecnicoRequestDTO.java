
package com.epiis.mantenimiento_computadoras.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TecnicoRequestDTO(

    @NotNull(message = "Debe seleccionar un usuario")
    Long idUsuario,

    @Size(max = 100)
    String especialidad
) {
}
