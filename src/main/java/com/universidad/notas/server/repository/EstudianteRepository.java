package com.universidad.notas.server.repository;

import com.universidad.notas.server.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * SERVIDOR - Repositorio de Estudiante.
 *
 * CLIENT-SERVER: El cliente NUNCA accede directamente a la base de datos.
 * Toda consulta de datos pasa por: Cliente → HTTP → Controller → Service → Repository → BD.
 */
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
}
