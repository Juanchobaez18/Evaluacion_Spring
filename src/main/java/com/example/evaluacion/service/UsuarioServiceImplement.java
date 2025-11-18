package com.example.evaluacion.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.repository.IUsuarioRepository;

@Service
public class UsuarioServiceImplement implements IUsuarioService{

    @Autowired
    private IUsuarioRepository usuarioRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Usuario> listar() {
        return usuarioRepo.findAll();
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepo.findByEmail(email);
    }

    public void guardar(Usuario usuario) {
        if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2")) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        usuarioRepo.save(usuario);
    }

    @Override
    public Usuario buscarPorId(Long id) {
        return usuarioRepo.findById(id.intValue()).orElse(null);
    }

    @Override
    public void eliminar(Long id) {
        usuarioRepo.deleteById(id.intValue());
    }

    @Override
    public Usuario login(String email, String password) {
        Usuario u = usuarioRepo.findByEmail(email);
        if (u == null || u.getPassword() == null) {
            return null;
        }

        String stored = u.getPassword();

        // Si ya está en BCrypt (empieza con $2), usamos matches normal
        if (stored.startsWith("$2") && passwordEncoder.matches(password, stored)) {
            return u;
        }

        // Compatibilidad con contraseñas antiguas en texto plano
        if (!stored.startsWith("$2") && stored.equals(password)) {
            // Migrar a BCrypt en el primer login exitoso
            String encoded = passwordEncoder.encode(password);
            u.setPassword(encoded);
            usuarioRepo.save(u);
            return u;
        }

        return null;
    }
}
