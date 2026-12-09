
package com.epiis.mantenimiento_computadoras.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(

    @NotNull(message = "Debe seleccionar un rol")
    Long idRol,

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100)
    String nombres,

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100)
    String apellidos,

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    @Size(max = 120)
    String correo,

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100)
    String password
) {
}
