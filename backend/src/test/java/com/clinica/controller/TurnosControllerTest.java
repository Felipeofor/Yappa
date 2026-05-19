package com.clinica.controller;

import com.clinica.model.EstadoTurno;
import com.clinica.model.Paciente;
import com.clinica.model.Turno;
import com.clinica.repository.MedicoRepository;
import com.clinica.repository.PacienteRepository;
import com.clinica.repository.TurnoRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TurnosController.class)
class TurnosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TurnoRepository turnoRepository;

    @MockBean
    private PacienteRepository pacienteRepository;

    @MockBean
    private MedicoRepository medicoRepository;

    @Test
    void crearTurnoRechazaPacienteConBloqueoVigente() throws Exception {
        Paciente paciente = pacienteBloqueado(LocalDateTime.now().minusDays(5));
        when(pacienteRepository.findByIdAndIsActiveTrue(1)).thenReturn(Optional.of(paciente));

        mockMvc.perform(post("/turnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(turnoJson(LocalDateTime.now().plusDays(2))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El paciente se encuentra bloqueado para agendar turnos online."));
    }

    @Test
    void crearTurnoDesbloqueaPacienteConBloqueoVencido() throws Exception {
        Paciente paciente = pacienteBloqueado(LocalDateTime.now().minusDays(31));
        when(pacienteRepository.findByIdAndIsActiveTrue(1)).thenReturn(Optional.of(paciente));
        when(medicoRepository.existsById(2)).thenReturn(true);
        when(turnoRepository.existsByMedicoIdAndFechaHoraAndEstadoNotIn(anyInt(), any(LocalDateTime.class), anyCollection()))
                .thenReturn(false);
        when(turnoRepository.save(any(Turno.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/turnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(turnoJson(LocalDateTime.now().plusDays(2))))
                .andExpect(status().isCreated());

        ArgumentCaptor<Paciente> pacienteCaptor = ArgumentCaptor.forClass(Paciente.class);
        verify(pacienteRepository).save(pacienteCaptor.capture());
        assertThat(pacienteCaptor.getValue().getBloqueado()).isFalse();
        assertThat(pacienteCaptor.getValue().getNoShowCount()).isZero();
        assertThat(pacienteCaptor.getValue().getFechaBloqueo()).isNull();
    }

    @Test
    void cancelarTurnoDentroDe24HorasMarcaNoShowYBloqueaAlTercerEvento() throws Exception {
        Paciente paciente = new Paciente();
        paciente.setId(1);
        paciente.setNoShowCount(2);
        paciente.setBloqueado(false);

        Turno turno = new Turno();
        turno.setId(10);
        turno.setPacienteId(1);
        turno.setEstado(EstadoTurno.Confirmado);
        turno.setFechaHora(LocalDateTime.now().plusHours(3));

        when(turnoRepository.findById(10)).thenReturn(Optional.of(turno));
        when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        when(turnoRepository.save(any(Turno.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/turnos/10/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("NoShow"));

        ArgumentCaptor<Paciente> pacienteCaptor = ArgumentCaptor.forClass(Paciente.class);
        verify(pacienteRepository).save(pacienteCaptor.capture());
        assertThat(pacienteCaptor.getValue().getNoShowCount()).isEqualTo(3);
        assertThat(pacienteCaptor.getValue().getBloqueado()).isTrue();
        assertThat(pacienteCaptor.getValue().getFechaBloqueo()).isNotNull();
    }

    private Paciente pacienteBloqueado(LocalDateTime fechaBloqueo) {
        Paciente paciente = new Paciente();
        paciente.setId(1);
        paciente.setNoShowCount(3);
        paciente.setBloqueado(true);
        paciente.setFechaBloqueo(fechaBloqueo);
        return paciente;
    }

    private String turnoJson(LocalDateTime fechaHora) {
        return """
                {
                  "pacienteId": 1,
                  "medicoId": 2,
                  "fechaHora": "%s",
                  "motivo": "Control"
                }
                """.formatted(fechaHora);
    }
}
