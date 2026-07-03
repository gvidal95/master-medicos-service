package org.ups.medicos.domain.consultorio;

import java.util.Objects;

public class Consultorio {

    private final String id;
    private final String nombre;
    private final boolean activo;

    public Consultorio(String id, String nombre, boolean activo) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del consultorio no puede estar vacío");
        }
        this.id = id;
        this.nombre = nombre;
        this.activo = activo;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Consultorio that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
