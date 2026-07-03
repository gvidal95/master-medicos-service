package org.ups.medicos.application.port.out;

import org.ups.medicos.domain.agenda.Cita;

import java.util.Optional;

public interface CitaRepositoryPort {

    Optional<Cita> buscarActivaPorTurno(String turnoId);

    Cita guardar(Cita cita);
}
