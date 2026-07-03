package org.ups.medicos.application.port.out;

import org.ups.medicos.domain.consultorio.Consultorio;

import java.util.Optional;

public interface ConsultorioRepositoryPort {

    Optional<Consultorio> buscarPorId(String id);
}
