package org.ups.medicos.domain.medico;

public class MedicoNoEncontradoException extends RuntimeException {

    public MedicoNoEncontradoException(String medicoId) {
        super("Médico no encontrado o inactivo: " + medicoId);
    }
}
