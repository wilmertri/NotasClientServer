package com.universidad.notas.server.service;

import com.universidad.notas.server.controller.dto.request.RegistrarNotaRequest;
import com.universidad.notas.server.controller.dto.response.NotaResponse;
import com.universidad.notas.server.controller.dto.response.PromedioResponse;
import com.universidad.notas.server.exception.NotaInvalidaException;
import com.universidad.notas.server.model.Estudiante;
import com.universidad.notas.server.model.Materia;
import com.universidad.notas.server.model.Nota;
import com.universidad.notas.server.repository.NotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * SERVIDOR - Servicio de Nota (lógica de negocio central).
 *
 * CLIENT-SERVER: TODA la lógica de negocio está aquí, en el servidor.
 * El cliente no valida reglas de negocio. Esto garantiza que:
 * 1. Las reglas se aplican sin importar qué cliente llame al servidor.
 * 2. Un cliente malicioso no puede saltarse las validaciones.
 * 3. Si cambian las reglas, solo hay que cambiar el servidor.
 *
 * Reglas de negocio implementadas:
 * - La nota debe estar entre 0.0 y 5.0 (también validado por Bean Validation)
 * - El corte debe ser 1, 2 o 3 (también validado por Bean Validation)
 * - No puede existir ya una nota para el mismo estudiante, materia y corte
 * - El promedio se calcula con los pesos de cada corte de la materia
 * - Se aprueba con promedio >= 3.0
 */
@Service
@RequiredArgsConstructor
public class NotaService {

    private static final double NOTA_MINIMA_APROBACION = 3.0;

    private final NotaRepository notaRepository;
    private final EstudianteService estudianteService;
    private final MateriaService materiaService;

    public List<NotaResponse> consultarNotas(Long estudianteId) {
        // Verificar que el estudiante existe (lanza 404 si no)
        estudianteService.buscarPorId(estudianteId);

        return notaRepository.findByEstudianteId(estudianteId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public NotaResponse registrarNota(RegistrarNotaRequest request) {
        Estudiante estudiante = estudianteService.buscarPorId(request.getEstudianteId());
        Materia materia = materiaService.buscarPorId(request.getMateriaId());

        // CLIENT-SERVER: Regla de negocio en el servidor — no se duplican notas.
        // El cliente muestra el error que devuelve el servidor; no lo valida por su cuenta.
        boolean yaExiste = notaRepository
                .findByEstudianteIdAndMateriaIdAndCorte(
                        request.getEstudianteId(),
                        request.getMateriaId(),
                        request.getCorte())
                .isPresent();

        if (yaExiste) {
            throw new NotaInvalidaException(
                    String.format("Ya existe una nota para el estudiante '%s' en '%s' corte %d. " +
                                  "Si desea modificarla, use el endpoint de actualización.",
                            estudiante.getNombre(), materia.getNombre(), request.getCorte()));
        }

        Nota nota = new Nota(null, estudiante, materia, request.getCorte(), request.getValor());
        Nota guardada = notaRepository.save(nota);
        return toResponse(guardada);
    }

    public PromedioResponse calcularPromedio(Long estudianteId, Long materiaId) {
        Estudiante estudiante = estudianteService.buscarPorId(estudianteId);
        Materia materia = materiaService.buscarPorId(materiaId);

        List<Nota> notas = notaRepository.findByEstudianteIdAndMateriaId(estudianteId, materiaId);

        if (notas.isEmpty()) {
            throw new NotaInvalidaException(
                    String.format("El estudiante '%s' no tiene notas registradas en '%s'.",
                            estudiante.getNombre(), materia.getNombre()));
        }

        // CLIENT-SERVER: Cálculo del promedio ponderado — lógica de negocio del servidor.
        // El cliente nunca calcula esto; solo muestra el resultado.
        Map<Integer, Double> notasPorCorte = notas.stream()
                .collect(Collectors.toMap(Nota::getCorte, Nota::getValor));

        double sumaProductos = 0.0;
        double sumaPesos = 0.0;

        if (notasPorCorte.containsKey(1)) {
            sumaProductos += notasPorCorte.get(1) * materia.getPesoCorte1();
            sumaPesos += materia.getPesoCorte1();
        }
        if (notasPorCorte.containsKey(2)) {
            sumaProductos += notasPorCorte.get(2) * materia.getPesoCorte2();
            sumaPesos += materia.getPesoCorte2();
        }
        if (notasPorCorte.containsKey(3)) {
            sumaProductos += notasPorCorte.get(3) * materia.getPesoCorte3();
            sumaPesos += materia.getPesoCorte3();
        }

        double promedio = sumaPesos > 0 ? sumaProductos / sumaPesos : 0.0;
        // Redondear a 2 decimales
        promedio = Math.round(promedio * 100.0) / 100.0;
        boolean aprobado = promedio >= NOTA_MINIMA_APROBACION;

        List<NotaResponse> notasResponse = notas.stream().map(this::toResponse).toList();

        return new PromedioResponse(
                estudianteId, estudiante.getNombre(),
                materiaId, materia.getNombre(),
                promedio, aprobado, notasResponse
        );
    }

    public NotaResponse toResponse(Nota nota) {
        return new NotaResponse(
                nota.getId(),
                nota.getEstudiante().getId(),
                nota.getEstudiante().getNombre(),
                nota.getMateria().getId(),
                nota.getMateria().getNombre(),
                nota.getCorte(),
                nota.getValor()
        );
    }
}
