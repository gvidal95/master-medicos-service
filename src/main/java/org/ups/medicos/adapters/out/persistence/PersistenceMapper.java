package org.ups.medicos.adapters.out.persistence;

import org.springframework.stereotype.Component;
import org.ups.medicos.domain.agenda.Cita;
import org.ups.medicos.domain.agenda.Turno;
import org.ups.medicos.domain.consultorio.Consultorio;
import org.ups.medicos.domain.medico.Especialidad;
import org.ups.medicos.domain.medico.Medico;

import java.util.List;

@Component
public class PersistenceMapper {

    public Especialidad toDomain(EspecialidadJpaEntity entity) {
        return new Especialidad(entity.getId(), entity.getNombre());
    }

    public Consultorio toDomain(ConsultorioJpaEntity entity) {
        return new Consultorio(entity.getId(), entity.getNombre(), entity.isActivo());
    }

    public Medico toDomain(MedicoJpaEntity entity) {
        List<Especialidad> especialidades = entity.getEspecialidades().stream()
            .map(this::toDomain)
            .toList();
        List<Consultorio> consultorios = entity.getConsultorios().stream()
            .map(this::toDomain)
            .toList();
        return new Medico(entity.getId(), entity.getNombre(), especialidades, consultorios, entity.isActivo());
    }

    public Turno toDomain(TurnoJpaEntity entity) {
        return new Turno(entity.getId(), entity.getMedicoId(), entity.getConsultorioId(),
            entity.getFecha(), entity.getHoraInicio(), entity.getHoraFin(), entity.getEstado());
    }

    public TurnoJpaEntity toJpa(Turno turno) {
        return new TurnoJpaEntity(turno.getId(), turno.getMedicoId(), turno.getConsultorioId(),
            turno.getFecha(), turno.getHoraInicio(), turno.getHoraFin(), turno.getEstado());
    }

    public Cita toDomain(CitaJpaEntity entity) {
        return new Cita(entity.getId(), entity.getTurnoId(), entity.getEstado(), entity.getCreadaEn());
    }

    public CitaJpaEntity toJpa(Cita cita) {
        return new CitaJpaEntity(cita.getId(), cita.getTurnoId(), cita.getEstado(), cita.getCreadaEn());
    }
}
