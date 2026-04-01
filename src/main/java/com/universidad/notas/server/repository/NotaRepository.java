package com.universidad.notas.server.repository;

import com.universidad.notas.server.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * SERVIDOR - Repositorio de Nota.
 *
 * CLIENT-SERVER: Queries específicas del dominio. El servidor encapsula cómo
 * se almacenan y consultan los datos; el cliente solo ve el resultado como JSON.
 */
public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findByEstudianteId(Long estudianteId);

    List<Nota> findByEstudianteIdAndMateriaId(Long estudianteId, Long materiaId);

    Optional<Nota> findByEstudianteIdAndMateriaIdAndCorte(Long estudianteId, Long materiaId, Integer corte);
}
