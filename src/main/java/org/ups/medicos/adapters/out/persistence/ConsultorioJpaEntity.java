package org.ups.medicos.adapters.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "consultorio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultorioJpaEntity {

    @Id
    private String id;

    private String nombre;

    private boolean activo;
}
