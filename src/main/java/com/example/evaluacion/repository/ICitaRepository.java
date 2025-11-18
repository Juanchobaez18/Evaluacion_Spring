package com.example.evaluacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.evaluacion.model.Cita;
import com.example.evaluacion.model.Profesional;
import com.example.evaluacion.model.Usuario;

import java.util.List;

@Repository
public interface ICitaRepository extends JpaRepository<Cita, Integer> {
    List<Cita> findByUsuario(Usuario usuario);
    List<Cita> findByUsuarioId(Integer usuarioId);
    List<Cita> findByProfesional(Profesional profesional);
    List<Cita> findByProfesionalId(Integer profesionalId);
    List<Cita> findByEstado(String estado);
}
