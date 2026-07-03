package org.ups.medicos.domain.agenda;

import java.time.OffsetDateTime;
import java.util.Objects;

public class Cita {

    private final String id;
    private final String turnoId;
    private final EstadoCita estado;
    private final OffsetDateTime creadaEn;

    public Cita(String id, String turnoId, EstadoCita estado, OffsetDateTime creadaEn) {
        if (turnoId == null || turnoId.isBlank()) {
            throw new IllegalArgumentException("La cita debe estar asociada a un turno");
        }
        this.id = id;
        this.turnoId = turnoId;
        this.estado = estado == null ? EstadoCita.CONFIRMADA : estado;
        this.creadaEn = creadaEn;
    }

    public String getId() {
        return id;
    }

    public String getTurnoId() {
        return turnoId;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public OffsetDateTime getCreadaEn() {
        return creadaEn;
    }

    public boolean estaActiva() {
        return estado == EstadoCita.CONFIRMADA;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cita cita)) return false;
        return Objects.equals(id, cita.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
