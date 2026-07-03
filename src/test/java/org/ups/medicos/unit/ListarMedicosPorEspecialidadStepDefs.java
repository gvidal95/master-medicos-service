package org.ups.medicos.unit;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import org.ups.medicos.application.port.out.MedicoRepositoryPort;
import org.ups.medicos.application.service.ListarMedicosPorEspecialidadService;
import org.ups.medicos.domain.medico.Especialidad;
import org.ups.medicos.domain.medico.Medico;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ListarMedicosPorEspecialidadStepDefs {

    private final MedicoRepositoryPort medicoRepositoryPort = mock(MedicoRepositoryPort.class);
    private final ListarMedicosPorEspecialidadService service = new ListarMedicosPorEspecialidadService(medicoRepositoryPort);

    private List<Medico> resultado;

    @Dado("que existen médicos activos de la especialidad {string}")
    public void existenMedicosActivosDeLaEspecialidad(String especialidadId) {
        Especialidad especialidad = new Especialidad(especialidadId, "Especialidad de prueba");
        Medico medico1 = new Medico("med-1", "Dra. Uno", List.of(especialidad), List.of(), true);
        Medico medico2 = new Medico("med-2", "Dr. Dos", List.of(especialidad), List.of(), true);
        when(medicoRepositoryPort.listarActivosPorEspecialidad(especialidadId)).thenReturn(List.of(medico1, medico2));
    }

    @Dado("que existen médicos activos en el sistema")
    public void existenMedicosActivosEnElSistema() {
        Especialidad especialidad = new Especialidad("esp-1", "Especialidad de prueba");
        when(medicoRepositoryPort.listarActivos()).thenReturn(List.of(
            new Medico("med-1", "Dra. Uno", List.of(especialidad), List.of(), true),
            new Medico("med-2", "Dr. Dos", List.of(especialidad), List.of(), true),
            new Medico("med-3", "Dr. Tres", List.of(especialidad), List.of(), true)
        ));
    }

    @Dado("que la especialidad {string} no tiene médicos activos")
    public void laEspecialidadNoTieneMedicosActivos(String especialidadId) {
        when(medicoRepositoryPort.listarActivosPorEspecialidad(especialidadId)).thenReturn(List.of());
    }

    @Cuando("se listan los médicos filtrando por la especialidad {string}")
    public void seListanLosMedicosFiltrandoPorLaEspecialidad(String especialidadId) {
        resultado = service.listar(especialidadId);
    }

    @Cuando("se listan los médicos sin filtro de especialidad")
    public void seListanLosMedicosSinFiltro() {
        resultado = service.listar(null);
    }

    @Entonces("la respuesta incluye {int} médicos")
    public void laRespuestaIncluyeMedicos(int cantidad) {
        assertThat(resultado).hasSize(cantidad);
    }

    @Entonces("la respuesta es una lista vacía")
    public void laRespuestaEsUnaListaVacia() {
        assertThat(resultado).isEmpty();
    }
}
