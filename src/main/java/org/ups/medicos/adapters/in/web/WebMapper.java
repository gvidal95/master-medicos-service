package org.ups.medicos.adapters.in.web;

import org.springframework.stereotype.Component;
import org.ups.medicos.adapters.in.web.generated.model.Consultorio;
import org.ups.medicos.adapters.in.web.generated.model.DisponibilidadMedico;
import org.ups.medicos.adapters.in.web.generated.model.Especialidad;
import org.ups.medicos.adapters.in.web.generated.model.EstadoTurno;
import org.ups.medicos.adapters.in.web.generated.model.EventoDisponibilidad;
import org.ups.medicos.adapters.in.web.generated.model.Medico;
import org.ups.medicos.adapters.in.web.generated.model.Turno;

@Component
public class WebMapper {

    public Especialidad toDto(org.ups.medicos.domain.medico.Especialidad especialidad) {
        return new Especialidad(especialidad.getId(), especialidad.getNombre());
    }

    public Consultorio toDto(org.ups.medicos.domain.consultorio.Consultorio consultorio) {
        return new Consultorio(consultorio.getId(), consultorio.getNombre());
    }

    public Medico toDto(org.ups.medicos.domain.medico.Medico medico) {
        return new Medico(
            medico.getId(),
            medico.getNombre(),
            medico.getEspecialidades().stream().map(this::toDto).toList(),
            medico.getConsultorios().stream().map(this::toDto).toList()
        );
    }

    public EstadoTurno toDto(org.ups.medicos.domain.agenda.EstadoTurno estado) {
        return EstadoTurno.fromValue(estado.name());
    }

    public Turno toDto(org.ups.medicos.domain.agenda.Turno turno, org.ups.medicos.domain.consultorio.Consultorio consultorio) {
        return new Turno(
            turno.getId(),
            toDto(consultorio),
            turno.getHoraInicio().toString(),
            turno.getHoraFin().toString(),
            toDto(turno.getEstado())
        );
    }

    public DisponibilidadMedico toDto(org.ups.medicos.application.port.in.DisponibilidadMedico disponibilidad,
                                       java.util.function.Function<String, org.ups.medicos.domain.consultorio.Consultorio> consultorioResolver) {
        var turnos = disponibilidad.turnos().stream()
            .map(turno -> toDto(turno, consultorioResolver.apply(turno.getConsultorioId())))
            .toList();
        return new DisponibilidadMedico(toDto(disponibilidad.medico()), disponibilidad.fecha(), turnos);
    }

    public EventoDisponibilidad toDto(org.ups.medicos.domain.agenda.EventoDisponibilidad evento) {
        return new EventoDisponibilidad(evento.turnoId(), toDto(evento.estado()), evento.ocurridoEn());
    }
}
