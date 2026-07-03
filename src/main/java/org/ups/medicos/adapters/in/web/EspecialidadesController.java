package org.ups.medicos.adapters.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.ups.medicos.adapters.in.web.generated.model.Especialidad;
import org.ups.medicos.application.port.out.EspecialidadRepositoryPort;

import java.util.List;

@RestController
public class EspecialidadesController {

    private final EspecialidadRepositoryPort especialidadRepositoryPort;
    private final WebMapper webMapper;

    public EspecialidadesController(EspecialidadRepositoryPort especialidadRepositoryPort, WebMapper webMapper) {
        this.especialidadRepositoryPort = especialidadRepositoryPort;
        this.webMapper = webMapper;
    }

    @GetMapping("/especialidades")
    public ResponseEntity<List<Especialidad>> listarEspecialidades() {
        var dtos = especialidadRepositoryPort.listarTodas().stream().map(webMapper::toDto).toList();
        return ResponseEntity.ok(dtos);
    }
}
