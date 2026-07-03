package org.ups.medicos.unit;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.ups.medicos.application.port.in.DisponibilidadMedico;
import org.ups.medicos.application.port.out.ConsultorioRepositoryPort;
import org.ups.medicos.application.port.out.MedicoRepositoryPort;
import org.ups.medicos.application.port.out.TurnoRepositoryPort;
import org.ups.medicos.application.service.ConsultarDisponibilidadMedicoService;
import org.ups.medicos.domain.agenda.EstadoTurno;
import org.ups.medicos.domain.agenda.Turno;
import org.ups.medicos.domain.consultorio.Consultorio;
import org.ups.medicos.domain.medico.Especialidad;
import org.ups.medicos.domain.medico.Medico;
import org.ups.medicos.domain.medico.MedicoNoEncontradoException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ConsultarDisponibilidadStepDefs {

    private final MedicoRepositoryPort medicoRepositoryPort = mock(MedicoRepositoryPort.class);
    private final TurnoRepositoryPort turnoRepositoryPort = mock(TurnoRepositoryPort.class);
    private final ConsultorioRepositoryPort consultorioRepositoryPort = mock(ConsultorioRepositoryPort.class);
    private final ConsultarDisponibilidadMedicoService service = new ConsultarDisponibilidadMedicoService(
        medicoRepositoryPort, turnoRepositoryPort, consultorioRepositoryPort);

    private final Map<String, Consultorio> consultorios = new HashMap<>();
    private final List<Turno> turnosDelMedico = new ArrayList<>();
    private String medicoId;
    private DisponibilidadMedico resultado;
    private Exception excepcionCapturada;

    @Dado("un médico activo {string} con especialidad {string}")
    public void unMedicoActivo(String id, String nombreEspecialidad) {
        this.medicoId = id;
        Medico medico = new Medico(id, "Dra. Prueba", List.of(new Especialidad("esp-1", nombreEspecialidad)), List.of(), true);
        when(medicoRepositoryPort.buscarPorId(id)).thenReturn(Optional.of(medico));
        when(turnoRepositoryPort.buscarPorMedicoYFecha(anyString(), any())).thenAnswer(inv -> turnosDelMedico);
    }

    @Y("el médico tiene un turno {string} en el consultorio activo {string} en estado {string}")
    public void turnoEnConsultorioActivo(String turnoId, String consultorioId, String estado) {
        registrarConsultorio(consultorioId, true);
        agregarTurno(turnoId, consultorioId, estado);
    }

    @Y("el médico tiene un turno {string} en el consultorio inactivo {string} en estado {string}")
    public void turnoEnConsultorioInactivo(String turnoId, String consultorioId, String estado) {
        registrarConsultorio(consultorioId, false);
        agregarTurno(turnoId, consultorioId, estado);
    }

    @Dado("que no existe un médico activo con id {string}")
    public void noExisteMedicoActivo(String id) {
        this.medicoId = id;
        when(medicoRepositoryPort.buscarPorId(id)).thenReturn(Optional.empty());
    }

    @Cuando("se consulta la disponibilidad del médico {string} para la fecha {string}")
    public void seConsultaLaDisponibilidad(String id, String fecha) {
        consultar(id, LocalDate.parse(fecha));
    }

    @Cuando("se consulta la disponibilidad del médico {string} para una fecha pasada")
    public void seConsultaLaDisponibilidadParaUnaFechaPasada(String id) {
        consultar(id, LocalDate.now().minusDays(30));
    }

    private void consultar(String id, LocalDate fecha) {
        try {
            resultado = service.consultar(id, fecha);
        } catch (Exception e) {
            excepcionCapturada = e;
        }
    }

    @Entonces("la respuesta incluye {int} turnos")
    public void laRespuestaIncluyeTurnos(int cantidad) {
        assertThat(resultado.turnos()).hasSize(cantidad);
    }

    @Y("el turno {string} tiene estado {string}")
    public void elTurnoTieneEstado(String turnoId, String estado) {
        assertThat(resultado.turnos())
            .filteredOn(t -> t.getId().equals(turnoId))
            .extracting(Turno::getEstado)
            .containsExactly(EstadoTurno.valueOf(estado));
    }

    @Entonces("se rechaza la consulta por médico no encontrado")
    public void seRechazaLaConsulta() {
        assertThatThrownBy(() -> {
            throw excepcionCapturada;
        }).isInstanceOf(MedicoNoEncontradoException.class);
    }

    @Entonces("la consulta no se rechaza")
    public void laConsultaNoSeRechaza() {
        assertThat(excepcionCapturada).isNull();
        assertThat(resultado).isNotNull();
    }

    private void registrarConsultorio(String id, boolean activo) {
        Consultorio consultorio = new Consultorio(id, "Consultorio " + id, activo);
        consultorios.put(id, consultorio);
        when(consultorioRepositoryPort.buscarPorId(id)).thenReturn(Optional.of(consultorio));
    }

    private void agregarTurno(String turnoId, String consultorioId, String estado) {
        turnosDelMedico.add(new Turno(turnoId, medicoId, consultorioId, LocalDate.now(),
            LocalTime.of(8, 0), LocalTime.of(8, 30), EstadoTurno.valueOf(estado)));
    }
}
