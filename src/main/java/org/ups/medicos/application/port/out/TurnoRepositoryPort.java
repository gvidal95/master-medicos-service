package org.ups.medicos.application.port.out;

import org.ups.medicos.domain.agenda.Turno;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TurnoRepositoryPort {

    List<Turno> buscarPorMedicoYFecha(String medicoId, LocalDate fecha);

    Optional<Turno> buscarPorId(String id);

    Turno guardar(Turno turno);
}
