package org.ups.medicos.application.service;

import org.springframework.stereotype.Service;
import org.ups.medicos.application.port.in.ConsultarDisponibilidadMedicoUseCase;
import org.ups.medicos.application.port.in.DisponibilidadMedico;
import org.ups.medicos.application.port.out.ConsultorioRepositoryPort;
import org.ups.medicos.application.port.out.MedicoRepositoryPort;
import org.ups.medicos.application.port.out.TurnoRepositoryPort;
import org.ups.medicos.domain.agenda.Turno;
import org.ups.medicos.domain.consultorio.Consultorio;
import org.ups.medicos.domain.medico.Medico;
import org.ups.medicos.domain.medico.MedicoNoEncontradoException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ConsultarDisponibilidadMedicoService implements ConsultarDisponibilidadMedicoUseCase {

    private final MedicoRepositoryPort medicoRepositoryPort;
    private final TurnoRepositoryPort turnoRepositoryPort;
    private final ConsultorioRepositoryPort consultorioRepositoryPort;

    public ConsultarDisponibilidadMedicoService(MedicoRepositoryPort medicoRepositoryPort,
                                                 TurnoRepositoryPort turnoRepositoryPort,
                                                 ConsultorioRepositoryPort consultorioRepositoryPort) {
        this.medicoRepositoryPort = medicoRepositoryPort;
        this.turnoRepositoryPort = turnoRepositoryPort;
        this.consultorioRepositoryPort = consultorioRepositoryPort;
    }

    @Override
    public DisponibilidadMedico consultar(String medicoId, LocalDate fecha) {
        Medico medico = medicoRepositoryPort.buscarPorId(medicoId)
            .filter(Medico::isActivo)
            .orElseThrow(() -> new MedicoNoEncontradoException(medicoId));

        List<Turno> turnos = turnoRepositoryPort.buscarPorMedicoYFecha(medicoId, fecha).stream()
            .filter(this::consultorioActivo)
            .toList();

        return new DisponibilidadMedico(medico, fecha, turnos);
    }

    private boolean consultorioActivo(Turno turno) {
        return consultorioRepositoryPort.buscarPorId(turno.getConsultorioId())
            .map(Consultorio::isActivo)
            .orElse(false);
    }
}
