package com.epiis.mantenimiento_computadoras.dto.response;

public record ClienteResponseDTO(
    Long idCliente,
    Long idUsuario,
    String nombres,
    String apellidos,
    String correo,
    String telefono,
    String direccion,
    String tipoDocumento,
    String numeroDocumento,
    String razonSocial
) {
}