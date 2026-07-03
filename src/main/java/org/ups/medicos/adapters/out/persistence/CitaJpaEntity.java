package org.ups.medicos.adapters.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.ups.medicos.domain.agenda.EstadoCita;

import java.time.OffsetDateTime;

@Entity
@Table(name = "cita")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CitaJpaEntity {

    @Id
    private String id;

    private String turnoId;

    @Enumerated(EnumType.STRING)
    private EstadoCita estado;

    private OffsetDateTime creadaEn;
}
