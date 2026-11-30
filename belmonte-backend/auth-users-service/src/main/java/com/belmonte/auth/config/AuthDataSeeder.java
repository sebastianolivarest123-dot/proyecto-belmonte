package com.belmonte.auth.config;

import com.belmonte.auth.model.Usuario;
import com.belmonte.auth.repository.UsuarioRepository;
import com.belmonte.common.model.RolUsuario;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@Profile("!test")
public class AuthDataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthDataSeeder(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedIfAbsent("Administrador", "Belmonte", "admin@belmonte.com", "+56 9 9000 0001", LocalDate.of(1990, 1, 15), "admin123", RolUsuario.ADMINISTRADOR);

        List<SeedUser> conductores = List.of(
                new SeedUser("Sebastián", "Olivares", "sebastianolivares@belmonte.com", "+56 9 8111 2201", LocalDate.of(1992, 3, 10), "seb123", RolUsuario.CONDUCTOR),
                new SeedUser("Verónica", "Espinosa", "veronicaespinosa@belmonte.com", "+56 9 8111 2202", LocalDate.of(1989, 7, 22), "ver123", RolUsuario.CONDUCTOR),
                new SeedUser("Alexis", "Parra", "alexisparra@belmonte.com", "+56 9 8111 2203", LocalDate.of(1991, 11, 5), "ale123", RolUsuario.CONDUCTOR),
                new SeedUser("Tomás", "Olivares", "tomasolivares@belmonte.com", "+56 9 8111 2204", LocalDate.of(1994, 5, 18), "tom123", RolUsuario.CONDUCTOR),
                new SeedUser("Daniela", "León", "danielaleon@belmonte.com", "+56 9 8111 2205", LocalDate.of(1993, 9, 29), "Dan123", RolUsuario.CONDUCTOR)
        );
        conductores.forEach(c -> seedIfAbsent(c.nombre(), c.apellido(), c.correo(), c.telefono(), c.fechaNacimiento(), c.rawPassword(), c.rol()));

        seedIfAbsent("Camila", "Soto", "pasajero@belmonte.com", "+56 9 7222 3301", LocalDate.of(1995, 4, 12), "pasajero123", RolUsuario.SOLICITANTE);
        seedIfAbsent("Rodrigo", "Vargas", "ejecutivo@belmonte.com", "+56 9 7222 3302", LocalDate.of(1988, 8, 25), "ejecutivo123", RolUsuario.SOLICITANTE);
    }

    private void seedIfAbsent(String nombre, String apellido, String correo, String telefono, LocalDate fnac, String rawPassword, RolUsuario rol) {
        if (!usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            usuarioRepository.save(new Usuario(
                    nombre, apellido, correo.toLowerCase(), telefono, fnac, passwordEncoder.encode(rawPassword), rol
            ));
        }
    }

    private record SeedUser(String nombre, String apellido, String correo, String telefono, LocalDate fechaNacimiento, String rawPassword, RolUsuario rol) {}
}
