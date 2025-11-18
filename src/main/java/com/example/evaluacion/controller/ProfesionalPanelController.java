package com.example.evaluacion.controller;

import com.example.evaluacion.model.Cita;
import com.example.evaluacion.model.Profesional;
import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.service.ICitaService;
import com.example.evaluacion.service.IProfesionalService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/profesional")
public class ProfesionalPanelController {

    @Autowired
    private IProfesionalService profesionalService;

    @Autowired
    private ICitaService citaService;

    @GetMapping("/panel")
    public String panelProfesional(Model model, HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) {
            return "redirect:/";
        }
        Profesional profesional = profesionalService.buscarPorUsuarioId(u.getId());
        if (profesional == null) {
            // Si el usuario no es profesional, redirigir a sus citas normales
            return "redirect:/usuario/citas";
        }
        List<Cita> citas = (List<Cita>) citaService.listarPorProfesional(profesional);
        model.addAttribute("profesional", profesional);
        model.addAttribute("citas", citas);
        return "profesional/panelProfesional";
    }
}
