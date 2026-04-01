package com.universidad.notas.server.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * SERVIDOR - Manejador global de excepciones.
 *
 * CLIENT-SERVER: Este componente garantiza que el servidor SIEMPRE responda con
 * JSON, incluso cuando hay errores. El cliente depende de recibir un JSON con
 * { "codigo": "...", "mensaje": "..." } para mostrar mensajes amigables.
 *
 * Sin este manejador, Spring podría devolver HTML de error (Whitelabel Error Page),
 * rompiendo el contrato con el cliente que espera JSON.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 404 - Recurso no encontrado (estudiante o materia inexistente)
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleRecursoNoEncontrado(RecursoNoEncontradoException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("RECURSO_NO_ENCONTRADO", ex.getMessage()));
    }

    /**
     * 400 - Regla de negocio violada (nota duplicada, etc.)
     */
    @ExceptionHandler(NotaInvalidaException.class)
    public ResponseEntity<ErrorResponse> handleNotaInvalida(NotaInvalidaException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("NOTA_INVALIDA", ex.getMessage()));
    }

    /**
     * 400 - Validación de Bean Validation fallida (@NotNull, @Min, @Max, etc.)
     * CLIENT-SERVER: El servidor valida el formato del JSON de entrada.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidacion(MethodArgumentNotValidException ex) {
        String mensajes = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("DATOS_INVALIDOS", mensajes));
    }

    /**
     * 500 - Error inesperado del servidor
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("ERROR_INTERNO", "Error interno del servidor: " + ex.getMessage()));
    }
}
