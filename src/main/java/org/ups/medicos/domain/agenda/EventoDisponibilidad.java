package org.ups.medicos.domain.agenda;

import java.time.OffsetDateTime;

public record EventoDisponibilidad(String turnoId, EstadoTurno estado, OffsetDateTime ocurridoEn) {
}
