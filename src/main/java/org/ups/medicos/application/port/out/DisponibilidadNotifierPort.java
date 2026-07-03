package org.ups.medicos.application.port.out;

import org.ups.medicos.domain.agenda.EventoDisponibilidad;

import java.time.LocalDate;

public interface DisponibilidadNotifierPort {

    void publicar(String medicoId, LocalDate fecha, EventoDisponibilidad evento);
}
