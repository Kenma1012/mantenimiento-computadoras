package com.epiis.mantenimiento_computadoras.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("*")
        );

        configuration.setExposedHeaders(
                List.of("Authorization")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Sin token (o token vencido) responder 401.
            // Por defecto Spring respondía 403, y el frontend no podía
            // distinguir "no has iniciado sesión" de "no tienes permiso".
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(
                            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )

            // IMPORTANTE: Spring evalúa las reglas EN ORDEN y usa la primera
            // que coincide. Por eso las reglas específicas van antes
            // que las generales.
            .authorizeHttpRequests(auth -> auth

                    // CORS
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                    // Autenticación pública
                    .requestMatchers(
                            "/api/auth/login",
                            "/api/auth/registro"
                    ).permitAll()

                    // Swagger y OpenAPI
                    .requestMatchers(
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**"
                    ).permitAll()

                    // ---------- USUARIOS: solo ADMIN ----------
                    .requestMatchers("/api/usuarios", "/api/usuarios/**")
                    .hasRole("ADMIN")

                    // ---------- CLIENTES ----------
                    .requestMatchers(HttpMethod.GET, "/api/clientes/mi-perfil")
                    .hasRole("CLIENTE")
                    
                    .requestMatchers(HttpMethod.PUT, "/api/clientes/mi-perfil/facturacion")
                    .hasRole("CLIENTE")
                    
                    .requestMatchers("/api/clientes", "/api/clientes/**")
                    .hasRole("ADMIN")

                    // ---------- EQUIPOS ----------
                    .requestMatchers(HttpMethod.GET, "/api/equipos/mis-equipos")
                    .hasRole("CLIENTE")
                    .requestMatchers("/api/equipos", "/api/equipos/**")
                    .hasRole("ADMIN")

                    // ---------- CATEGORÍAS Y SERVICIOS ----------
                    // Consultar: cualquier usuario con sesión.
                    // Crear, desactivar o eliminar: solo ADMIN.
                    .requestMatchers(HttpMethod.GET,
                            "/api/categorias-equipo", "/api/categorias-equipo/**",
                            "/api/servicios", "/api/servicios/**")
                    .authenticated()
                    .requestMatchers(
                            "/api/categorias-equipo", "/api/categorias-equipo/**",
                            "/api/servicios", "/api/servicios/**")
                    .hasRole("ADMIN")

                    // ---------- TÉCNICOS: solo ADMIN ----------
                    .requestMatchers("/api/tecnicos", "/api/tecnicos/**")
                    .hasRole("ADMIN")
                    
                   

                    // ---------- SOLICITUDES ----------
                    // Cliente: ver las suyas y crear nuevas
                    .requestMatchers(HttpMethod.GET, "/api/solicitudes/mis-solicitudes")
                    .hasRole("CLIENTE")
                    .requestMatchers(HttpMethod.POST, "/api/solicitudes")
                    .hasRole("CLIENTE")
                    // Técnico (se implementa en la Fase 4)
                    .requestMatchers(HttpMethod.GET, "/api/solicitudes/mis-asignadas")
                    .hasRole("TECNICO")
                    .requestMatchers(HttpMethod.PATCH,
                            "/api/solicitudes/*/iniciar",
                            "/api/solicitudes/*/finalizar")
                    .hasRole("TECNICO")
                    // Todo lo demás de solicitudes (listar todas, asignar
                    // técnico, eliminar...): solo ADMIN
                    .requestMatchers("/api/solicitudes", "/api/solicitudes/**")
                    .hasRole("ADMIN")

                    // ---------- SERVICIOS DE UNA SOLICITUD ----------
                    .requestMatchers("/api/detalles-solicitud", "/api/detalles-solicitud/**")
                    .hasAnyRole("ADMIN")

                    // ---------- REGISTROS DE MANTENIMIENTO ----------
                    .requestMatchers(HttpMethod.POST, "/api/registros-mantenimiento")
                    .hasRole("TECNICO")
                    .requestMatchers("/api/registros-mantenimiento",
                            "/api/registros-mantenimiento/**")
                    .hasAnyRole("ADMIN", "TECNICO")
                    .requestMatchers(HttpMethod.GET, "/api/registros-mantenimiento")
                    .hasRole("ADMIN")

                    // ---------- COMPROBANTES ----------
                 // ---------- COMPROBANTES ----------
                    .requestMatchers(HttpMethod.GET, "/api/comprobantes/mis-comprobantes")
                    .hasRole("CLIENTE")

                    // El cliente puede ver su comprobante y descargar su PDF.
                    // El service comprueba que el comprobante sea suyo.
                    .requestMatchers(HttpMethod.GET, "/api/comprobantes/*/pdf")
                    .hasAnyRole("ADMIN", "CLIENTE")
                    .requestMatchers(HttpMethod.GET, "/api/comprobantes/*")
                    .hasAnyRole("ADMIN", "CLIENTE")
                    .requestMatchers(HttpMethod.GET, "/api/detalles-comprobantes/comprobante/*")
                    .hasAnyRole("ADMIN", "CLIENTE")

                    // Todo lo demás de comprobantes: solo ADMIN
                    .requestMatchers("/api/comprobantes", "/api/comprobantes/**")
                    .hasRole("ADMIN")
                    .requestMatchers("/api/detalles-comprobantes",
                            "/api/detalles-comprobantes/**")
                    .hasRole("ADMIN")
                    

                    // Cualquier otra ruta requiere sesión iniciada
                    .anyRequest().authenticated()
            )

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}