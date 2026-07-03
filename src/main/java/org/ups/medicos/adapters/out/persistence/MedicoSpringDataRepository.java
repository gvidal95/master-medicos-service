package org.ups.medicos.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicoSpringDataRepository extends JpaRepository<MedicoJpaEntity, String> {

    List<MedicoJpaEntity> findByActivoTrue();

    List<MedicoJpaEntity> findByActivoTrueAndEspecialidades_Id(String especialidadId);
}
