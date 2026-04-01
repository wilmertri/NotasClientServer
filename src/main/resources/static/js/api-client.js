/**
 * CLIENTE - Módulo ApiClient: el CONECTOR del estilo Client-Server.
 *
 * CLIENT-SERVER: Este archivo es el componente más importante del cliente.
 * Encapsula TODA la comunicación HTTP con el servidor.
 *
 * Principios del estilo Client-Server que implementa este módulo:
 *
 * 1. SEPARACIÓN DE CONCERNS: El cliente no sabe NADA de la implementación
 *    interna del servidor (Java, Spring Boot, H2, JPA). Solo conoce:
 *    - La URL base del servidor (API_BASE)
 *    - Los endpoints del contrato REST
 *    - El formato JSON de las peticiones y respuestas
 *
 * 2. CONTRATO EXPLÍCITO: Las llamadas a fetch() implementan el contrato
 *    documentado en Swagger. Cada método corresponde a un endpoint.
 *
 * 3. CENTRALIZACIÓN: TODAS las llamadas HTTP pasan por este módulo.
 *    Las páginas individuales (consulta-notas.js, registrar-nota.js)
 *    NUNCA hacen fetch() directamente. Esto garantiza:
 *    - Un solo lugar donde cambiar la URL del servidor
 *    - Manejo consistente de errores HTTP
 *    - Fácil adaptación si el contrato cambia
 *
 * 4. INDEPENDENCIA: Si el servidor cambiara de tecnología (ej: de Spring a
 *    Node.js), este archivo sería el ÚNICO que habría que modificar en el cliente,
 *    siempre que el contrato JSON se mantenga.
 *
 * Uso: Las páginas incluyen este script ANTES de su lógica propia:
 *   <script src="/js/api-client.js"></script>
 *   <script src="/js/consulta-notas.js"></script>
 */

// CLIENT-SERVER: La URL base es lo único que el cliente conoce del servidor.
// En producción, esto sería: 'https://api.universidad.edu.co/api'
const API_BASE = 'http://localhost:8080/api';

const ApiClient = {

    // ===== Estudiantes =====

    /**
     * GET /api/estudiantes
     * Obtiene la lista completa de estudiantes.
     * El cliente usa esta lista para poblar los dropdowns de selección.
     */
    async listarEstudiantes() {
        const response = await fetch(`${API_BASE}/estudiantes`);
        await ApiClient._verificarRespuesta(response);
        return response.json();
    },

    // ===== Materias =====

    /**
     * GET /api/materias
     * Obtiene la lista completa de materias disponibles.
     */
    async listarMaterias() {
        const response = await fetch(`${API_BASE}/materias`);
        await ApiClient._verificarRespuesta(response);
        return response.json();
    },

    // ===== Notas =====

    /**
     * GET /api/notas?estudianteId={id}
     * Obtiene todas las notas de un estudiante.
     *
     * @param {number} estudianteId - ID del estudiante
     * @returns {Promise<Array>} Lista de notas con materiaNombre, corte, valor
     */
    async consultarNotas(estudianteId) {
        const response = await fetch(`${API_BASE}/notas?estudianteId=${estudianteId}`);
        await ApiClient._verificarRespuesta(response);
        return response.json();
    },

    /**
     * POST /api/notas
     * Registra una nueva nota para un estudiante.
     *
     * CLIENT-SERVER: El cliente envía un JSON con el contrato de entrada.
     * El servidor valida las reglas de negocio y responde con 201 o error.
     *
     * @param {Object} nota - { estudianteId, materiaId, corte, valor }
     * @returns {Promise<Object>} La nota creada con todos sus campos
     */
    async registrarNota(nota) {
        const response = await fetch(`${API_BASE}/notas`, {
            method: 'POST',
            headers: {
                // CLIENT-SERVER: Indicamos al servidor que enviamos JSON.
                // El servidor lee este header para deserializar el body.
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(nota)
        });
        await ApiClient._verificarRespuesta(response);
        return response.json();
    },

    /**
     * GET /api/notas/promedio?estudianteId={id}&materiaId={id}
     * Calcula el promedio ponderado de un estudiante en una materia.
     *
     * CLIENT-SERVER: El SERVIDOR calcula el promedio (lógica de negocio).
     * El cliente solo muestra el resultado: promedio y estado (aprobado/reprobado).
     *
     * @param {number} estudianteId - ID del estudiante
     * @param {number} materiaId - ID de la materia
     * @returns {Promise<Object>} { promedio, aprobado, estudianteNombre, materiaNombre, notas }
     */
    async calcularPromedio(estudianteId, materiaId) {
        const response = await fetch(
            `${API_BASE}/notas/promedio?estudianteId=${estudianteId}&materiaId=${materiaId}`
        );
        await ApiClient._verificarRespuesta(response);
        return response.json();
    },

    // ===== Manejo centralizado de errores =====

    /**
     * Verifica la respuesta HTTP y lanza un error si el servidor indicó un fallo.
     *
     * CLIENT-SERVER: El servidor SIEMPRE devuelve JSON en los errores
     * con formato { "codigo": "...", "mensaje": "..." }.
     * Este método extrae el mensaje legible para mostrarlo al usuario.
     *
     * @param {Response} response - Objeto Response de fetch()
     */
    async _verificarRespuesta(response) {
        if (!response.ok) {
            // Intentar leer el JSON de error del servidor
            let mensajeError = `Error del servidor (HTTP ${response.status})`;
            try {
                const errorJson = await response.json();
                // CLIENT-SERVER: El contrato de error del servidor define que
                // siempre habrá un campo "mensaje" con texto legible.
                mensajeError = errorJson.mensaje || mensajeError;
            } catch {
                // Si no se puede parsear el JSON, usamos el mensaje genérico
            }
            throw new Error(mensajeError);
        }
    }
};
