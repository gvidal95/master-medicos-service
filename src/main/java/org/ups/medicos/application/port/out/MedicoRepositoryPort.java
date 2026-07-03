package org.ups.medicos.application.port.out;

import org.ups.medicos.domain.medico.Medico;

import java.util.List;
import java.util.Optional;

public interface MedicoRepositoryPort {

    Optional<Medico> buscarPorId(String id);

    List<Medico> listarActivos();

    List<Medico> listarActivosPorEspecialidad(String especialidadId);
}
