package com.universidad.notas.server.exception;

/**
 * SERVIDOR - Excepción para violaciones de reglas de negocio de notas.
 *
 * CLIENT-SERVER: Las reglas de negocio (nota duplicada, corte inválido, etc.)
 * se validan en el SERVIDOR, no en el cliente. El cliente puede hacer
 * validaciones de formato (campo vacío), pero la validación de negocio
 * siempre es responsabilidad del servidor.
 */
public class NotaInvalidaException extends RuntimeException {

    public NotaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
