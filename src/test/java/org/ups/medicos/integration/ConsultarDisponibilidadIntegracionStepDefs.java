package org.ups.medicos.integration;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.springframework.beans.factory.annotation.Autowired;
import org.ups.medicos.application.port.in.ConsultarDisponibilidadMedicoUseCase;
import org.ups.medicos.application.port.in.DisponibilidadMedico;
import org.ups.medicos.domain.agenda.EstadoTurno;
import org.ups.medicos.domain.agenda.Turno;
import org.ups.medicos.domain.medico.MedicoNoEncontradoException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ConsultarDisponibilidadIntegracionStepDefs {

    @Autowired
    private ConsultarDisponibilidadMedicoUseCase consultarDisponibilidadMedicoUseCase;

    private DisponibilidadMedico resultado;
    private String medicoConsultado;

    @Cuando("se consulta en la base de datos la disponibilidad del médico {string} para hoy")
    public void seConsultaEnLaBaseDeDatos(String medicoId) {
        resultado = consultarDisponibilidadMedicoUseCase.consultar(medicoId, LocalDate.now());
    }

    @Cuando("se intenta consultar en la base de datos la disponibilidad del médico {string} para hoy")
    public void seIntentaConsultarEnLaBaseDeDatos(String medicoId) {
        this.medicoConsultado = medicoId;
    }

    @Entonces("la respuesta incluye el turno {string} en estado {string}")
    public void laRespuestaIncluyeElTurnoEnEstado(String turnoId, String estado) {
        assertThat(resultado.turnos())
            .filteredOn(t -> t.getId().equals(turnoId))
            .extracting(Turno::getEstado)
            .containsExactly(EstadoTurno.valueOf(estado));
    }

    @Y("la respuesta no incluye el turno {string}")
    public void laRespuestaNoIncluyeElTurno(String turnoId) {
        assertThat(resultado.turnos()).noneMatch(t -> t.getId().equals(turnoId));
    }

    @Entonces("la consulta en base de datos se rechaza por médico no encontrado")
    public void laConsultaEnBaseDeDatosSeRechaza() {
        assertThatThrownBy(() -> consultarDisponibilidadMedicoUseCase.consultar(medicoConsultado, LocalDate.now()))
            .isInstanceOf(MedicoNoEncontradoException.class);
    }
}
