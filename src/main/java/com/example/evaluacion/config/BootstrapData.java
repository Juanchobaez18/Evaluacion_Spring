package com.example.evaluacion.config;

import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.repository.IUsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapData {

    @Bean
    CommandLineRunner initUsers(IUsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            String adminEmail = "admin@admin.com";
            String rawPassword = "1234";
            Usuario existing = repo.findByEmail(adminEmail);
            if (existing == null) {
                Usuario u = new Usuario();
                u.setNombre("Admin");
                u.setEmail(adminEmail);
                u.setPassword(encoder.encode(rawPassword));
                u.setRol(Usuario.Role.ADMIN);
                repo.save(u);
            } else {
                // Forzar password a 1234 (encriptado) para evitar inconsistencias
                existing.setPassword(encoder.encode(rawPassword));
                existing.setRol(Usuario.Role.ADMIN);
                repo.save(existing);
            }
        };
    }
}
