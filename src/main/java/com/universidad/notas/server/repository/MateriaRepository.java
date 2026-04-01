package com.universidad.notas.server.repository;

import com.universidad.notas.server.model.Materia;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * SERVIDOR - Repositorio de Materia.
 *
 * CLIENT-SERVER: El acceso a la base de datos es responsabilidad exclusiva del servidor.
 * El cliente desconoce el esquema de la BD; solo conoce el contrato JSON de la API.
 */
public interface MateriaRepository extends JpaRepository<Materia, Long> {
}
