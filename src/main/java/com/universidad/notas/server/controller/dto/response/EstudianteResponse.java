package com.universidad.notas.server.controller.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * SERVIDOR - DTO de salida para Estudiante.
 *
 * CLIENT-SERVER: Este objeto define exactamente qué campos del estudiante
 * expone el servidor en su API. Si mañana se agrega un campo privado (contraseña,
 * datos sensibles) a la entidad Estudiante, NO aparecerá en el JSON a menos que
 * se agregue explícitamente aquí. El cliente solo ve lo que el servidor decide exponer.
 */
@Data
@AllArgsConstructor
@Schema(description = "Información de un estudiante")
public class EstudianteResponse {

    @Schema(description = "ID del estudiante", example = "1")
    private Long id;

    @Schema(description = "Nombre completo", example = "Carlos Martínez")
    private String nombre;

    @Schema(description = "Código universitario", example = "20241001")
    private String codigo;

    @Schema(description = "Correo institucional", example = "carlos.martinez@unisabana.edu.co")
    private String email;
}
