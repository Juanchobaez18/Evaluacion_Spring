package com.example.evaluacion.service;

import java.util.List;

import com.example.evaluacion.model.Profesional;

public interface IProfesionalService {

	void guardar(Profesional profesional);

	Profesional buscarPorId(Integer id);

	List<Profesional> listar();

	void eliminar(Integer id);

	Profesional buscarPorUsuarioId(Integer usuarioId);

}
