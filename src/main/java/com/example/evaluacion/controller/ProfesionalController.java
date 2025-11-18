package com.example.evaluacion.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.evaluacion.model.Profesional;
import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.service.IProfesionalService;
import com.example.evaluacion.service.IUsuarioService;

@Controller
@RequestMapping("/admin/profesionales")
public class ProfesionalController {

	@Autowired
	private IProfesionalService profesionalService;

	@Autowired
	private IUsuarioService usuarioService;

	@GetMapping
	public String listar(Model model) {
		List<Profesional> profesionales = profesionalService.listar();
		List<Usuario> usuarios = usuarioService.listar();
		model.addAttribute("listaProfesionales", profesionales);
		model.addAttribute("listaUsuarios", usuarios);
		model.addAttribute("profesional", new Profesional());
		return "admin/profesionales";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		Profesional profesional = profesionalService.buscarPorId(id);
		if (profesional == null) {
			return "redirect:/admin/profesionales";
		}
		List<Profesional> profesionales = profesionalService.listar();
		List<Usuario> usuarios = usuarioService.listar();
		model.addAttribute("listaProfesionales", profesionales);
		model.addAttribute("listaUsuarios", usuarios);
		model.addAttribute("profesional", profesional);
		return "admin/profesionales";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Profesional profesional) {
		profesionalService.guardar(profesional);
		return "redirect:/admin/profesionales";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id) {
		profesionalService.eliminar(id);
		return "redirect:/admin/profesionales";
	}
}
