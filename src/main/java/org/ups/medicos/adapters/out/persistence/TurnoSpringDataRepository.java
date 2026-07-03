package org.ups.medicos.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TurnoSpringDataRepository extends JpaRepository<TurnoJpaEntity, String> {

    List<TurnoJpaEntity> findByMedicoIdAndFecha(String medicoId, LocalDate fecha);
}
