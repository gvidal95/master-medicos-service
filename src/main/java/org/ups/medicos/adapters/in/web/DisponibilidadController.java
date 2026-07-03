package org.ups.medicos.adapters.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.ups.medicos.application.port.in.ConsultarDisponibilidadMedicoUseCase;
import org.ups.medicos.application.port.out.ConsultorioRepositoryPort;

import java.time.LocalDate;

@RestController
public class DisponibilidadController {

    private final ConsultarDisponibilidadMedicoUseCase consultarDisponibilidadMedicoUseCase;
    private final ConsultorioRepositoryPort consultorioRepositoryPort;
    private final WebMapper webMapper;

    public DisponibilidadController(ConsultarDisponibilidadMedicoUseCase consultarDisponibilidadMedicoUseCase,
                                     ConsultorioRepositoryPort consultorioRepositoryPort,
                                     WebMapper webMapper) {
        this.consultarDisponibilidadMedicoUseCase = consultarDisponibilidadMedicoUseCase;
        this.consultorioRepositoryPort = consultorioRepositoryPort;
        this.webMapper = webMapper;
    }

    @GetMapping("/medicos/{medicoId}/disponibilidad")
    public ResponseEntity<org.ups.medicos.adapters.in.web.generated.model.DisponibilidadMedico> consultarDisponibilidadMedico(
        @PathVariable String medicoId,
        @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate fecha) {
        var disponibilidad = consultarDisponibilidadMedicoUseCase.consultar(medicoId, fecha);
        var dto = webMapper.toDto(disponibilidad, consultorioId ->
            consultorioRepositoryPort.buscarPorId(consultorioId).orElse(null));
        return ResponseEntity.ok(dto);
    }
}
