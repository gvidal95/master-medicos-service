package org.ups.medicos.unit;

import org.junit.jupiter.api.Test;
import org.ups.medicos.domain.agenda.Cita;
import org.ups.medicos.domain.agenda.EstadoCita;
import org.ups.medicos.domain.agenda.EstadoTurno;
import org.ups.medicos.domain.agenda.Turno;
import org.ups.medicos.domain.consultorio.Consultorio;
import org.ups.medicos.domain.medico.Especialidad;
import org.ups.medicos.domain.medico.Medico;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainValidationTest {

    @Test
    void especialidadRechazaNombreVacio() {
        assertThatThrownBy(() -> new Especialidad("esp-1", " "))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void especialidadIgualdadPorId() {
        Especialidad a = new Especialidad("esp-1", "Pediatría");
        Especialidad b = new Especialidad("esp-1", "Otro nombre");
        Especialidad c = new Especialidad("esp-2", "Pediatría");

        assertThat(a).isEqualTo(a);
        assertThat(a).isEqualTo(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a).isNotEqualTo(null);
        assertThat(a).isNotEqualTo("otro-tipo");
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void consultorioRechazaNombreVacio() {
        assertThatThrownBy(() -> new Consultorio("cons-1", "", true))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void consultorioIgualdadPorId() {
        Consultorio a = new Consultorio("cons-1", "Consultorio A", true);
        Consultorio b = new Consultorio("cons-1", "Otro", false);
        Consultorio c = new Consultorio("cons-2", "Consultorio A", true);

        assertThat(a).isEqualTo(a);
        assertThat(a).isEqualTo(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a).isNotEqualTo(null);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
        assertThat(a.isActivo()).isTrue();
    }

    @Test
    void medicoRechazaNombreVacio() {
        Especialidad especialidad = new Especialidad("esp-1", "Pediatría");
        assertThatThrownBy(() -> new Medico("med-1", " ", List.of(especialidad), List.of(), true))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void medicoRequiereAlMenosUnaEspecialidad() {
        assertThatThrownBy(() -> new Medico("med-1", "Dra. Prueba", List.of(), List.of(), true))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Medico("med-1", "Dra. Prueba", null, List.of(), true))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void medicoIgualdadPorIdYConsultoriosNulos() {
        Especialidad especialidad = new Especialidad("esp-1", "Pediatría");
        Medico a = new Medico("med-1", "Dra. Prueba", List.of(especialidad), null, true);
        Medico b = new Medico("med-1", "Otro nombre", List.of(especialidad), List.of(), false);
        Medico c = new Medico("med-2", "Dra. Prueba", List.of(especialidad), List.of(), true);

        assertThat(a.getConsultorios()).isEmpty();
        assertThat(a).isEqualTo(a);
        assertThat(a).isEqualTo(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a).isNotEqualTo(null);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
        assertThat(a.tieneEspecialidad("esp-1")).isTrue();
        assertThat(a.tieneEspecialidad("esp-9")).isFalse();
    }

    @Test
    void turnoRechazaHoraInicioNoAnteriorAHoraFin() {
        assertThatThrownBy(() -> new Turno("turno-1", "med-1", "cons-1", LocalDate.now(),
            LocalTime.of(9, 0), LocalTime.of(8, 0), EstadoTurno.DISPONIBLE))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void turnoCambiaDeEstadoYUsaDisponiblePorDefecto() {
        Turno turno = new Turno("turno-1", "med-1", "cons-1", LocalDate.now(),
            LocalTime.of(8, 0), LocalTime.of(8, 30), null);
        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.DISPONIBLE);

        turno.ocupar();
        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.OCUPADO);

        turno.liberar();
        assertThat(turno.getEstado()).isEqualTo(EstadoTurno.DISPONIBLE);
    }

    @Test
    void turnoIgualdadPorId() {
        Turno a = new Turno("turno-1", "med-1", "cons-1", LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(8, 30), EstadoTurno.DISPONIBLE);
        Turno b = new Turno("turno-1", "med-2", "cons-2", LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoTurno.OCUPADO);
        Turno c = new Turno("turno-2", "med-1", "cons-1", LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(8, 30), EstadoTurno.DISPONIBLE);

        assertThat(a).isEqualTo(a);
        assertThat(a).isEqualTo(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a).isNotEqualTo(null);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void citaRechazaTurnoIdVacio() {
        assertThatThrownBy(() -> new Cita("cita-1", " ", EstadoCita.CONFIRMADA, OffsetDateTime.now()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void citaUsaConfirmadaPorDefectoYExponeEstaActiva() {
        OffsetDateTime creada = OffsetDateTime.now();
        Cita confirmada = new Cita("cita-1", "turno-1", null, creada);
        assertThat(confirmada.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
        assertThat(confirmada.estaActiva()).isTrue();
        assertThat(confirmada.getTurnoId()).isEqualTo("turno-1");
        assertThat(confirmada.getCreadaEn()).isEqualTo(creada);

        Cita cancelada = new Cita("cita-2", "turno-2", EstadoCita.CANCELADA, creada);
        assertThat(cancelada.estaActiva()).isFalse();
    }

    @Test
    void citaIgualdadPorId() {
        OffsetDateTime creada = OffsetDateTime.now();
        Cita a = new Cita("cita-1", "turno-1", EstadoCita.CONFIRMADA, creada);
        Cita b = new Cita("cita-1", "turno-2", EstadoCita.CANCELADA, creada);
        Cita c = new Cita("cita-2", "turno-1", EstadoCita.CONFIRMADA, creada);

        assertThat(a).isEqualTo(a);
        assertThat(a).isEqualTo(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a).isNotEqualTo(null);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }
}
