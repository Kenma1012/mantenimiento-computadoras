package com.epiis.mantenimiento_computadoras.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.epiis.mantenimiento_computadoras.entity.Rol;
import com.epiis.mantenimiento_computadoras.entity.Usuario;
import com.epiis.mantenimiento_computadoras.repository.RolRepository;
import com.epiis.mantenimiento_computadoras.repository.UsuarioRepository;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner crearAdministrador(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String correo = "admin@mantenimiento.com";

            if (usuarioRepository.existsByCorreo(correo)) {
                return;
            }

            Rol rolAdmin = rolRepository.findByNombre("ADMIN")
                    .orElseThrow(() ->
                            new RuntimeException("No existe el rol ADMIN"));

            Usuario admin = new Usuario();
            admin.setNombres("Administrador");
            admin.setApellidos("Sistema");
            admin.setCorreo(correo);
            admin.setPasswordHash(
                    passwordEncoder.encode("Admin2026*")
            );
            admin.setRol(rolAdmin);
            admin.setActivo(true);

            usuarioRepository.save(admin);

            System.out.println("Administrador inicial creado");
        };
    }
}