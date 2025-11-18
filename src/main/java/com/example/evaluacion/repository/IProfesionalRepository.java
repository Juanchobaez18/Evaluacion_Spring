package com.example.evaluacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.evaluacion.model.Profesional;

@Repository
public interface IProfesionalRepository extends JpaRepository<Profesional, Integer> {

    Profesional findByUsuarioId(Integer usuarioId);

}
