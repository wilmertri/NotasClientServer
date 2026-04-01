package com.universidad.notas.server.controller.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * SERVIDOR - DTO de salida para el promedio ponderado.
 *
 * CLIENT-SERVER: El servidor calcula el promedio ponderado (lógica de negocio)
 * y devuelve también si el estudiante aprobó. El cliente NO calcula esto:
 * solo muestra el resultado que le da el servidor. Esta es la separación de
 * responsabilidades central del estilo Client-Server.
 */
@Data
@AllArgsConstructor
@Schema(description = "Promedio ponderado de un estudiante en una materia")
public class PromedioResponse {

    @Schema(description = "ID del estudiante", example = "1")
    private Long estudianteId;

    @Schema(description = "Nombre del estudiante", example = "Carlos Martínez")
    private String estudianteNombre;

    @Schema(description = "ID de la materia", example = "1")
    private Long materiaId;

    @Schema(description = "Nombre de la materia", example = "Arquitectura de Software")
    private String materiaNombre;

    @Schema(description = "Promedio ponderado calculado", example = "4.0")
    private Double promedio;

    @Schema(description = "Indica si el estudiante aprobó la materia (promedio >= 3.0)", example = "true")
    private Boolean aprobado;

    @Schema(description = "Notas de los cortes completados")
    private java.util.List<NotaResponse> notas;
}
