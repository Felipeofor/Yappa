package com.clinica.repository;

import com.clinica.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Integer> {
    List<Paciente> findAllByIsActiveTrue();
    Optional<Paciente> findByIdAndIsActiveTrue(Integer id);
}
