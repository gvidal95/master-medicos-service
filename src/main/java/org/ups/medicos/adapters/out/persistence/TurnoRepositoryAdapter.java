package org.ups.medicos.adapters.out.persistence;

import org.springframework.stereotype.Component;
import org.ups.medicos.application.port.out.TurnoRepositoryPort;
import org.ups.medicos.domain.agenda.Turno;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class TurnoRepositoryAdapter implements TurnoRepositoryPort {

    private final TurnoSpringDataRepository repository;
    private final PersistenceMapper mapper;

    public TurnoRepositoryAdapter(TurnoSpringDataRepository repository, PersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<Turno> buscarPorMedicoYFecha(String medicoId, LocalDate fecha) {
        return repository.findByMedicoIdAndFecha(medicoId, fecha).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Turno> buscarPorId(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Turno guardar(Turno turno) {
        TurnoJpaEntity guardado = repository.save(mapper.toJpa(turno));
        return mapper.toDomain(guardado);
    }
}
