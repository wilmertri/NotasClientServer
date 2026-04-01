package com.universidad.notas.server.controller;

import com.universidad.notas.server.controller.dto.response.EstudianteResponse;
import com.universidad.notas.server.service.EstudianteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * SERVIDOR - Controller REST de Estudiantes.
 *
 * CLIENT-SERVER: @RestController garantiza que este componente SOLO devuelve JSON.
 * Nunca genera HTML. El cliente web llama a GET /api/estudiantes para poblar
 * los dropdowns de sus formularios.
 *
 * Endpoint expuesto:
 *   GET /api/estudiantes → Lista todos los estudiantes (para dropdowns del cliente)
 */
@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
@Tag(name = "Estudiantes", description = "Consulta de estudiantes registrados")
public class EstudianteApiController {

    private final EstudianteService estudianteService;

    @GetMapping
    @Operation(
        summary = "Listar todos los estudiantes",
        description = "Devuelve la lista completa de estudiantes. " +
                      "El cliente usa esta lista para poblar los dropdowns de selección."
    )
    public ResponseEntity<List<EstudianteResponse>> listarEstudiantes() {
        // CLIENT-SERVER: El servidor solo devuelve JSON — el cliente decide cómo renderizarlo.
        return ResponseEntity.ok(estudianteService.listarEstudiantes());
    }
}
