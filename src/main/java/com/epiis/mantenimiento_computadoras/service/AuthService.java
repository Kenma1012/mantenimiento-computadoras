package com.epiis.mantenimiento_computadoras.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.epiis.mantenimiento_computadoras.dto.request.LoginRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.AuthResponseDTO;
import com.epiis.mantenimiento_computadoras.dto.response.UsuarioResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.Usuario;
import org.springframework.transaction.annotation.Transactional;

import com.epiis.mantenimiento_computadoras.dto.request.RegistroRequestDTO;
import com.epiis.mantenimiento_computadoras.entity.Cliente;
import com.epiis.mantenimiento_computadoras.entity.Rol;


@Service
public class AuthService {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ClienteService clienteService;
    private final RolService rolService;

    public AuthService(
    		 UsuarioService usuarioService,
    	        PasswordEncoder passwordEncoder,
    	        JwtService jwtService,
    	        ClienteService clienteService,
    	        RolService rolService) {

    	    this.usuarioService = usuarioService;
    	    this.passwordEncoder = passwordEncoder;
    	    this.jwtService = jwtService;
    	    this.clienteService = clienteService;
    	    this.rolService = rolService;
    }

    // Iniciar sesión
    public AuthResponseDTO iniciarSesion(LoginRequestDTO dto) {

        // Buscar usuario por correo
        Usuario usuario = usuarioService.buscarPorCorreoOpcional(dto.correo())
                .orElseThrow(() -> new BadCredentialsException(
                        "Correo o contraseña incorrectos"));

        // Verificar si está activo
        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new DisabledException("El usuario está desactivado");
        }

        // Comparar contraseña ingresada con contraseña cifrada
        if (!passwordEncoder.matches(
                dto.password(),
                usuario.getPasswordHash())) {

            throw new BadCredentialsException(
                    "Correo o contraseña incorrectos"
            );
        }

        // Obtener el rol
        String rol = usuario.getRol().getNombre();

        // Generar token
        String token = jwtService.generarToken(
                usuario.getCorreo(),
                rol
        );

        // Preparar información del usuario
        UsuarioResponseDTO usuarioDTO = new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getRol().getIdRol(),
                rol,
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getActivo(),
                usuario.getFechaCreacion(),
                usuario.getFechaActualizacion()
        );

        return new AuthResponseDTO(
                token,
                "Bearer",
                usuarioDTO
        );
        
        
    }
    
 // Registrar un nuevo cliente
    @Transactional
    public UsuarioResponseDTO registrarCliente(RegistroRequestDTO dto) {

        // Verificar si el correo ya está registrado
        if (usuarioService.existeCorreo(dto.correo())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "El correo ya está registrado"
            );
        }

        // Buscar el rol CLIENTE
        Rol rol = rolService.buscarPorNombre("CLIENTE");

        // Crear el usuario
        Usuario usuario = new Usuario();

        usuario.setNombres(dto.nombres());
        usuario.setApellidos(dto.apellidos());
        usuario.setCorreo(dto.correo());

        // Cifrar contraseña con BCrypt
        usuario.setPasswordHash(
                passwordEncoder.encode(dto.password())
        );

        usuario.setRol(rol);
        usuario.setActivo(true);

        // Guardar usuario
        Usuario usuarioGuardado = usuarioService.guardar(usuario);

        // Crear perfil de cliente
        Cliente cliente = new Cliente();

        cliente.setUsuario(usuarioGuardado);
        cliente.setTelefono(dto.telefono());
        cliente.setDireccion(dto.direccion());

        // Guardar cliente
        clienteService.guardar(cliente);

        // Devolver información del usuario
        return new UsuarioResponseDTO(
                usuarioGuardado.getIdUsuario(),
                rol.getIdRol(),
                rol.getNombre(),
                usuarioGuardado.getNombres(),
                usuarioGuardado.getApellidos(),
                usuarioGuardado.getCorreo(),
                usuarioGuardado.getActivo(),
                usuarioGuardado.getFechaCreacion(),
                usuarioGuardado.getFechaActualizacion()
        );
    }
    
}