package com.universidad.notas.server.controller.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * SERVIDOR - DTO de salida para Materia.
 *
 * CLIENT-SERVER: El cliente necesita los IDs para construir los formularios
 * (dropdowns) y los nombres para mostrarlos al usuario. Los pesos de los
 * cortes se exponen para que el cliente pueda mostrar información de contexto,
 * pero el CÁLCULO del promedio siempre lo hace el servidor.
 */
@Data
@AllArgsConstructor
@Schema(description = "Información de una materia")
public class MateriaResponse {

    @Schema(description = "ID de la materia", example = "1")
    private Long id;

    @Schema(description = "Nombre de la materia", example = "Arquitectura de Software")
    private String nombre;

    @Schema(description = "Código de la materia", example = "ARQ-301")
    private String codigo;

    @Schema(description = "Número de créditos", example = "3")
    private Integer creditos;

    @Schema(description = "Peso del corte 1 en porcentaje", example = "30")
    private Integer pesoCorte1;

    @Schema(description = "Peso del corte 2 en porcentaje", example = "30")
    private Integer pesoCorte2;

    @Schema(description = "Peso del corte 3 en porcentaje", example = "40")
    private Integer pesoCorte3;
}
