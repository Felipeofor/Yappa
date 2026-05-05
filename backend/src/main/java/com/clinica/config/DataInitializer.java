package com.clinica.config;

import com.clinica.model.*;
import com.clinica.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private SucursalRepository sucursalRepository;
    @Autowired private MedicoRepository medicoRepository;
    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private TurnoRepository turnoRepository;

    @Override
    public void run(String... args) {
        if (sucursalRepository.count() > 0) return;

        Sucursal palermo  = sucursalRepository.save(new Sucursal("Palermo",   "Av. Santa Fe 3500, CABA"));
        Sucursal belgrano = sucursalRepository.save(new Sucursal("Belgrano",  "Av. Cabildo 1200, CABA"));
        Sucursal santelmo = sucursalRepository.save(new Sucursal("San Telmo", "Defensa 850, CABA"));

        Medico m1 = new Medico(); m1.setNombreCompleto("Dr. Alejandro Ríos");    m1.setEspecialidad("Clínica Médica");  m1.setSucursal(palermo);
        Medico m2 = new Medico(); m2.setNombreCompleto("Dra. Valentina Mora");   m2.setEspecialidad("Pediatría");       m2.setSucursal(palermo);
        Medico m3 = new Medico(); m3.setNombreCompleto("Dr. Carlos Benítez");    m3.setEspecialidad("Cardiología");     m3.setSucursal(belgrano);
        Medico m4 = new Medico(); m4.setNombreCompleto("Dra. Lucía Ferraro");    m4.setEspecialidad("Dermatología");    m4.setSucursal(belgrano);
        Medico m5 = new Medico(); m5.setNombreCompleto("Dr. Martín Gutiérrez"); m5.setEspecialidad("Traumatología");   m5.setSucursal(santelmo);
        m1 = medicoRepository.save(m1);
        m2 = medicoRepository.save(m2);
        m3 = medicoRepository.save(m3);
        m4 = medicoRepository.save(m4);
        m5 = medicoRepository.save(m5);

        Paciente p1 = paciente("Gonzalo Herrera",  "28445123", "gonzalo.herrera@gmail.com",    "1145678901", 0, false, null,                              LocalDateTime.of(2026, 1,  4, 0, 0));
        Paciente p2 = paciente("Mariana López",    "31202456", "mariana.lopez@hotmail.com",    "1167891234", 0, false, null,                              LocalDateTime.of(2026, 1, 24, 0, 0));
        Paciente p3 = paciente("Roberto Quintana", "25789012", "roberto.q@gmail.com",           "1156789012", 0, false, null,                              LocalDateTime.of(2026, 2, 23, 0, 0));
        Paciente p4 = paciente("Sofía Vargas",     "35123789", "sofia.vargas@yahoo.com",        "1178901234", 0, false, null,                              LocalDateTime.of(2026, 3, 10, 0, 0));
        Paciente p5 = paciente("Diego Fernández",  "29876543", "diegofernandez@gmail.com",      "1134567890", 0, false, null,                              LocalDateTime.of(2026, 3, 25, 0, 0));
        Paciente p6 = paciente("Laura Giménez",    "33456789", "lauragimenez@gmail.com",        "1189012345", 0, false, null,                              LocalDateTime.of(2026, 4,  4, 0, 0));
        Paciente p7 = paciente("Facundo Sosa",     "27345678", "facundo.sosa@outlook.com",      "1112345678", 0, true,  LocalDateTime.of(2026, 4, 19, 0, 0), LocalDateTime.of(2025, 10, 27, 0, 0));
        Paciente p8 = paciente("Carolina Méndez",  "36901234", "carolina.mendez@gmail.com",     "1190123456", 0, false, null,                              LocalDateTime.of(2026, 4, 14, 0, 0));
        p1 = pacienteRepository.save(p1); p2 = pacienteRepository.save(p2);
        p3 = pacienteRepository.save(p3); p4 = pacienteRepository.save(p4);
        p5 = pacienteRepository.save(p5); p6 = pacienteRepository.save(p6);
        p7 = pacienteRepository.save(p7); p8 = pacienteRepository.save(p8);

        turnoRepository.save(turno(p1.getId(), m1.getId(), LocalDateTime.of(2026, 5,  5,  9, 0), EstadoTurno.Pendiente,  LocalDateTime.of(2026, 4, 25, 0, 0), "Control anual"));
        turnoRepository.save(turno(p2.getId(), m3.getId(), LocalDateTime.of(2026, 4, 30, 11, 0), EstadoTurno.Confirmado, LocalDateTime.of(2026, 4, 23, 0, 0), "Revisión cardiológica"));
        turnoRepository.save(turno(p2.getId(), m2.getId(), LocalDateTime.of(2026, 3, 14, 10, 0), EstadoTurno.NoShow,     LocalDateTime.of(2026, 3,  9, 0, 0), "Pediatría seguimiento"));
        turnoRepository.save(turno(p2.getId(), m1.getId(), LocalDateTime.of(2026, 2, 18,  9, 0), EstadoTurno.NoShow,     LocalDateTime.of(2026, 2, 13, 0, 0), "Consulta general"));
        turnoRepository.save(turno(p3.getId(), m4.getId(), LocalDateTime.of(2026, 5, 12, 15, 0), EstadoTurno.Pendiente,  LocalDateTime.of(2026, 4, 26, 0, 0), "Revisión de piel"));
        turnoRepository.save(turno(p4.getId(), m5.getId(), LocalDateTime.of(2026, 5, 20, 14, 0), EstadoTurno.Confirmado, LocalDateTime.of(2026, 4, 20, 0, 0), "Dolor en rodilla derecha"));
        turnoRepository.save(turno(p5.getId(), m1.getId(), LocalDateTime.of(2026, 4, 10, 10, 0), EstadoTurno.Cancelado,  LocalDateTime.of(2026, 4,  5, 0, 0), "Chequeo general"));
        turnoRepository.save(turno(p6.getId(), m2.getId(), LocalDateTime.of(2026, 5, 15,  9, 0), EstadoTurno.Pendiente,  LocalDateTime.of(2026, 4, 27, 0, 0), "Control pediátrico"));
        turnoRepository.save(turno(p1.getId(), m3.getId(), LocalDateTime.of(2026, 4,  4, 11, 0), EstadoTurno.Atendido,   LocalDateTime.of(2026, 3, 30, 0, 0), "Electrocardiograma de rutina"));
        turnoRepository.save(turno(p8.getId(), m4.getId(), LocalDateTime.of(2026, 5,  3, 16, 0), EstadoTurno.Pendiente,  LocalDateTime.of(2026, 4, 26, 0, 0), "Primera consulta"));
    }

    private Paciente paciente(String nombre, String dni, String email, String tel,
                               int noShow, boolean bloqueado, LocalDateTime fechaBloqueo, LocalDateTime createdAt) {
        Paciente p = new Paciente();
        p.setNombreCompleto(nombre);
        p.setDni(dni);
        p.setEmail(email);
        p.setTelefono(tel);
        p.setNoShowCount(noShow);
        p.setBloqueado(bloqueado);
        p.setFechaBloqueo(fechaBloqueo);
        p.setCreatedAt(createdAt);
        p.setIsActive(true);
        return p;
    }

    private Turno turno(Integer pacienteId, Integer medicoId, LocalDateTime fechaHora,
                         EstadoTurno estado, LocalDateTime fechaCreacion, String motivo) {
        Turno t = new Turno();
        t.setPacienteId(pacienteId);
        t.setMedicoId(medicoId);
        t.setFechaHora(fechaHora);
        t.setEstado(estado);
        t.setFechaCreacion(fechaCreacion);
        t.setMotivo(motivo);
        return t;
    }
}
