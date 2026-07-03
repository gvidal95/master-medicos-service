package org.ups.medicos.integration;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.springframework.beans.factory.annotation.Autowired;
import org.ups.medicos.adapters.out.persistence.MedicoJpaEntity;
import org.ups.medicos.adapters.out.persistence.MedicoSpringDataRepository;
import org.ups.medicos.application.port.in.ConsultarDisponibilidadMedicoUseCase;
import org.ups.medicos.application.port.in.ListarMedicosPorEspecialidadUseCase;
import org.ups.medicos.domain.medico.Medico;
import org.ups.medicos.domain.medico.MedicoNoEncontradoException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ListarMedicosIntegracionStepDefs {

    @Autowired
    private ListarMedicosPorEspecialidadUseCase listarMedicosPorEspecialidadUseCase;

    @Autowired
    private ConsultarDisponibilidadMedicoUseCase consultarDisponibilidadMedicoUseCase;

    @Autowired
    private MedicoSpringDataRepository medicoSpringDataRepository;

    private List<Medico> resultado;

    @Cuando("se listan en la base de datos los médicos de la especialidad {string}")
    public void seListanEnLaBaseDeDatosLosMedicosDeLaEspecialidad(String especialidadId) {
        resultado = listarMedicosPorEspecialidadUseCase.listar(especialidadId);
    }

    @Cuando("se listan en la base de datos todos los médicos activos")
    public void seListanEnLaBaseDeDatosTodosLosMedicosActivos() {
        resultado = listarMedicosPorEspecialidadUseCase.listar(null);
    }

    @Cuando("se da de baja al médico {string} directamente en la base de datos")
    public void seDaDeBajaAlMedicoDirectamenteEnLaBaseDeDatos(String medicoId) {
        MedicoJpaEntity medico = medicoSpringDataRepository.findById(medicoId).orElseThrow();
        medico.setActivo(false);
        medicoSpringDataRepository.save(medico);
    }

    @Entonces("la respuesta de base de datos incluye al médico {string}")
    public void laRespuestaDeBaseDeDatosIncluyeAlMedico(String medicoId) {
        assertThat(resultado).anyMatch(m -> m.getId().equals(medicoId));
    }

    @Y("la respuesta de base de datos no incluye al médico {string}")
    public void laRespuestaDeBaseDeDatosNoIncluyeAlMedico(String medicoId) {
        assertThat(resultado).noneMatch(m -> m.getId().equals(medicoId));
    }

    @Y("el médico {string} de la respuesta tiene {int} especialidades")
    public void elMedicoDeLaRespuestaTieneEspecialidades(String medicoId, int cantidad) {
        assertThat(resultado)
            .filteredOn(m -> m.getId().equals(medicoId))
            .first()
            .satisfies(m -> assertThat(m.getEspecialidades()).hasSize(cantidad));
    }

    @Y("la consulta de disponibilidad del médico {string} se rechaza por médico no encontrado")
    public void laConsultaDeDisponibilidadDelMedicoSeRechazaPorMedicoNoEncontrado(String medicoId) {
        assertThatThrownBy(() -> consultarDisponibilidadMedicoUseCase.consultar(medicoId, LocalDate.now()))
            .isInstanceOf(MedicoNoEncontradoException.class);
    }
}
