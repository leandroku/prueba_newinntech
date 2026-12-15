package com.newinntech.prueba.exception;

public class NotFoundException extends RuntimeException{

    public NotFoundException(String message) {
        super(message);
    }

    /** Mensaje estándar cuando no sabemos qué recurso falta. */
    public NotFoundException(String recurso, Long id) {
        super(recurso + " con id " + id + " no existe");
    }

}
