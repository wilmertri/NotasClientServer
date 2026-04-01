package com.universidad.notas.server.exception;

/**
 * SERVIDOR - Excepción cuando un recurso no existe en la BD.
 *
 * CLIENT-SERVER: Cuando el servidor lanza esta excepción, el GlobalExceptionHandler
 * la convierte en una respuesta HTTP 404 con JSON. El cliente recibe ese JSON
 * y muestra un mensaje amigable al usuario.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
