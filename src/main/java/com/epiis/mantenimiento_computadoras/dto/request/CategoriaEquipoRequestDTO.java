
package com.epiis.mantenimiento_computadoras.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaEquipoRequestDTO(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    String nombre,

    @Size(max = 200)
    String descripcion
) {
}
