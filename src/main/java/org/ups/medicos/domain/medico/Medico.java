package org.ups.medicos.domain.medico;

import org.ups.medicos.domain.consultorio.Consultorio;

import java.util.List;
import java.util.Objects;

public class Medico {

    private final String id;
    private final String nombre;
    private final List<Especialidad> especialidades;
    private final List<Consultorio> consultorios;
    private final boolean activo;

    public Medico(String id, String nombre, List<Especialidad> especialidades, List<Consultorio> consultorios, boolean activo) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del médico no puede estar vacío");
        }
        if (especialidades == null || especialidades.isEmpty()) {
            throw new IllegalArgumentException("Un médico debe tener al menos una especialidad");
        }
        this.id = id;
        this.nombre = nombre;
        this.especialidades = List.copyOf(especialidades);
        this.consultorios = consultorios == null ? List.of() : List.copyOf(consultorios);
        this.activo = activo;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Especialidad> getEspecialidades() {
        return especialidades;
    }

    public List<Consultorio> getConsultorios() {
        return consultorios;
    }

    public boolean isActivo() {
        return activo;
    }

    public boolean tieneEspecialidad(String especialidadId) {
        return especialidades.stream().anyMatch(e -> Objects.equals(e.getId(), especialidadId));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Medico medico)) return false;
        return Objects.equals(id, medico.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
