package com.universidad.notas.server.service;

import com.universidad.notas.server.controller.dto.request.RegistrarNotaRequest;
import com.universidad.notas.server.controller.dto.response.NotaResponse;
import com.universidad.notas.server.exception.NotaInvalidaException;
import com.universidad.notas.server.model.Estudiante;
import com.universidad.notas.server.model.Materia;
import com.universidad.notas.server.model.Nota;
import com.universidad.notas.server.repository.NotaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * SERVIDOR - Tests unitarios del servicio de notas.
 *
 * CLIENT-SERVER: Estos tests verifican la lógica de negocio del servidor
 * de forma aislada (sin levantar Spring, sin HTTP, sin base de datos).
 * Las reglas de negocio son responsabilidad del servidor; de ahí que los
 * tests de negocio estén aquí y no en el cliente.
 */
@ExtendWith(MockitoExtension.class)
class NotaServiceTest {

    @Mock
    private NotaRepository notaRepository;

    @Mock
    private EstudianteService estudianteService;

    @Mock
    private MateriaService materiaService;

    @InjectMocks
    private NotaService notaService;

    private Estudiante estudiante;
    private Materia materia;

    @BeforeEach
    void setUp() {
        estudiante = new Estudiante(1L, "Carlos Martínez", "20241001", "carlos@unisabana.edu.co");
        materia = new Materia(1L, "Arquitectura de Software", "ARQ-301", 3, 30, 30, 40);
    }

    @Test
    @DisplayName("Registrar nota exitosamente cuando no existe duplicado")
    void registrarNota_exitoso() {
        // Arrange
        RegistrarNotaRequest request = new RegistrarNotaRequest();
        request.setEstudianteId(1L);
        request.setMateriaId(1L);
        request.setCorte(1);
        request.setValor(4.2);

        when(estudianteService.buscarPorId(1L)).thenReturn(estudiante);
        when(materiaService.buscarPorId(1L)).thenReturn(materia);
        when(notaRepository.findByEstudianteIdAndMateriaIdAndCorte(1L, 1L, 1))
                .thenReturn(Optional.empty());

        Nota notaGuardada = new Nota(10L, estudiante, materia, 1, 4.2);
        when(notaRepository.save(any(Nota.class))).thenReturn(notaGuardada);

        // Act
        NotaResponse resultado = notaService.registrarNota(request);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getValor()).isEqualTo(4.2);
        assertThat(resultado.getCorte()).isEqualTo(1);
        assertThat(resultado.getEstudianteNombre()).isEqualTo("Carlos Martínez");
        assertThat(resultado.getMateriaNombre()).isEqualTo("Arquitectura de Software");
        verify(notaRepository).save(any(Nota.class));
    }

    @Test
    @DisplayName("Lanzar excepción cuando ya existe nota para ese corte (CLIENT-SERVER: regla de negocio en el servidor)")
    void registrarNota_lanzaExcepcion_cuando_yaExisteDuplicado() {
        // Arrange
        RegistrarNotaRequest request = new RegistrarNotaRequest();
        request.setEstudianteId(1L);
        request.setMateriaId(1L);
        request.setCorte(1);
        request.setValor(3.5);

        when(estudianteService.buscarPorId(1L)).thenReturn(estudiante);
        when(materiaService.buscarPorId(1L)).thenReturn(materia);

        // Simulamos que ya existe una nota para ese corte
        Nota notaExistente = new Nota(5L, estudiante, materia, 1, 4.0);
        when(notaRepository.findByEstudianteIdAndMateriaIdAndCorte(1L, 1L, 1))
                .thenReturn(Optional.of(notaExistente));

        // Act & Assert
        // CLIENT-SERVER: El servidor lanza la excepción → GlobalExceptionHandler la convierte a JSON 400
        assertThatThrownBy(() -> notaService.registrarNota(request))
                .isInstanceOf(NotaInvalidaException.class)
                .hasMessageContaining("Ya existe una nota");

        verify(notaRepository, never()).save(any(Nota.class));
    }

    @Test
    @DisplayName("Calcular promedio ponderado correctamente con dos cortes")
    void calcularPromedio_conDosCortes() {
        // Arrange: Carlos tiene notas en corte 1 (4.2) y corte 2 (3.8) de Arquitectura
        // Pesos: corte1=30%, corte2=30%, corte3=40%
        // Promedio = (4.2 * 30 + 3.8 * 30) / (30 + 30) = (126 + 114) / 60 = 240/60 = 4.0
        when(estudianteService.buscarPorId(1L)).thenReturn(estudiante);
        when(materiaService.buscarPorId(1L)).thenReturn(materia);

        Nota nota1 = new Nota(1L, estudiante, materia, 1, 4.2);
        Nota nota2 = new Nota(2L, estudiante, materia, 2, 3.8);
        when(notaRepository.findByEstudianteIdAndMateriaId(1L, 1L))
                .thenReturn(java.util.List.of(nota1, nota2));

        // Act
        var resultado = notaService.calcularPromedio(1L, 1L);

        // Assert
        assertThat(resultado.getPromedio()).isEqualTo(4.0);
        assertThat(resultado.getAprobado()).isTrue();
        assertThat(resultado.getNotas()).hasSize(2);
    }

    @Test
    @DisplayName("Marcar como reprobado cuando el promedio es menor a 3.0")
    void calcularPromedio_reprobado() {
        // Arrange: nota baja en corte 1 → promedio = 2.1 → reprobado
        when(estudianteService.buscarPorId(3L)).thenReturn(
                new Estudiante(3L, "Andrés Rodríguez", "20241003", "andres@unisabana.edu.co"));
        when(materiaService.buscarPorId(2L)).thenReturn(
                new Materia(2L, "Bases de Datos", "BD-201", 3, 35, 35, 30));

        Nota notaBaja = new Nota(7L,
                new Estudiante(3L, "Andrés Rodríguez", "20241003", "andres@unisabana.edu.co"),
                new Materia(2L, "Bases de Datos", "BD-201", 3, 35, 35, 30),
                1, 2.1);
        when(notaRepository.findByEstudianteIdAndMateriaId(3L, 2L))
                .thenReturn(java.util.List.of(notaBaja));

        // Act
        var resultado = notaService.calcularPromedio(3L, 2L);

        // Assert
        assertThat(resultado.getPromedio()).isEqualTo(2.1);
        assertThat(resultado.getAprobado()).isFalse();
    }
}
