package org.ups.medicos.adapters.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.ups.medicos.adapters.in.web.generated.model.Error;
import org.ups.medicos.domain.medico.MedicoNoEncontradoException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MedicoNoEncontradoException.class)
    public ResponseEntity<Error> handleMedicoNoEncontrado(MedicoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new Error(ex.getMessage()));
    }
}
