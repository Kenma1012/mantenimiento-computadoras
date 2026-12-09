package com.epiis.mantenimiento_computadoras.dto.request;

public record ClienteFacturacionRequestDTO(
        String tipoDocumento,
        String numeroDocumento,
        String razonSocial,
        String direccion
) {
}