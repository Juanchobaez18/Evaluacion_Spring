package com.example.evaluacion.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.evaluacion.model.Cita;
import com.example.evaluacion.model.Profesional;
import com.example.evaluacion.repository.ICitaRepository;

@Service
public class CitaServiceImplement implements ICitaService {

    @Autowired
    private ICitaRepository citaRepository;

    @Override
    public Cita save(Cita cita) {
        return citaRepository.save(cita);
    }

    @Override
    public Optional<Cita> get(Integer id) {
        return citaRepository.findById(id);
    }

    @Override
    public void update(Cita cita) {
        citaRepository.save(cita);
    }

    @Override
    public List<Cita> findAll() {
        return citaRepository.findAll();
    }

    @Override
    public Object listar() {
        return citaRepository.findAll();
    }

    @Override
    public Object listarPorProfesional(Profesional profesional) {
        return citaRepository.findByProfesional(profesional);
    }

    @Override
    public void guardar(Cita cita) {
        citaRepository.save(cita);
    }

    @Override
    public void delete(Integer id) {
        citaRepository.deleteById(id);
    }

    @Override
    public List<Cita> findByUsuarioId(Integer usuarioId) {
        return citaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Cita> findByProfesionalId(Integer profesionalId) {
        return citaRepository.findByProfesionalId(profesionalId);
    }

}
