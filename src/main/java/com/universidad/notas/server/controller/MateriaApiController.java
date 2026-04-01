package com.universidad.notas.server.controller;

import com.universidad.notas.server.controller.dto.response.MateriaResponse;
import com.universidad.notas.server.service.MateriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * SERVIDOR - Controller REST de Materias.
 *
 * CLIENT-SERVER: Componente del servidor que expone datos de materias como JSON.
 * El cliente consulta este endpoint al cargar el formulario de registro de notas
 * para poblar el dropdown de materias disponibles.
 *
 * Endpoint expuesto:
 *   GET /api/materias → Lista todas las materias
 */
@RestController
@RequestMapping("/api/materias")
@RequiredArgsConstructor
@Tag(name = "Materias", description = "Consulta de materias disponibles")
public class MateriaApiController {

    private final MateriaService materiaService;

    @GetMapping
    @Operation(
        summary = "Listar todas las materias",
        description = "Devuelve la lista de materias con sus pesos por corte. " +
                      "El cliente usa esta lista para poblar el dropdown de materias."
    )
    public ResponseEntity<List<MateriaResponse>> listarMaterias() {
        // CLIENT-SERVER: El servidor solo devuelve JSON — el cliente decide cómo renderizarlo.
        return ResponseEntity.ok(materiaService.listarMaterias());
    }
}
