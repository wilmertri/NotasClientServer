package com.universidad.notas.server.service;

import com.universidad.notas.server.controller.dto.response.EstudianteResponse;
import com.universidad.notas.server.exception.RecursoNoEncontradoException;
import com.universidad.notas.server.model.Estudiante;
import com.universidad.notas.server.repository.EstudianteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SERVIDOR - Servicio de Estudiante.
 *
 * CLIENT-SERVER: Capa de lógica de negocio del servidor. Convierte las entidades
 * JPA en DTOs antes de enviarlos al controller, que los serializa a JSON.
 * El cliente nunca ve las entidades JPA, solo el JSON resultante.
 */
@Service
@RequiredArgsConstructor
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public List<EstudianteResponse> listarEstudiantes() {
        return estudianteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Estudiante buscarPorId(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ningún estudiante con id: " + id));
    }

    private EstudianteResponse toResponse(Estudiante e) {
        return new EstudianteResponse(e.getId(), e.getNombre(), e.getCodigo(), e.getEmail());
    }
}
