package com.universidad.notas.server.service;

import com.universidad.notas.server.controller.dto.response.MateriaResponse;
import com.universidad.notas.server.exception.RecursoNoEncontradoException;
import com.universidad.notas.server.model.Materia;
import com.universidad.notas.server.repository.MateriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SERVIDOR - Servicio de Materia.
 *
 * CLIENT-SERVER: Intermediario entre el controller (que habla JSON con el cliente)
 * y el repository (que habla SQL con la base de datos). El cliente no conoce
 * ninguna de estas dos capas internas del servidor.
 */
@Service
@RequiredArgsConstructor
public class MateriaService {

    private final MateriaRepository materiaRepository;

    public List<MateriaResponse> listarMaterias() {
        return materiaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Materia buscarPorId(Long id) {
        return materiaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ninguna materia con id: " + id));
    }

    private MateriaResponse toResponse(Materia m) {
        return new MateriaResponse(
                m.getId(), m.getNombre(), m.getCodigo(), m.getCreditos(),
                m.getPesoCorte1(), m.getPesoCorte2(), m.getPesoCorte3()
        );
    }
}
