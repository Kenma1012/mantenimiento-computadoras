package com.epiis.mantenimiento_computadoras.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EquipoRequestDTO(

    @NotNull(message = "Debe seleccionar un cliente")
    Long idCliente,

    @NotNull(message = "Debe seleccionar una categoría")
    Long idCategoria,

    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 80, message = "La marca no puede superar 80 caracteres")
    String marca,

    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 100, message = "El modelo no puede superar 100 caracteres")
    String modelo,

    @Size(max = 100, message = "El número de serie no puede superar 100 caracteres")
    String numeroSerie
) {
}