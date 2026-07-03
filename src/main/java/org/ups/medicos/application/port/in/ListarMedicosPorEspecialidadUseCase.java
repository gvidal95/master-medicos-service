package org.ups.medicos.application.port.in;

import org.ups.medicos.domain.medico.Medico;

import java.util.List;

public interface ListarMedicosPorEspecialidadUseCase {

    /**
     * Lista los médicos activos, opcionalmente filtrados por especialidad (FR-004, FR-005).
     *
     * @param especialidadId si es null, se listan todos los médicos activos
     */
    List<Medico> listar(String especialidadId);
}
