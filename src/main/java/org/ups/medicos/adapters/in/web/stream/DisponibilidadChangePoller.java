package org.ups.medicos.adapters.in.web.stream;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.ups.medicos.application.port.out.TurnoRepositoryPort;
import org.ups.medicos.domain.agenda.EstadoTurno;
import org.ups.medicos.domain.agenda.EventoDisponibilidad;
import org.ups.medicos.domain.agenda.Turno;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Detecta cambios de estado de Turno (p. ej. producidos por la confirmación o
 * cancelación de una Cita) y los propaga por SSE, incluso si el cambio se originó
 * directamente en la base de datos (ver Escenario 3 de quickstart.md, ya que el
 * flujo de confirmación de citas es una historia de usuario separada y fuera de
 * alcance de esta funcionalidad).
 */
@Component
public class DisponibilidadChangePoller {

    private final TurnoRepositoryPort turnoRepositoryPort;
    private final SseDisponibilidadNotifier notifier;
    private final Map<SseDisponibilidadNotifier.Suscripcion, Map<String, EstadoTurno>> ultimoEstadoConocido = new ConcurrentHashMap<>();

    public DisponibilidadChangePoller(TurnoRepositoryPort turnoRepositoryPort, SseDisponibilidadNotifier notifier) {
        this.turnoRepositoryPort = turnoRepositoryPort;
        this.notifier = notifier;
    }

    @Scheduled(fixedDelay = 2000)
    public void detectarCambios() {
        for (SseDisponibilidadNotifier.Suscripcion suscripcion : notifier.suscripcionesActivas()) {
            var turnos = turnoRepositoryPort.buscarPorMedicoYFecha(suscripcion.medicoId(), suscripcion.fecha());
            var estadoPrevio = ultimoEstadoConocido.computeIfAbsent(suscripcion, s -> new ConcurrentHashMap<>());

            for (Turno turno : turnos) {
                EstadoTurno estadoAnterior = estadoPrevio.put(turno.getId(), turno.getEstado());
                if (estadoAnterior != null && estadoAnterior != turno.getEstado()) {
                    notifier.publicar(suscripcion.medicoId(), suscripcion.fecha(),
                        new EventoDisponibilidad(turno.getId(), turno.getEstado(), OffsetDateTime.now()));
                }
            }
        }
    }
}
