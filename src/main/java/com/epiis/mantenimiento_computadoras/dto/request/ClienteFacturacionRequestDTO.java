package com.epiis.mantenimiento_computadoras.dto.request;
import jakarta.validation.constraints.*;

public record ClienteFacturacionRequestDTO(
        @NotBlank(message = "El tipo de documento es obligatorio")
        @Pattern(regexp = "(?i)DNI|RUC", message = "El tipo de documento debe ser DNI o RUC")
        String tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Pattern(regexp = "\\d{8}|\\d{11}", message = "El documento debe tener 8 dígitos (DNI) o 11 (RUC)")
        String numeroDocumento,

        @Size(max = 150, message = "La razón social no puede superar 150 caracteres")
        String razonSocial,

        @Size(max = 250, message = "La dirección no puede superar 250 caracteres")
        String direccion
) {
}