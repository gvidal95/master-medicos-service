package org.ups.medicos.adapters.out.persistence;

import org.springframework.stereotype.Component;
import org.ups.medicos.application.port.out.CitaRepositoryPort;
import org.ups.medicos.domain.agenda.Cita;
import org.ups.medicos.domain.agenda.EstadoCita;

import java.util.Optional;

@Component
public class CitaRepositoryAdapter implements CitaRepositoryPort {

    private final CitaSpringDataRepository repository;
    private final PersistenceMapper mapper;

    public CitaRepositoryAdapter(CitaSpringDataRepository repository, PersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Cita> buscarActivaPorTurno(String turnoId) {
        return repository.findByTurnoIdAndEstado(turnoId, EstadoCita.CONFIRMADA).map(mapper::toDomain);
    }

    @Override
    public Cita guardar(Cita cita) {
        CitaJpaEntity guardada = repository.save(mapper.toJpa(cita));
        return mapper.toDomain(guardada);
    }
}
