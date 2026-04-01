/**
 * CLIENTE - Lógica de la página de registro de notas.
 *
 * CLIENT-SERVER: Esta página demuestra la separación de validaciones:
 *
 * VALIDACIÓN DE FORMATO (cliente):
 *   - Campos obligatorios vacíos → el cliente lo detecta antes de hacer la petición.
 *   - Esto evita una ida al servidor para errores obvios.
 *
 * VALIDACIÓN DE NEGOCIO (servidor):
 *   - Nota ya registrada para ese corte → lo valida el servidor (NotaService).
 *   - Nota fuera del rango 0.0-5.0 → lo valida el servidor (Bean Validation).
 *   - El cliente muestra el mensaje de error que devuelve el servidor.
 *
 * Por qué la validación de negocio está en el servidor:
 * - Garantiza las reglas independientemente del cliente (web, móvil, Postman).
 * - Un cliente malicioso no puede bypassear la validación.
 * - Si cambian las reglas, solo cambia el servidor, no todos los clientes.
 */

document.addEventListener('DOMContentLoaded', async () => {

    // Referencias a elementos del DOM
    const selectEstudiante = document.getElementById('estudiante-select');
    const selectMateria    = document.getElementById('materia-select');
    const inputCorte       = document.getElementById('input-corte');
    const inputValor       = document.getElementById('input-valor');
    const btnRegistrar     = document.getElementById('btn-registrar');
    const btnLimpiar       = document.getElementById('btn-limpiar');
    const divError         = document.getElementById('mensaje-error');
    const divExito         = document.getElementById('mensaje-exito');
    const divInfo          = document.getElementById('mensaje-info');

    // ===== Inicialización: cargar estudiantes y materias desde el servidor =====

    mostrarInfo('Cargando datos del servidor...');

    try {
        // CLIENT-SERVER: El cliente consulta el servidor para obtener los datos
        // de los dropdowns. Sin el servidor, el formulario no puede funcionar.
        const [estudiantes, materias] = await Promise.all([
            ApiClient.listarEstudiantes(),
            ApiClient.listarMaterias()
        ]);

        estudiantes.forEach(est => {
            const option = document.createElement('option');
            option.value = est.id;
            option.textContent = `${est.nombre} — ${est.codigo}`;
            selectEstudiante.appendChild(option);
        });

        materias.forEach(mat => {
            const option = document.createElement('option');
            option.value = mat.id;
            // Incluir los pesos para que el estudiante sepa cuánto vale cada corte
            option.textContent =
                `${mat.nombre} (C1:${mat.pesoCorte1}% C2:${mat.pesoCorte2}% C3:${mat.pesoCorte3}%)`;
            selectMateria.appendChild(option);
        });

        ocultarMensajes();
    } catch (err) {
        mostrarError('No se pudo conectar con el servidor. Verifica que esté corriendo.');
        btnRegistrar.disabled = true;
        return;
    }

    // ===== Evento: Registrar nota =====

    btnRegistrar.addEventListener('click', async () => {
        ocultarMensajes();

        // VALIDACIÓN DE FORMATO en el cliente (antes de llamar al servidor)
        const estudianteId = selectEstudiante.value;
        const materiaId    = selectMateria.value;
        const corte        = inputCorte.value;
        const valorTexto   = inputValor.value.trim();

        if (!estudianteId) {
            mostrarError('Selecciona un estudiante.');
            selectEstudiante.focus();
            return;
        }
        if (!materiaId) {
            mostrarError('Selecciona una materia.');
            selectMateria.focus();
            return;
        }
        if (!corte) {
            mostrarError('Selecciona el número de corte.');
            inputCorte.focus();
            return;
        }
        if (!valorTexto) {
            mostrarError('Ingresa el valor de la nota.');
            inputValor.focus();
            return;
        }

        const valor = parseFloat(valorTexto);
        if (isNaN(valor)) {
            mostrarError('El valor de la nota debe ser un número.');
            inputValor.focus();
            return;
        }

        // Validación de rango básica en el cliente (el servidor también lo valida)
        if (valor < 0 || valor > 5) {
            mostrarError('La nota debe estar entre 0.0 y 5.0.');
            inputValor.focus();
            return;
        }

        // ===== Enviar al servidor =====
        btnRegistrar.disabled = true;
        btnRegistrar.textContent = 'Registrando...';
        mostrarInfo('Enviando nota al servidor...');

        try {
            // CLIENT-SERVER: El cliente construye el objeto JSON y lo envía al servidor.
            // ApiClient hace POST /api/notas con el body JSON.
            const notaCreada = await ApiClient.registrarNota({
                estudianteId: parseInt(estudianteId),
                materiaId:    parseInt(materiaId),
                corte:        parseInt(corte),
                valor:        valor
            });

            ocultarMensajes();
            // CLIENT-SERVER: El servidor responde con la nota creada (HTTP 201).
            // El cliente muestra los datos que confirma el servidor (no los que envió).
            mostrarExito(
                `Nota registrada exitosamente: ` +
                `${notaCreada.estudianteNombre} — ${notaCreada.materiaNombre} ` +
                `Corte ${notaCreada.corte}: ${notaCreada.valor.toFixed(1)}`
            );
            limpiarFormulario();

        } catch (err) {
            // CLIENT-SERVER: El servidor rechazó la petición (ej: nota duplicada).
            // El mensaje de error viene del servidor (GlobalExceptionHandler → JSON).
            ocultarMensajes();
            mostrarError(err.message);
        } finally {
            btnRegistrar.disabled = false;
            btnRegistrar.textContent = 'Registrar Nota';
        }
    });

    // ===== Evento: Limpiar formulario =====

    btnLimpiar.addEventListener('click', () => {
        limpiarFormulario();
        ocultarMensajes();
    });

    // ===== Helpers =====

    function limpiarFormulario() {
        selectEstudiante.value = '';
        selectMateria.value    = '';
        inputCorte.value       = '';
        inputValor.value       = '';
    }

    function mostrarError(msg) {
        divError.textContent  = msg;
        divError.style.display  = 'block';
        divExito.style.display  = 'none';
        divInfo.style.display   = 'none';
    }

    function mostrarExito(msg) {
        divExito.textContent  = msg;
        divExito.style.display  = 'block';
        divError.style.display  = 'none';
        divInfo.style.display   = 'none';
    }

    function mostrarInfo(msg) {
        divInfo.textContent   = msg;
        divInfo.style.display   = 'block';
        divError.style.display  = 'none';
        divExito.style.display  = 'none';
    }

    function ocultarMensajes() {
        divError.style.display = 'none';
        divExito.style.display = 'none';
        divInfo.style.display  = 'none';
    }
});
