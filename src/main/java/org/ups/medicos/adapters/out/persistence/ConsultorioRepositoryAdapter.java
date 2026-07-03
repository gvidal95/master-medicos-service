package org.ups.medicos.adapters.out.persistence;

import org.springframework.stereotype.Component;
import org.ups.medicos.application.port.out.ConsultorioRepositoryPort;
import org.ups.medicos.domain.consultorio.Consultorio;

import java.util.Optional;

@Component
public class ConsultorioRepositoryAdapter implements ConsultorioRepositoryPort {

    private final ConsultorioSpringDataRepository repository;
    private final PersistenceMapper mapper;

    public ConsultorioRepositoryAdapter(ConsultorioSpringDataRepository repository, PersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Consultorio> buscarPorId(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }
}
