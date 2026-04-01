package com.universidad.notas.server.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SERVIDOR - Entidad de dominio: Materia.
 *
 * CLIENT-SERVER: Los pesos de los cortes determinan la fórmula de promedio ponderado.
 * Esta lógica de negocio reside en el SERVIDOR (NotaService). El cliente solo
 * recibe el resultado calculado (promedio final) en el JSON de respuesta.
 */
@Entity
@Table(name = "materias")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Materia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private Integer creditos;

    // Pesos de cada corte (deben sumar 100)
    @Column(nullable = false)
    private Integer pesoCorte1;

    @Column(nullable = false)
    private Integer pesoCorte2;

    @Column(nullable = false)
    private Integer pesoCorte3;
}
