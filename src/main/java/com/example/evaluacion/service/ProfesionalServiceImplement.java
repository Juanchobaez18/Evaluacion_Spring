package com.example.evaluacion.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.evaluacion.model.Profesional;
import com.example.evaluacion.repository.IProfesionalRepository;

@Service
public class ProfesionalServiceImplement implements IProfesionalService {

	@Autowired
	private IProfesionalRepository profesionalRepository;

	@Override
	public void guardar(Profesional profesional) {
		profesionalRepository.save(profesional);
	}

	@Override
	public Profesional buscarPorId(Integer id) {
		return profesionalRepository.findById(id.intValue()).orElse(null);
	}

	@Override
	public List<Profesional> listar() {
		return profesionalRepository.findAll();
	}

	@Override
	public void eliminar(Integer id) {
		profesionalRepository.deleteById(id);
	}

	@Override
	public Profesional buscarPorUsuarioId(Integer usuarioId) {
		return profesionalRepository.findByUsuarioId(usuarioId);
	}
}
