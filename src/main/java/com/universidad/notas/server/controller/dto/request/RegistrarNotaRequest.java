package com.universidad.notas.server.controller.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * SERVIDOR - DTO de entrada para registrar una nota.
 *
 * CLIENT-SERVER: Este objeto representa el CONTRATO de entrada del endpoint
 * POST /api/notas. El cliente envía un JSON con esta estructura; el servidor
 * lo valida y lo procesa. El cliente no necesita conocer la entidad Nota de JPA.
 */
@Data
@Schema(description = "Datos para registrar una nueva nota")
public class RegistrarNotaRequest {

    @NotNull(message = "El id del estudiante es obligatorio")
    @Schema(description = "ID del estudiante", example = "1")
    private Long estudianteId;

    @NotNull(message = "El id de la materia es obligatorio")
    @Schema(description = "ID de la materia", example = "1")
    private Long materiaId;

    @NotNull(message = "El corte es obligatorio")
    @Min(value = 1, message = "El corte debe ser 1, 2 o 3")
    @Max(value = 3, message = "El corte debe ser 1, 2 o 3")
    @Schema(description = "Número de corte (1, 2 o 3)", example = "1")
    private Integer corte;

    @NotNull(message = "El valor de la nota es obligatorio")
    @DecimalMin(value = "0.0", message = "La nota no puede ser menor a 0.0")
    @DecimalMax(value = "5.0", message = "La nota no puede ser mayor a 5.0")
    @Schema(description = "Valor de la nota entre 0.0 y 5.0", example = "4.2")
    private Double valor;
}
