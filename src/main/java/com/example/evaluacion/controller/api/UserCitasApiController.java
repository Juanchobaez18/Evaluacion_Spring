package com.example.evaluacion.controller.api;

import com.example.evaluacion.model.Cita;
import com.example.evaluacion.model.Servicio;
import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.security.JwtService;
import com.example.evaluacion.service.ICitaService;
import com.example.evaluacion.service.IServicioService;
import com.example.evaluacion.service.IUsuarioService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/user/citas")
public class UserCitasApiController {

    private final ICitaService citaService;
    private final IServicioService servicioService;
    private final IUsuarioService usuarioService;
    private final JwtService jwtService;

    public UserCitasApiController(ICitaService citaService,
                                  IServicioService servicioService,
                                  IUsuarioService usuarioService,
                                  JwtService jwtService) {
        this.citaService = citaService;
        this.servicioService = servicioService;
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    private Usuario currentUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        String token = authHeader.substring(7);
        String email = jwtService.extractUsername(token);
        return usuarioService.buscarPorEmail(email);
    }

    @GetMapping
    public ResponseEntity<List<Cita>> mine(@RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String auth) {
        Usuario u = currentUser(auth);
        if (u == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(citaService.findByUsuarioId(u.getId()));
    }

    static class CreateRequest {
        public Integer servicioId;
        public Date fecha_hora;
    }

    @PostMapping
    public ResponseEntity<Cita> create(@RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String auth,
                                       @RequestBody CreateRequest body) {
        Usuario u = currentUser(auth);
        if (u == null) return ResponseEntity.status(401).build();
        Servicio s = servicioService.get(body.servicioId);
        if (s == null) return ResponseEntity.badRequest().build();
        Cita c = new Cita();
        c.setUsuario(u);
        c.setServicio(s);
        c.setFecha_hora(body.fecha_hora);
        c.setEstado("Pendiente");
        return ResponseEntity.ok(citaService.save(c));
    }

    static class ReprogramRequest {
        public Date fecha_hora;
    }

    @PutMapping("/{id}/reprogramar")
    public ResponseEntity<Cita> reprogram(@RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String auth,
                                          @PathVariable Integer id,
                                          @RequestBody ReprogramRequest body) {
        Usuario u = currentUser(auth);
        if (u == null) return ResponseEntity.status(401).body(null);
        return citaService.get(id).map(c -> {
            if (c.getUsuario() == null || !c.getUsuario().getId().equals(u.getId())) {
                return ResponseEntity.status(403).body((Cita) null);
            }
            c.setFecha_hora(body.fecha_hora);
            citaService.update(c);
            return ResponseEntity.ok(c);
        }).orElse(ResponseEntity.status(404).body(null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String auth,
                                       @PathVariable Integer id) {
        Usuario u = currentUser(auth);
        if (u == null) {
            return ResponseEntity.status(401).build();
        }
        var opt = citaService.get(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Cita c = opt.get();
        if (c.getUsuario() == null || !c.getUsuario().getId().equals(u.getId())) {
            return ResponseEntity.status(403).build();
        }
        c.setEstado("Cancelada");
        citaService.update(c);
        return ResponseEntity.noContent().build();
    }
}
