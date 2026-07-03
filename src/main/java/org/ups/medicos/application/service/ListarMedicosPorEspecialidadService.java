package org.ups.medicos.application.service;

import org.springframework.stereotype.Service;
import org.ups.medicos.application.port.in.ListarMedicosPorEspecialidadUseCase;
import org.ups.medicos.application.port.out.MedicoRepositoryPort;
import org.ups.medicos.domain.medico.Medico;

import java.util.List;

@Service
public class ListarMedicosPorEspecialidadService implements ListarMedicosPorEspecialidadUseCase {

    private final MedicoRepositoryPort medicoRepositoryPort;

    public ListarMedicosPorEspecialidadService(MedicoRepositoryPort medicoRepositoryPort) {
        this.medicoRepositoryPort = medicoRepositoryPort;
    }

    @Override
    public List<Medico> listar(String especialidadId) {
        if (especialidadId == null || especialidadId.isBlank()) {
            return medicoRepositoryPort.listarActivos();
        }
        return medicoRepositoryPort.listarActivosPorEspecialidad(especialidadId);
    }
}
