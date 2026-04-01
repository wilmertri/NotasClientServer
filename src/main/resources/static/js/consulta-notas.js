/**
 * CLIENTE - Lógica de la página de consulta de notas.
 *
 * CLIENT-SERVER: Esta página es el componente REQUESTOR del estilo Client-Server.
 * Su responsabilidad es:
 * 1. Llamar al servidor vía ApiClient (NUNCA fetch() directamente)
 * 2. Renderizar los datos que devuelve el servidor
 * 3. Mostrar errores amigables cuando el servidor responde con error
 *
 * Lo que esta página NO hace (responsabilidad del servidor):
 * - Calcular promedios
 * - Validar reglas de negocio
 * - Acceder a la base de datos
 */

document.addEventListener('DOMContentLoaded', async () => {

    // Referencias a elementos del DOM
    const selectEstudiante = document.getElementById('estudiante-select');
    const selectMateria    = document.getElementById('materia-select');
    const btnConsultar     = document.getElementById('btn-consultar');
    const btnPromedio      = document.getElementById('btn-promedio');
    const tablaBody        = document.getElementById('tabla-notas-body');
    const seccionTabla     = document.getElementById('seccion-tabla');
    const seccionPromedio  = document.getElementById('seccion-promedio');
    const divError         = document.getElementById('mensaje-error');
    const divInfo          = document.getElementById('mensaje-info');

    // ===== Inicialización: cargar datos del servidor al abrir la página =====

    mostrarInfo('Conectando con el servidor...');

    try {
        // CLIENT-SERVER: El cliente pide datos al servidor en el arranque.
        // El servidor devuelve JSON; el cliente lo usa para construir los dropdowns.
        const [estudiantes, materias] = await Promise.all([
            ApiClient.listarEstudiantes(),
            ApiClient.listarMaterias()
        ]);

        // Poblar dropdown de estudiantes
        estudiantes.forEach(est => {
            const option = document.createElement('option');
            option.value = est.id;
            option.textContent = `${est.nombre} — ${est.codigo}`;
            selectEstudiante.appendChild(option);
        });

        // Poblar dropdown de materias
        materias.forEach(mat => {
            const option = document.createElement('option');
            option.value = mat.id;
            option.textContent = `${mat.nombre} (${mat.codigo})`;
            selectMateria.appendChild(option);
        });

        ocultarMensajes();
    } catch (err) {
        // CLIENT-SERVER: Si el servidor no responde, el cliente muestra un error.
        // El cliente no puede funcionar sin el servidor (característica del estilo).
        mostrarError('No se pudo conectar con el servidor. Verifica que esté corriendo en http://localhost:8080');
        btnConsultar.disabled = true;
        btnPromedio.disabled = true;
        return;
    }

    // ===== Evento: Consultar notas =====

    btnConsultar.addEventListener('click', async () => {
        const estudianteId = selectEstudiante.value;
        if (!estudianteId) {
            mostrarError('Por favor selecciona un estudiante.');
            return;
        }

        ocultarMensajes();
        seccionTabla.style.display = 'none';
        seccionPromedio.style.display = 'none';
        mostrarInfo('Consultando notas en el servidor...');

        try {
            // CLIENT-SERVER: Petición HTTP GET al servidor.
            // ApiClient envía GET /api/notas?estudianteId={id} y devuelve el JSON parseado.
            const notas = await ApiClient.consultarNotas(estudianteId);
            ocultarMensajes();
            renderizarTablaNotas(notas);
        } catch (err) {
            ocultarMensajes();
            mostrarError(err.message);
        }
    });

    // ===== Evento: Ver promedio ponderado =====

    btnPromedio.addEventListener('click', async () => {
        const estudianteId = selectEstudiante.value;
        const materiaId    = selectMateria.value;

        if (!estudianteId || !materiaId) {
            mostrarError('Selecciona un estudiante y una materia para calcular el promedio.');
            return;
        }

        ocultarMensajes();
        seccionPromedio.style.display = 'none';
        mostrarInfo('Calculando promedio en el servidor...');

        try {
            // CLIENT-SERVER: El SERVIDOR calcula el promedio (lógica de negocio).
            // El cliente solo envía los IDs y muestra el resultado que llega.
            const promedio = await ApiClient.calcularPromedio(estudianteId, materiaId);
            ocultarMensajes();
            renderizarPromedio(promedio);
        } catch (err) {
            ocultarMensajes();
            mostrarError(err.message);
        }
    });

    // ===== Funciones de renderizado =====

    function renderizarTablaNotas(notas) {
        tablaBody.innerHTML = '';
        seccionTabla.style.display = 'block';

        if (notas.length === 0) {
            tablaBody.innerHTML = `
                <tr>
                    <td colspan="4" style="text-align:center; color:#888; font-style:italic;">
                        Este estudiante no tiene notas registradas.
                    </td>
                </tr>`;
            return;
        }

        // CLIENT-SERVER: El servidor envió los nombres (materiaNombre) ya resueltos.
        // El cliente no necesita hacer llamadas adicionales para obtener el nombre de la materia.
        notas.forEach(nota => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${nota.materiaNombre}</td>
                <td>Corte ${nota.corte}</td>
                <td>${nota.valor.toFixed(1)}</td>
                <td>
                    <span class="badge ${nota.valor >= 3.0 ? 'badge-aprobado' : 'badge-reprobado'}">
                        ${nota.valor >= 3.0 ? 'Sobre 3.0' : 'Bajo 3.0'}
                    </span>
                </td>`;
            tablaBody.appendChild(tr);
        });
    }

    function renderizarPromedio(datos) {
        seccionPromedio.style.display = 'block';

        const divContenido = document.getElementById('promedio-contenido');
        const esAprobado   = datos.aprobado;
        const claseEstado  = esAprobado ? 'promedio-aprobado' : 'promedio-reprobado';
        const textoEstado  = esAprobado ? 'APROBÓ' : 'REPROBÓ';

        divContenido.innerHTML = `
            <div class="promedio-resultado ${claseEstado}">
                <strong>${datos.estudianteNombre}</strong> en <strong>${datos.materiaNombre}</strong>
                <span class="promedio-valor">${datos.promedio.toFixed(2)}</span>
                <span class="promedio-estado">${textoEstado}</span>
                <small style="display:block; margin-top:6px; opacity:0.8;">
                    Basado en ${datos.notas.length} corte(s) registrado(s)
                </small>
            </div>`;
    }

    // ===== Helpers de mensajes =====

    function mostrarError(msg) {
        divError.textContent = msg;
        divError.style.display = 'block';
        divInfo.style.display  = 'none';
    }

    function mostrarInfo(msg) {
        divInfo.textContent = msg;
        divInfo.style.display  = 'block';
        divError.style.display = 'none';
    }

    function ocultarMensajes() {
        divError.style.display = 'none';
        divInfo.style.display  = 'none';
    }
});
