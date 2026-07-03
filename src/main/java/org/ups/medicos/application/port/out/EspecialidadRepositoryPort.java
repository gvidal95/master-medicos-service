package org.ups.medicos.application.port.out;

import org.ups.medicos.domain.medico.Especialidad;

import java.util.List;
import java.util.Optional;

public interface EspecialidadRepositoryPort {

    List<Especialidad> listarTodas();

    Optional<Especialidad> buscarPorId(String id);
}
