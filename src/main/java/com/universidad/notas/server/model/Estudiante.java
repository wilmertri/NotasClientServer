package com.universidad.notas.server.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SERVIDOR - Entidad de dominio: Estudiante.
 *
 * CLIENT-SERVER: Esta clase vive únicamente en el servidor. El cliente NUNCA
 * accede a esta clase Java — solo conoce su representación JSON cuando el
 * servidor responde a una petición HTTP GET /api/estudiantes.
 */
@Entity
@Table(name = "estudiantes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String email;
}
