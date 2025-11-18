package com.example.evaluacion.controller;

import com.example.evaluacion.model.Cita;
import com.example.evaluacion.model.Servicio;
import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.service.ICitaService;
import com.example.evaluacion.service.IServicioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/usuario/citas")
public class UsuarioCitaController {

    @Autowired
    private ICitaService citaService;

    @Autowired
    private IServicioService servicioService;


    @GetMapping
    public String misCitas(Model model, HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        List<Cita> citas = citaService.findByUsuarioId(u.getId());
        model.addAttribute("usuario", u);
        model.addAttribute("misCitas", citas);
        model.addAttribute("servicios", servicioService.listar());
        return "usuario/usuario";
    }

    @PostMapping("/crear")
    public String crear(@RequestParam Integer servicioId,
                        @RequestParam("fecha_hora") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date fechaHora,
                        HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        Servicio s = servicioService.get(servicioId);
        Cita c = new Cita();
        c.setUsuario(u);
        c.setServicio(s);
        c.setFecha_hora(fechaHora);
        c.setEstado("Pendiente");
        citaService.save(c);
        return "redirect:/usuario/citas";
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Integer id, HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        citaService.get(id).ifPresent(c -> {
            if (c.getUsuario()!=null && c.getUsuario().getId().equals(u.getId())) {
                c.setEstado("Cancelada");
                citaService.update(c);
            }
        });
        return "redirect:/usuario/citas";
    }

    @PostMapping("/reprogramar/{id}")
    public String reprogramar(@PathVariable Integer id,
                              @RequestParam("fecha_hora") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date fechaHora,
                              HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) return "redirect:/";
        citaService.get(id).ifPresent(c -> {
            if (c.getUsuario()!=null && c.getUsuario().getId().equals(u.getId())) {
                c.setFecha_hora(fechaHora);
                citaService.update(c);
            }
        });
        return "redirect:/usuario/citas";
    }
}
