package com.example.evaluacion.controller.api;

import com.example.evaluacion.model.Cita;
import com.example.evaluacion.service.ICitaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/citas")
public class AdminCitasApiController {

    private final ICitaService citaService;

    public AdminCitasApiController(ICitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping
    public ResponseEntity<List<Cita>> all() {
        return ResponseEntity.ok(citaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cita> one(@PathVariable Integer id) {
        return citaService.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cita> create(@RequestBody Cita cita) {
        if (cita.getEstado() == null || cita.getEstado().isBlank()) {
            cita.setEstado("Pendiente");
        }
        return ResponseEntity.ok(citaService.save(cita));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cita> update(@PathVariable Integer id, @RequestBody Cita body) {
        return citaService.get(id).map(c -> {
            if (body.getFecha_hora() != null) c.setFecha_hora(body.getFecha_hora());
            if (body.getEstado() != null) c.setEstado(body.getEstado());
            if (body.getUsuario() != null) c.setUsuario(body.getUsuario());
            if (body.getServicio() != null) c.setServicio(body.getServicio());
            if (body.getProfesional() != null) c.setProfesional(body.getProfesional());
            citaService.update(c);
            return ResponseEntity.ok(c);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        citaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
