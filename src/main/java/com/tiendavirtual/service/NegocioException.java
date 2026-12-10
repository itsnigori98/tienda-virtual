package com.tiendavirtual.service;

/** Error de una regla de negocio, con un mensaje pensado para mostrarse al usuario. */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
