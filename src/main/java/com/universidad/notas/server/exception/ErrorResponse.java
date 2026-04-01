package com.universidad.notas.server.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * SERVIDOR - DTO de error estándar.
 *
 * CLIENT-SERVER: TODOS los errores del servidor devuelven este formato JSON.
 * El cliente conoce esta estructura y la usa para extraer el mensaje legible
 * que mostrará al usuario. Contrato de error: { "codigo": "...", "mensaje": "..." }
 *
 * El cliente en api-client.js hace: throw new Error(error.mensaje)
 */
@Data
@AllArgsConstructor
@Schema(description = "Respuesta de error del servidor")
public class ErrorResponse {

    @Schema(description = "Código de error", example = "NOTA_DUPLICADA")
    private String codigo;

    @Schema(description = "Mensaje legible del error", example = "Ya existe una nota para ese corte")
    private String mensaje;
}
