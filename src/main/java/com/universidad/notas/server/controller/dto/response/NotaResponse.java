package com.universidad.notas.server.controller.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * SERVIDOR - DTO de salida para Nota.
 *
 * CLIENT-SERVER: En lugar de exponer IDs crudos (estudianteId, materiaId),
 * el servidor incluye los nombres legibles. Esto es una decisión de diseño
 * del contrato: el servidor hace el trabajo de enriquecer la respuesta para
 * que el cliente pueda mostrarla directamente sin hacer llamadas adicionales.
 */
@Data
@AllArgsConstructor
@Schema(description = "Información de una nota registrada")
public class NotaResponse {

    @Schema(description = "ID de la nota", example = "1")
    private Long id;

    @Schema(description = "ID del estudiante", example = "1")
    private Long estudianteId;

    @Schema(description = "Nombre del estudiante", example = "Carlos Martínez")
    private String estudianteNombre;

    @Schema(description = "ID de la materia", example = "1")
    private Long materiaId;

    @Schema(description = "Nombre de la materia", example = "Arquitectura de Software")
    private String materiaNombre;

    @Schema(description = "Número de corte (1, 2 o 3)", example = "1")
    private Integer corte;

    @Schema(description = "Valor de la nota entre 0.0 y 5.0", example = "4.2")
    private Double valor;
}
