package com.universidad.notas.server.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SERVIDOR - Entidad de dominio: Nota.
 *
 * CLIENT-SERVER: La relación Nota-Estudiante-Materia solo existe en el servidor.
 * El cliente no conoce las claves foráneas; cuando consulta notas recibe un JSON
 * con nombres legibles (materiaNombre, estudianteNombre), no IDs crudos.
 */
@Entity
@Table(name = "notas",
       uniqueConstraints = @UniqueConstraint(columnNames = {"estudiante_id", "materia_id", "corte"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "estudiante_id")
    private Estudiante estudiante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "materia_id")
    private Materia materia;

    // Corte: 1, 2 o 3
    @Column(nullable = false)
    private Integer corte;

    // Valor de la nota: entre 0.0 y 5.0
    @Column(nullable = false)
    private Double valor;
}
