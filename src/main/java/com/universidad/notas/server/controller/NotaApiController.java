package com.universidad.notas.server.controller;

import com.universidad.notas.server.controller.dto.request.RegistrarNotaRequest;
import com.universidad.notas.server.controller.dto.response.NotaResponse;
import com.universidad.notas.server.controller.dto.response.PromedioResponse;
import com.universidad.notas.server.service.NotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SERVIDOR - Controller REST principal de Notas.
 *
 * CLIENT-SERVER: Este es el componente PROVEEDOR del estilo Client-Server.
 * Expone servicios a través de una interfaz HTTP/JSON bien definida.
 * No sabe quién lo consume ni cuántos clientes existen.
 *
 * Contrato de la API (el "conector" del estilo):
 *   GET  /api/notas?estudianteId={id}                    → Notas de un estudiante
 *   GET  /api/notas/{id}                                 → Una nota específica
 *   POST /api/notas                                      → Registrar nota nueva
 *   GET  /api/notas/promedio?estudianteId={id}&materiaId={id} → Promedio ponderado
 */
@RestController
@RequestMapping("/api/notas")
@RequiredArgsConstructor
@Tag(name = "Notas", description = "Gestión de calificaciones universitarias")
public class NotaApiController {

    private final NotaService notaService;

    @GetMapping
    @Operation(
        summary = "Consultar notas de un estudiante",
        description = "Devuelve todas las notas registradas para un estudiante. " +
                      "El cliente muestra estas notas en una tabla."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de notas (puede estar vacía)"),
        @ApiResponse(responseCode = "404", description = "Estudiante no encontrado",
                     content = @Content(schema = @Schema(implementation = com.universidad.notas.server.exception.ErrorResponse.class)))
    })
    public ResponseEntity<List<NotaResponse>> consultarNotas(
            @Parameter(description = "ID del estudiante", required = true, example = "1")
            @RequestParam Long estudianteId) {
        // CLIENT-SERVER: El servidor solo devuelve JSON — nunca genera HTML ni vistas.
        return ResponseEntity.ok(notaService.consultarNotas(estudianteId));
    }

    @PostMapping
    @Operation(
        summary = "Registrar una nota",
        description = "Registra una nueva nota para un estudiante en un corte. " +
                      "El servidor valida las reglas de negocio (nota entre 0-5, no duplicar)."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Nota registrada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o nota ya existe",
                     content = @Content(schema = @Schema(implementation = com.universidad.notas.server.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Estudiante o materia no encontrados",
                     content = @Content(schema = @Schema(implementation = com.universidad.notas.server.exception.ErrorResponse.class)))
    })
    public ResponseEntity<NotaResponse> registrarNota(
            @Valid @RequestBody RegistrarNotaRequest request) {
        // CLIENT-SERVER: HTTP 201 Created indica que se creó un nuevo recurso.
        // El cliente puede mostrar la nota creada con los datos que devuelve el servidor.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(notaService.registrarNota(request));
    }

    @GetMapping("/promedio")
    @Operation(
        summary = "Calcular promedio ponderado",
        description = "Calcula el promedio ponderado de un estudiante en una materia, " +
                      "usando los pesos de cada corte definidos en la materia. " +
                      "También indica si el estudiante aprobó (promedio >= 3.0). " +
                      "LÓGICA DE NEGOCIO: el cálculo lo hace el servidor, no el cliente."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Promedio calculado"),
        @ApiResponse(responseCode = "400", description = "El estudiante no tiene notas en esa materia",
                     content = @Content(schema = @Schema(implementation = com.universidad.notas.server.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Estudiante o materia no encontrados",
                     content = @Content(schema = @Schema(implementation = com.universidad.notas.server.exception.ErrorResponse.class)))
    })
    public ResponseEntity<PromedioResponse> calcularPromedio(
            @Parameter(description = "ID del estudiante", required = true, example = "1")
            @RequestParam Long estudianteId,
            @Parameter(description = "ID de la materia", required = true, example = "1")
            @RequestParam Long materiaId) {
        return ResponseEntity.ok(notaService.calcularPromedio(estudianteId, materiaId));
    }
}
