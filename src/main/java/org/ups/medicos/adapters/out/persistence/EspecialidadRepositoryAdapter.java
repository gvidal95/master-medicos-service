package org.ups.medicos.adapters.out.persistence;

import org.springframework.stereotype.Component;
import org.ups.medicos.application.port.out.EspecialidadRepositoryPort;
import org.ups.medicos.domain.medico.Especialidad;

import java.util.List;
import java.util.Optional;

@Component
public class EspecialidadRepositoryAdapter implements EspecialidadRepositoryPort {

    private final EspecialidadSpringDataRepository repository;
    private final PersistenceMapper mapper;

    public EspecialidadRepositoryAdapter(EspecialidadSpringDataRepository repository, PersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<Especialidad> listarTodas() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Especialidad> buscarPorId(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }
}
