package org.ups.medicos.unit;

import org.junit.jupiter.api.Test;
import org.ups.medicos.adapters.out.persistence.CitaJpaEntity;
import org.ups.medicos.adapters.out.persistence.CitaRepositoryAdapter;
import org.ups.medicos.adapters.out.persistence.CitaSpringDataRepository;
import org.ups.medicos.adapters.out.persistence.PersistenceMapper;
import org.ups.medicos.domain.agenda.Cita;
import org.ups.medicos.domain.agenda.EstadoCita;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CitaRepositoryAdapterTest {

    private final CitaSpringDataRepository repository = mock(CitaSpringDataRepository.class);
    private final PersistenceMapper mapper = new PersistenceMapper();
    private final CitaRepositoryAdapter adapter = new CitaRepositoryAdapter(repository, mapper);

    @Test
    void buscarActivaPorTurnoDelegaEnElRepositorioConEstadoConfirmada() {
        OffsetDateTime creada = OffsetDateTime.now();
        CitaJpaEntity entity = new CitaJpaEntity("cita-1", "turno-1", EstadoCita.CONFIRMADA, creada);
        when(repository.findByTurnoIdAndEstado("turno-1", EstadoCita.CONFIRMADA)).thenReturn(Optional.of(entity));

        Optional<Cita> resultado = adapter.buscarActivaPorTurno("turno-1");

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo("cita-1");
        assertThat(resultado.get().getTurnoId()).isEqualTo("turno-1");
    }

    @Test
    void buscarActivaPorTurnoRetornaVacioSiNoHayCitaConfirmada() {
        when(repository.findByTurnoIdAndEstado("turno-2", EstadoCita.CONFIRMADA)).thenReturn(Optional.empty());

        assertThat(adapter.buscarActivaPorTurno("turno-2")).isEmpty();
    }

    @Test
    void guardarPersisteYRetornaElDominio() {
        OffsetDateTime creada = OffsetDateTime.now();
        Cita cita = new Cita("cita-1", "turno-1", EstadoCita.CONFIRMADA, creada);
        CitaJpaEntity guardada = new CitaJpaEntity("cita-1", "turno-1", EstadoCita.CONFIRMADA, creada);
        when(repository.save(org.mockito.ArgumentMatchers.any(CitaJpaEntity.class))).thenReturn(guardada);

        Cita resultado = adapter.guardar(cita);

        assertThat(resultado.getId()).isEqualTo("cita-1");
        verify(repository).save(org.mockito.ArgumentMatchers.any(CitaJpaEntity.class));
    }
}
