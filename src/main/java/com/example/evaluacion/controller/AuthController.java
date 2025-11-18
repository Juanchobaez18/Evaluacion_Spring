package com.example.evaluacion.controller;

import com.example.evaluacion.dto.AuthResponse;
import com.example.evaluacion.dto.LoginRequest;
import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.security.JwtService;
import com.example.evaluacion.service.IUsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final IUsuarioService usuarioService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, IUsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtService.generateToken(request.getEmail(), Map.of());
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @GetMapping("/me")
    public ResponseEntity<Usuario> me() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario u = usuarioService.buscarPorEmail(email);
        return ResponseEntity.ok(u);
    }
}
