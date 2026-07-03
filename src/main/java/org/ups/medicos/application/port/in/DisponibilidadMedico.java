package org.ups.medicos.application.port.in;

import org.ups.medicos.domain.agenda.Turno;
import org.ups.medicos.domain.medico.Medico;

import java.time.LocalDate;
import java.util.List;

public record DisponibilidadMedico(Medico medico, LocalDate fecha, List<Turno> turnos) {
}
