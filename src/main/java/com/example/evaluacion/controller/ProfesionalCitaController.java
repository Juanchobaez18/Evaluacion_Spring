package com.example.evaluacion.controller;

import com.example.evaluacion.model.Cita;
import com.example.evaluacion.model.Profesional;
import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.repository.IProfesionalRepository;
import com.example.evaluacion.service.ICitaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/profesional")
public class ProfesionalCitaController {

    @Autowired
    private IProfesionalRepository profesionalRepository;

    @Autowired
    private ICitaService citaService;

    @GetMapping("/citas")
    public String citas(Model model, HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        Profesional p = profesionalRepository.findByUsuarioId(u.getId());
        if (p == null) {
            model.addAttribute("citas", List.of());
            return "profesional";
        }
        List<Cita> citas = citaService.findByProfesionalId(p.getId());
        model.addAttribute("citas", citas);
        model.addAttribute("usuario", u);
        return "profesional";
    }

    @GetMapping("/citas/aplazar/{id}")
    public String mostrarFormularioAplazar(@PathVariable Integer id, Model model, HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        Profesional p = profesionalRepository.findByUsuarioId(u.getId());
        if (p == null) return "redirect:/profesional/citas";
        Cita c = citaService.get(id).orElse(null);
        if (c == null || c.getProfesional() == null || !c.getProfesional().getId().equals(p.getId())) {
            return "redirect:/profesional/citas";
        }
        model.addAttribute("cita", c);
        return "profesional/aplazarCita";
    }

    @PostMapping("/citas/cancelar/{id}")
    public String cancelar(@PathVariable Integer id, HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        Profesional p = profesionalRepository.findByUsuarioId(u.getId());
        if (p == null) return "redirect:/profesional/citas";
        citaService.get(id).ifPresent(c -> {
            if (c.getProfesional()!=null && c.getProfesional().getId().equals(p.getId())) {
                c.setEstado("Cancelada");
                citaService.update(c);
            }
        });
        return "redirect:/profesional/citas";
    }

    @PostMapping("/citas/completar/{id}")
    public String completar(@PathVariable Integer id, HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        Profesional p = profesionalRepository.findByUsuarioId(u.getId());
        if (p == null) return "redirect:/profesional/citas";
        citaService.get(id).ifPresent(c -> {
            if (c.getProfesional()!=null && c.getProfesional().getId().equals(p.getId())) {
                c.setEstado("Completada");
                citaService.update(c);
            }
        });
        return "redirect:/profesional/citas";
    }

    @PostMapping("/citas/aplazar/{id}")
    public String aplazar(@PathVariable Integer id,
                          @RequestParam("fecha_hora") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date nuevaFecha,
                          HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        Profesional p = profesionalRepository.findByUsuarioId(u.getId());
        if (p == null) return "redirect:/profesional/citas";
        citaService.get(id).ifPresent(c -> {
            if (c.getProfesional()!=null && c.getProfesional().getId().equals(p.getId())) {
                c.setFecha_hora(nuevaFecha);
                c.setEstado("Aplazada");
                citaService.update(c);
            }
        });
        return "redirect:/profesional/citas";
    }
}
