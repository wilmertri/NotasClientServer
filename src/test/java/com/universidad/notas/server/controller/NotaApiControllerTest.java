package com.universidad.notas.server.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.universidad.notas.server.controller.dto.request.RegistrarNotaRequest;
import com.universidad.notas.server.controller.dto.response.NotaResponse;
import com.universidad.notas.server.controller.dto.response.PromedioResponse;
import com.universidad.notas.server.exception.GlobalExceptionHandler;
import com.universidad.notas.server.exception.NotaInvalidaException;
import com.universidad.notas.server.service.NotaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * SERVIDOR - Tests de integración del controller de notas.
 *
 * CLIENT-SERVER: Estos tests verifican el CONTRATO de la API — exactamente lo que
 * el cliente va a recibir cuando llame al servidor. Comprueban:
 * - Que los endpoints responden con JSON (nunca HTML)
 * - Que los códigos HTTP son correctos (200, 201, 400, 404)
 * - Que la estructura del JSON de respuesta es la esperada
 *
 * @WebMvcTest levanta solo la capa web (sin base de datos), lo que permite
 * probar el contrato HTTP de forma rápida y aislada.
 */
@WebMvcTest(NotaApiController.class)
@Import(GlobalExceptionHandler.class)
class NotaApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotaService notaService;

    @Test
    @DisplayName("GET /api/notas?estudianteId=1 → 200 OK con JSON de notas")
    void consultarNotas_devuelveJsonCorrecto() throws Exception {
        // Arrange
        List<NotaResponse> notas = List.of(
                new NotaResponse(1L, 1L, "Carlos Martínez", 1L, "Arquitectura de Software", 1, 4.2),
                new NotaResponse(2L, 1L, "Carlos Martínez", 1L, "Arquitectura de Software", 2, 3.8)
        );
        when(notaService.consultarNotas(1L)).thenReturn(notas);

        // Act & Assert
        // CLIENT-SERVER: El servidor responde con JSON, no con HTML.
        // El cliente (api-client.js) parsea este JSON con response.json().
        mockMvc.perform(get("/api/notas")
                        .param("estudianteId", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].valor").value(4.2))
                .andExpect(jsonPath("$[0].estudianteNombre").value("Carlos Martínez"))
                .andExpect(jsonPath("$[0].materiaNombre").value("Arquitectura de Software"))
                .andExpect(jsonPath("$[1].corte").value(2));
    }

    @Test
    @DisplayName("POST /api/notas → 201 Created con JSON de la nota creada")
    void registrarNota_devuelve201Created() throws Exception {
        // Arrange
        RegistrarNotaRequest request = new RegistrarNotaRequest();
        request.setEstudianteId(1L);
        request.setMateriaId(1L);
        request.setCorte(3);
        request.setValor(4.5);

        NotaResponse respuesta = new NotaResponse(
                10L, 1L, "Carlos Martínez", 1L, "Arquitectura de Software", 3, 4.5);
        when(notaService.registrarNota(any())).thenReturn(respuesta);

        // Act & Assert
        // CLIENT-SERVER: HTTP 201 Created indica al cliente que se creó el recurso.
        mockMvc.perform(post("/api/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.valor").value(4.5))
                .andExpect(jsonPath("$.corte").value(3));
    }

    @Test
    @DisplayName("POST /api/notas con nota duplicada → 400 Bad Request con JSON de error")
    void registrarNota_notaDuplicada_devuelve400() throws Exception {
        // Arrange
        RegistrarNotaRequest request = new RegistrarNotaRequest();
        request.setEstudianteId(1L);
        request.setMateriaId(1L);
        request.setCorte(1);
        request.setValor(3.5);

        when(notaService.registrarNota(any()))
                .thenThrow(new NotaInvalidaException("Ya existe una nota para ese corte"));

        // Act & Assert
        // CLIENT-SERVER: El servidor devuelve JSON de error con estructura { "codigo", "mensaje" }.
        // El cliente en api-client.js extrae error.mensaje y lo muestra al usuario.
        mockMvc.perform(post("/api/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo").value("NOTA_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    @DisplayName("POST /api/notas con campos inválidos → 400 con mensaje de validación")
    void registrarNota_camposInvalidos_devuelve400() throws Exception {
        // Arrange: nota con valor fuera de rango (-1.0)
        String requestInvalido = """
                {
                    "estudianteId": 1,
                    "materiaId": 1,
                    "corte": 1,
                    "valor": -1.0
                }
                """;

        // Act & Assert
        // CLIENT-SERVER: Bean Validation en el servidor rechaza datos inválidos antes de
        // llegar al servicio. El cliente recibe un 400 con el mensaje de error.
        mockMvc.perform(post("/api/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo").value("DATOS_INVALIDOS"));
    }

    @Test
    @DisplayName("GET /api/notas/promedio → 200 con promedio y estado de aprobación")
    void calcularPromedio_devuelvePromedioYAprobacion() throws Exception {
        // Arrange
        PromedioResponse promedio = new PromedioResponse(
                1L, "Carlos Martínez", 1L, "Arquitectura de Software",
                4.0, true, List.of());
        when(notaService.calcularPromedio(1L, 1L)).thenReturn(promedio);

        // Act & Assert
        mockMvc.perform(get("/api/notas/promedio")
                        .param("estudianteId", "1")
                        .param("materiaId", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedio").value(4.0))
                .andExpect(jsonPath("$.aprobado").value(true))
                .andExpect(jsonPath("$.estudianteNombre").value("Carlos Martínez"));
    }
}
