package com.epiis.mantenimiento_computadoras.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SolicitudMantenimientoRequestDTO(

    @NotNull(message = "Debe seleccionar un equipo")
    Long idEquipo,

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 120)
    String titulo,

    @NotBlank(message = "La descripción es obligatoria")
    String descripcion,

    @Pattern(
        regexp = "BAJA|MEDIA|ALTA",
        message = "La prioridad debe ser BAJA, MEDIA o ALTA"
    )
    String prioridad
) {
}
