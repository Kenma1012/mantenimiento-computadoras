
package com.epiis.mantenimiento_computadoras.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import com.epiis.mantenimiento_computadoras.dto.request.LoginRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.request.RegistroRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.AuthResponseDTO;
import com.epiis.mantenimiento_computadoras.dto.response.UsuarioResponseDTO;
import com.epiis.mantenimiento_computadoras.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Object> iniciarSesion(
            @Valid @RequestBody LoginRequestDTO dto) {

        try {
            AuthResponseDTO respuesta = authService.iniciarSesion(dto);
            return ResponseEntity.ok(respuesta);

        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "mensaje",
                            "Correo o contraseña incorrectos, o usuario desactivado"
                    ));
        }
    }

    // Registrar cliente
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponseDTO> registrarCliente(
            @Valid @RequestBody RegistroRequestDTO dto) {

        UsuarioResponseDTO respuesta =
                authService.registrarCliente(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(respuesta);
    }
}
