package com.clinica.repository;

import com.clinica.model.EstadoTurno;
import com.clinica.model.Turno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;

public interface TurnoRepository extends JpaRepository<Turno, Integer> {
    boolean existsByMedicoIdAndFechaHoraAndEstadoNot(Integer medicoId, LocalDateTime fechaHora, EstadoTurno estado);
    boolean existsByMedicoIdAndFechaHoraAndEstadoNotIn(Integer medicoId, LocalDateTime fechaHora, Collection<EstadoTurno> estados);
}
