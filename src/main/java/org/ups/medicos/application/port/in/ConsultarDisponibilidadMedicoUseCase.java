package org.ups.medicos.application.port.in;

import org.ups.medicos.domain.medico.MedicoNoEncontradoException;

import java.time.LocalDate;

public interface ConsultarDisponibilidadMedicoUseCase {

    /**
     * @throws MedicoNoEncontradoException si el médico no existe o está inactivo (FR-008)
     */
    DisponibilidadMedico consultar(String medicoId, LocalDate fecha);
}
