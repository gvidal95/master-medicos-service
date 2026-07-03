package org.ups.medicos.domain.agenda;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Turno {

    private final String id;
    private final String medicoId;
    private final String consultorioId;
    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private EstadoTurno estado;

    public Turno(String id, String medicoId, String consultorioId, LocalDate fecha,
                 LocalTime horaInicio, LocalTime horaFin, EstadoTurno estado) {
        if (horaInicio == null || horaFin == null || !horaInicio.isBefore(horaFin)) {
            throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de fin");
        }
        this.id = id;
        this.medicoId = medicoId;
        this.consultorioId = consultorioId;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado == null ? EstadoTurno.DISPONIBLE : estado;
    }

    public String getId() {
        return id;
    }

    public String getMedicoId() {
        return medicoId;
    }

    public String getConsultorioId() {
        return consultorioId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public EstadoTurno getEstado() {
        return estado;
    }

    public void ocupar() {
        this.estado = EstadoTurno.OCUPADO;
    }

    public void liberar() {
        this.estado = EstadoTurno.DISPONIBLE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Turno turno)) return false;
        return Objects.equals(id, turno.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
