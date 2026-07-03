package org.ups.medicos.adapters.in.web.stream;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDate;

@RestController
public class DisponibilidadEventosController {

    private final SseDisponibilidadNotifier notifier;

    public DisponibilidadEventosController(SseDisponibilidadNotifier notifier) {
        this.notifier = notifier;
    }

    @GetMapping(value = "/medicos/{medicoId}/disponibilidad/eventos", produces = "text/event-stream")
    public SseEmitter suscribirDisponibilidadMedico(
        @PathVariable String medicoId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return notifier.suscribir(medicoId, fecha);
    }
}
