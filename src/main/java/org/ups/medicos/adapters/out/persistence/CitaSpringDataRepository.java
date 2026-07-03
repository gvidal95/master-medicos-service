package org.ups.medicos.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.medicos.domain.agenda.EstadoCita;

import java.util.Optional;

public interface CitaSpringDataRepository extends JpaRepository<CitaJpaEntity, String> {

    Optional<CitaJpaEntity> findByTurnoIdAndEstado(String turnoId, EstadoCita estado);
}
