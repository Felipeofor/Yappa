package com.clinica.controller;

import com.clinica.model.Paciente;
import com.clinica.repository.PacienteRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/pacientes")
public class PacientesController {

    @Autowired
    private PacienteRepository pacienteRepository;

    @GetMapping
    public List<Paciente> getAll() {
        return pacienteRepository.findAllByIsActiveTrue();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paciente> getById(@PathVariable Integer id) {
        return pacienteRepository.findByIdAndIsActiveTrue(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Paciente> create(@Valid @RequestBody PacienteRequest req) {
        Paciente paciente = new Paciente();
        paciente.setNombreCompleto(req.nombreCompleto);
        paciente.setDni(req.dni);
        paciente.setEmail(req.email);
        paciente.setTelefono(req.telefono);
        paciente.setCreatedAt(LocalDateTime.now());
        paciente.setIsActive(true);
        paciente.setNoShowCount(0);
        paciente.setBloqueado(false);
        return ResponseEntity.status(201).body(pacienteRepository.save(paciente));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @Valid @RequestBody PacienteRequest paciente) {
        Paciente existing = pacienteRepository.findByIdAndIsActiveTrue(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();

        existing.setNombreCompleto(paciente.nombreCompleto);
        existing.setDni(paciente.dni);
        existing.setEmail(paciente.email);
        existing.setTelefono(paciente.telefono);

        return ResponseEntity.ok(pacienteRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        Paciente paciente = pacienteRepository.findByIdAndIsActiveTrue(id).orElse(null);
        if (paciente == null) return ResponseEntity.notFound().build();

        paciente.setIsActive(false);
        pacienteRepository.save(paciente);
        return ResponseEntity.noContent().build();
    }

    static class PacienteRequest {
        @NotBlank(message = "El nombre completo es obligatorio.")
        public String nombreCompleto;

        @NotBlank(message = "El DNI es obligatorio.")
        public String dni;

        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email no tiene un formato valido.")
        public String email;

        @NotBlank(message = "El telefono es obligatorio.")
        public String telefono;
    }
}
