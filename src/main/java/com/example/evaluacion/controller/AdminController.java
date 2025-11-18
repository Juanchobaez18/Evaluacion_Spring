package com.example.evaluacion.controller;

import com.example.evaluacion.model.Servicio;
import com.example.evaluacion.model.Cita;
import com.example.evaluacion.model.Usuario;
import com.example.evaluacion.model.Profesional;
import com.example.evaluacion.service.IServicioService;
import com.example.evaluacion.service.ICitaService;
import com.example.evaluacion.service.IProfesionalService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private IServicioService servicioService;

	@Autowired
	private ICitaService citaService;

	@Autowired
	private IProfesionalService profesionalService;

	// ✅ Mostrar el panel con la lista de servicios
	@GetMapping("/panel")
	public String mostrarPanel(Model model, HttpSession session) {
		Usuario u = (Usuario) session.getAttribute("usuario");
		if (u == null || u.getId() == null || u.getId() != 1) {
			return "redirect:/";
		}
		System.out.println("✅ Entrando a /admin/panel");

		List<Servicio> servicios = servicioService.listar();
		System.out.println("🟢 Servicios encontrados: " + servicios.size());
		servicios.forEach(s -> System.out.println(" - " + s.getNombre()));

		model.addAttribute("servicio", new Servicio());
		model.addAttribute("listaServicios", servicios);
		// Citas para administración
		List<Cita> citas = citaService.findAll();
		model.addAttribute("listaCitas", citas);
		// Profesionales para asignar a citas
		List<Profesional> profesionales = profesionalService.listar();
		model.addAttribute("listaProfesionales", profesionales);
		return "admin/panelAdministrador";
	}

	// Compatibilidad con ruta antigua
	@GetMapping("/panelAdministrador")
	public String panelAdministradorRedirect() {
		return "redirect:/admin/panel";
	}

	// ✅ Guardar o actualizar servicio
	@PostMapping("/guardarServicio")
	public String guardarServicio(@ModelAttribute Servicio servicio) {
		servicioService.save(servicio);
		return "redirect:/admin/panel";
	}

	@GetMapping("/editarServicio/{id}")
	public String editarServicio(@PathVariable Integer id, Model model) {
		Servicio servicio = servicioService.get(id);
		if (servicio == null) {
			throw new IllegalArgumentException("ID de servicio no válido: " + id);
		}
		model.addAttribute("servicio", servicio);
		model.addAttribute("listaServicios", servicioService.listar());
		return "admin/panelAdministrador";
	}

	// ✅ Eliminar un servicio
	@GetMapping("/eliminarServicio/{id}")
	public String eliminarServicio(@PathVariable Integer id) {
		servicioService.delete(id);
		return "redirect:/admin/panel";
	}

	// ====== Gestión de Citas (ADMIN) ======
	@PostMapping("/citas/eliminar/{id}")
	public String eliminarCita(@PathVariable Integer id) {
		citaService.get(id).ifPresent(c -> {
			citaService.delete(id);
		});
		return "redirect:/admin/panel";
	}

	@PostMapping("/citas/cambiar-estado/{id}")
	public String cambiarEstado(@PathVariable Integer id, @RequestParam String estado) {
		citaService.get(id).ifPresent(c -> {
			c.setEstado(estado);
			citaService.update(c);
		});
		return "redirect:/admin/panel";
	}

	@PostMapping("/citas/asignar-profesional/{id}")
	public String asignarProfesional(@PathVariable Integer id, @RequestParam("profesionalId") Integer profesionalId) {
		citaService.get(id).ifPresent(c -> {
			Profesional p = profesionalService.buscarPorId(profesionalId.intValue());
			c.setProfesional(p);
			citaService.update(c);
		});
		return "redirect:/admin/panel";
	}
}
