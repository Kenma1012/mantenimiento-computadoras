package com.epiis.mantenimiento_computadoras.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public record RegistroMantenimientoRequestDTO(

    @NotNull(message = "Debe seleccionar una solicitud")
    Long idSolicitud,

    @NotBlank(message = "El diagnóstico es obligatorio")
    String diagnostico,

    String trabajoRealizado,

    String recomendaciones
) {
}
