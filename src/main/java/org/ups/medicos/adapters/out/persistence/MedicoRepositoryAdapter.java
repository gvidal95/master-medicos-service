package org.ups.medicos.adapters.out.persistence;

import org.springframework.stereotype.Component;
import org.ups.medicos.application.port.out.MedicoRepositoryPort;
import org.ups.medicos.domain.medico.Medico;

import java.util.List;
import java.util.Optional;

@Component
public class MedicoRepositoryAdapter implements MedicoRepositoryPort {

    private final MedicoSpringDataRepository repository;
    private final PersistenceMapper mapper;

    public MedicoRepositoryAdapter(MedicoSpringDataRepository repository, PersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Medico> buscarPorId(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Medico> listarActivos() {
        return repository.findByActivoTrue().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Medico> listarActivosPorEspecialidad(String especialidadId) {
        return repository.findByActivoTrueAndEspecialidades_Id(especialidadId).stream().map(mapper::toDomain).toList();
    }
}
