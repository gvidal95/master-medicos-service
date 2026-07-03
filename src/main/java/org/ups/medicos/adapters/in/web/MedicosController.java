package org.ups.medicos.adapters.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.ups.medicos.adapters.in.web.generated.model.Medico;
import org.ups.medicos.application.port.in.ListarMedicosPorEspecialidadUseCase;

import java.util.List;

@RestController
public class MedicosController {

    private final ListarMedicosPorEspecialidadUseCase listarMedicosPorEspecialidadUseCase;
    private final WebMapper webMapper;

    public MedicosController(ListarMedicosPorEspecialidadUseCase listarMedicosPorEspecialidadUseCase, WebMapper webMapper) {
        this.listarMedicosPorEspecialidadUseCase = listarMedicosPorEspecialidadUseCase;
        this.webMapper = webMapper;
    }

    @GetMapping("/medicos")
    public ResponseEntity<List<Medico>> listarMedicos(@RequestParam(required = false) String especialidadId) {
        var dtos = listarMedicosPorEspecialidadUseCase.listar(especialidadId).stream().map(webMapper::toDto).toList();
        return ResponseEntity.ok(dtos);
    }
}
