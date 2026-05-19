package com.clinica.controller;

import com.clinica.model.EstadoTurno;
import com.clinica.model.Paciente;
import com.clinica.model.Turno;
import com.clinica.repository.MedicoRepository;
import com.clinica.repository.PacienteRepository;
import com.clinica.repository.TurnoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/turnos")
public class TurnosController {

    private static final Set<EstadoTurno> ESTADOS_CANCELABLES = Set.of(EstadoTurno.Pendiente, EstadoTurno.Confirmado);
    private static final List<EstadoTurno> ESTADOS_CERRADOS = List.of(EstadoTurno.Cancelado, EstadoTurno.NoShow);
    private static final int NO_SHOWS_PARA_BLOQUEO = 3;
    private static final int DIAS_BLOQUEO = 30;

    @Autowired private TurnoRepository turnoRepository;
    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private MedicoRepository medicoRepository;

    @GetMapping
    public List<Turno> getAll() {
        return turnoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        return turnoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crearTurno(@Valid @RequestBody TurnoRequest req) {
        Paciente paciente = pacienteRepository.findByIdAndIsActiveTrue(req.pacienteId).orElse(null);
        if (paciente == null)
            return ResponseEntity.status(404).body(Map.of("mensaje", "Paciente no encontrado."));

        if (bloqueoVigente(paciente))
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El paciente se encuentra bloqueado para agendar turnos online."));

        desbloquearSiCorresponde(paciente);

        if (!medicoRepository.existsById(req.medicoId))
            return ResponseEntity.status(404).body(Map.of("mensaje", "Medico no encontrado."));

        if (!req.fechaHora.isAfter(LocalDateTime.now()))
            return ResponseEntity.badRequest().body(Map.of("mensaje", "La fecha del turno debe ser futura."));

        boolean conflicto = turnoRepository.existsByMedicoIdAndFechaHoraAndEstadoNotIn(
                req.medicoId, req.fechaHora, ESTADOS_CERRADOS);
        if (conflicto)
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El medico ya tiene un turno en ese horario."));

        Turno turno = new Turno();
        turno.setPacienteId(paciente.getId());
        turno.setMedicoId(req.medicoId);
        turno.setFechaHora(req.fechaHora);
        turno.setMotivo(req.motivo);
        turno.setFechaCreacion(LocalDateTime.now());
        turno.setEstado(EstadoTurno.Pendiente);

        return ResponseEntity.status(201).body(turnoRepository.save(turno));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarTurno(@PathVariable Integer id) {
        Turno turno = turnoRepository.findById(id).orElse(null);
        if (turno == null) return ResponseEntity.notFound().build();

        if (!ESTADOS_CANCELABLES.contains(turno.getEstado()))
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Solo se pueden cancelar turnos pendientes o confirmados."));

        long horasRestantes = ChronoUnit.HOURS.between(LocalDateTime.now(), turno.getFechaHora());
        if (horasRestantes < 24)
            return ResponseEntity.ok(registrarNoShow(turno));

        turno.setEstado(EstadoTurno.Cancelado);
        return ResponseEntity.ok(turnoRepository.save(turno));
    }

    @PostMapping("/{id}/ausencia")
    public ResponseEntity<?> marcarAusencia(@PathVariable Integer id) {
        Turno turno = turnoRepository.findById(id).orElse(null);
        if (turno == null) return ResponseEntity.notFound().build();

        if (!ESTADOS_CANCELABLES.contains(turno.getEstado()))
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Solo se puede registrar ausencia sobre turnos pendientes o confirmados."));

        long horasRestantes = ChronoUnit.HOURS.between(LocalDateTime.now(), turno.getFechaHora());
        if (Math.abs(horasRestantes) > 24)
            return ResponseEntity.badRequest().body(Map.of("mensaje", "La ausencia solo puede registrarse dentro de las 24 horas del turno."));

        return ResponseEntity.ok(registrarNoShow(turno));
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Integer id, @Valid @RequestBody ActualizarEstadoRequest req) {
        Turno turno = turnoRepository.findById(id).orElse(null);
        if (turno == null) return ResponseEntity.notFound().build();

        if (!transicionValida(turno.getEstado(), req.estado))
            return ResponseEntity.badRequest().body(Map.of("mensaje", "La transicion de estado solicitada no es valida."));

        if (req.estado == EstadoTurno.Cancelado || req.estado == EstadoTurno.NoShow)
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Use las acciones especificas para cancelar o marcar ausencia."));

        turno.setEstado(req.estado);
        return ResponseEntity.ok(turnoRepository.save(turno));
    }

    static class TurnoRequest {
        @NotNull(message = "El paciente es obligatorio.")
        public Integer pacienteId;

        @NotNull(message = "El medico es obligatorio.")
        public Integer medicoId;

        @NotNull(message = "La fecha y hora es obligatoria.")
        @Future(message = "La fecha del turno debe ser futura.")
        public LocalDateTime fechaHora;

        public String motivo;
    }

    static class ActualizarEstadoRequest {
        @NotNull(message = "El estado es obligatorio.")
        public EstadoTurno estado;
    }

    private boolean bloqueoVigente(Paciente paciente) {
        if (!Boolean.TRUE.equals(paciente.getBloqueado())) {
            return false;
        }

        LocalDateTime fechaBloqueo = paciente.getFechaBloqueo();
        return fechaBloqueo == null || !LocalDateTime.now().isAfter(fechaBloqueo.plusDays(DIAS_BLOQUEO));
    }

    private void desbloquearSiCorresponde(Paciente paciente) {
        if (!Boolean.TRUE.equals(paciente.getBloqueado())) {
            return;
        }

        LocalDateTime fechaBloqueo = paciente.getFechaBloqueo();
        if (fechaBloqueo != null && LocalDateTime.now().isAfter(fechaBloqueo.plusDays(DIAS_BLOQUEO))) {
            paciente.setBloqueado(false);
            paciente.setFechaBloqueo(null);
            paciente.setNoShowCount(0);
            pacienteRepository.save(paciente);
        }
    }

    private Turno registrarNoShow(Turno turno) {
        turno.setEstado(EstadoTurno.NoShow);

        Paciente paciente = pacienteRepository.findById(turno.getPacienteId()).orElse(null);
        if (paciente != null) {
            int noShowCount = paciente.getNoShowCount() == null ? 0 : paciente.getNoShowCount();
            paciente.setNoShowCount(noShowCount + 1);

            if (paciente.getNoShowCount() >= NO_SHOWS_PARA_BLOQUEO) {
                paciente.setBloqueado(true);
                paciente.setFechaBloqueo(LocalDateTime.now());
            }

            pacienteRepository.save(paciente);
        }

        return turnoRepository.save(turno);
    }

    private boolean transicionValida(EstadoTurno actual, EstadoTurno siguiente) {
        if (actual == siguiente) {
            return true;
        }

        if (actual == EstadoTurno.Pendiente) {
            return siguiente == EstadoTurno.Confirmado || siguiente == EstadoTurno.Atendido;
        }

        if (actual == EstadoTurno.Confirmado) {
            return siguiente == EstadoTurno.Atendido;
        }

        return false;
    }
}
