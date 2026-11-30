package com.belmonte.auth.service;

import com.belmonte.auth.dto.AuthResponse;
import com.belmonte.auth.dto.LoginRequest;
import com.belmonte.auth.dto.RegisterRequest;
import com.belmonte.auth.dto.UsuarioDto;
import com.belmonte.auth.model.Usuario;
import com.belmonte.auth.repository.UsuarioRepository;
import com.belmonte.common.exception.ConflictException;
import com.belmonte.common.exception.ResourceNotFoundException;
import com.belmonte.common.exception.UnauthorizedException;
import com.belmonte.common.model.RolUsuario;
import com.belmonte.common.security.JwtService;
import com.belmonte.common.security.JwtUserPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        String correoNormalizado = request.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            throw new ConflictException("Este correo ya se encuentra registrado. Ingrese un nuevo correo.");
        }

        Usuario nuevo = new Usuario(
                request.nombre().trim(),
                request.apellido().trim(),
                correoNormalizado,
                request.telefono() != null ? request.telefono().trim() : null,
                request.fechaNacimiento(),
                passwordEncoder.encode(request.contrasena()),
                RolUsuario.SOLICITANTE
        );

        Usuario guardado = usuarioRepository.save(nuevo);
        return buildAuthResponse(guardado);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String correoNormalizado = request.correo().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas. Verifique su correo y contraseña."));

        if (!usuario.isActivo()) {
            throw new UnauthorizedException("La cuenta se encuentra desactivada.");
        }

        if (!passwordEncoder.matches(request.contrasena(), usuario.getPasswordHash())) {
            throw new UnauthorizedException("Credenciales inválidas. Verifique su correo y contraseña.");
        }

        return buildAuthResponse(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtenerPerfil(Long userId) {
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
        return UsuarioDto.from(usuario);
    }

    private AuthResponse buildAuthResponse(Usuario usuario) {
        JwtUserPrincipal principal = new JwtUserPrincipal(
                usuario.getId(),
                usuario.getCorreo(),
                usuario.getNombreCompleto(),
                usuario.getRol()
        );
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), UsuarioDto.from(usuario));
    }
}
