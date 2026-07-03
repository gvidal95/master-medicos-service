package org.ups.medicos.adapters.in.web.stream;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.ups.medicos.application.port.out.DisponibilidadNotifierPort;
import org.ups.medicos.domain.agenda.EventoDisponibilidad;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class SseDisponibilidadNotifier implements DisponibilidadNotifierPort {

    private static final long SIN_TIMEOUT = 0L;

    private final Map<Suscripcion, List<SseEmitter>> emittersPorSuscripcion = new ConcurrentHashMap<>();

    public SseEmitter suscribir(String medicoId, LocalDate fecha) {
        SseEmitter emitter = new SseEmitter(SIN_TIMEOUT);
        Suscripcion suscripcion = new Suscripcion(medicoId, fecha);
        List<SseEmitter> emitters = emittersPorSuscripcion.computeIfAbsent(suscripcion, s -> new CopyOnWriteArrayList<>());
        emitters.add(emitter);

        Runnable limpiar = () -> emitters.remove(emitter);
        emitter.onCompletion(limpiar);
        emitter.onTimeout(limpiar);
        emitter.onError(e -> limpiar.run());

        return emitter;
    }

    @Override
    public void publicar(String medicoId, LocalDate fecha, EventoDisponibilidad evento) {
        Suscripcion suscripcion = new Suscripcion(medicoId, fecha);
        List<SseEmitter> emitters = emittersPorSuscripcion.get(suscripcion);
        if (emitters == null || emitters.isEmpty()) {
            return;
        }
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name("disponibilidad").data(evento));
            } catch (Exception e) {
                emitters.remove(emitter);
            }
        }
    }

    public Set<Suscripcion> suscripcionesActivas() {
        emittersPorSuscripcion.values().removeIf(List::isEmpty);
        return Set.copyOf(emittersPorSuscripcion.keySet());
    }

    public record Suscripcion(String medicoId, LocalDate fecha) {
    }
}
