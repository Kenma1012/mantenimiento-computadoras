
package com.epiis.mantenimiento_computadoras.dto.response;

public record EquipoResponseDTO(
    Long idEquipo,
    Long idCliente,
    String nombreCliente,
    Long idCategoria,
    String nombreCategoria,
    String marca,
    String modelo,
    String numeroSerie
) {
}
