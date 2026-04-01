# CLAUDE.md — Proyecto Java: Estilo Arquitectónico Client-Server

## Propósito del Proyecto

Este es un proyecto educativo que implementa el estilo arquitectónico **Client-Server** de forma explícita y visible. El objetivo pedagógico es que los estudiantes comprendan:

1. La **separación física y lógica** entre cliente y servidor
2. El **contrato HTTP** como mecanismo de comunicación (API REST)
3. Que el cliente y el servidor son **desplegables de forma independiente**
4. Los **componentes y conectores** del estilo (diagramas C&C)

El dominio es una **Consulta de Notas Universitarias**: un servidor expone una API REST y un cliente web consume esa API para mostrar notas a los estudiantes.

---

## Arquitectura: Client-Server

### Definición del Estilo

El estilo Client-Server divide el sistema en dos roles claramente diferenciados:

- **Servidor:** Posee los datos y la lógica de negocio. Expone servicios a través de una interfaz bien definida (API REST). No sabe quién lo consume ni cuántos clientes existen.
- **Cliente:** Solicita servicios al servidor. Presenta la información al usuario. No accede directamente a la base de datos. Puede ser una app web, móvil, de escritorio, o incluso otro servidor.
- **Conector:** El protocolo HTTP/HTTPS con formato JSON. Es el contrato que ambos respetan.

### Diagrama de Componentes y Conectores (C&C)

```
┌─────────────────────────────────────────────────────────────────┐
│                    ESTILO CLIENT-SERVER                         │
│                                                                 │
│  ┌──────────────┐         HTTP/JSON          ┌───────────────┐  │
│  │              │  ──────────────────────►    │               │  │
│  │   CLIENTE    │    GET /api/notas           │   SERVIDOR    │  │
│  │  (Frontend)  │    POST /api/notas          │   (Backend)   │  │
│  │              │  ◄──────────────────────    │               │  │
│  │  HTML/CSS/JS │    200 OK + JSON            │  Spring Boot  │  │
│  │  Thymeleaf   │    400 Bad Request          │  + MySQL      │  │
│  │              │    404 Not Found             │               │  │
│  └──────────────┘                             └───────┬───────┘  │
│                                                       │          │
│       Componente 1            Conector           Componente 2    │
│       (Requestor)           (HTTP/REST)          (Provider)      │
│                                                       │          │
│                                               ┌───────▼───────┐ │
│                                               │   Base Datos   │ │
│                                               │    (MySQL)     │ │
│                                               └───────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### Características Clave del Estilo

| Característica | Implementación en este proyecto |
|---|---|
| **Separación de concerns** | El servidor no genera HTML; el cliente no accede a la BD |
| **Contrato explícito** | API REST documentada con OpenAPI/Swagger |
| **Independencia de despliegue** | El cliente y el servidor podrían correr en máquinas diferentes |
| **Escalabilidad del servidor** | Múltiples clientes pueden conectarse al mismo servidor |
| **Reusabilidad del servidor** | La misma API podría servir a una app web, móvil o de escritorio |

---

## Stack Tecnológico

### Servidor (Backend)

- **Lenguaje:** Java 17+
- **Framework:** Spring Boot 3.x
- **API:** REST con Spring Web
- **Base de datos:** H2 en memoria (para simplicidad del ejercicio)
- **Documentación API:** SpringDoc OpenAPI (Swagger UI)
- **Validación:** Jakarta Bean Validation
- **Build:** Maven
- **Puerto:** 8080

### Cliente (Frontend)

- **Tecnología:** Thymeleaf (server-side rendering) O HTML + JavaScript puro (fetch API)
- **Enfoque elegido:** HTML + JavaScript puro con fetch()
- **Motivo pedagógico:** Que se vea explícitamente la llamada HTTP al servidor, no que el framework lo oculte
- **Puerto:** Servido desde archivos estáticos en el mismo Spring Boot (carpeta /static) pero conceptualmente es un cliente independiente
- **Nota:** En un escenario real, el frontend se desplegaría por separado (Nginx, CDN, etc.)

---

## Estructura del Proyecto

```
notas-client-server/
├── CLAUDE.md
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/universidad/notas/
│   │   │   ├── NotasApplication.java
│   │   │   │
│   │   │   ├── server/                    ← TODO lo del SERVIDOR
│   │   │   │   ├── controller/
│   │   │   │   │   ├── NotaApiController.java      ← API REST (JSON)
│   │   │   │   │   ├── EstudianteApiController.java
│   │   │   │   │   └── dto/
│   │   │   │   │       ├── request/
│   │   │   │   │       └── response/
│   │   │   │   ├── service/
│   │   │   │   │   ├── NotaService.java
│   │   │   │   │   └── EstudianteService.java
│   │   │   │   ├── repository/
│   │   │   │   │   ├── NotaRepository.java
│   │   │   │   │   └── EstudianteRepository.java
│   │   │   │   ├── model/
│   │   │   │   │   ├── Nota.java
│   │   │   │   │   ├── Estudiante.java
│   │   │   │   │   └── Materia.java
│   │   │   │   ├── exception/
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   └── ErrorResponse.java
│   │   │   │   └── config/
│   │   │   │       ├── OpenApiConfig.java
│   │   │   │       └── CorsConfig.java        ← CORS: permite que el cliente se conecte
│   │   │   │
│   │   │   └── client/                    ← Controlador que sirve las páginas del CLIENTE
│   │   │       └── PaginaController.java  ← Sirve las páginas HTML (NO es API)
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── data.sql                   ← Datos de ejemplo (INSERT iniciales)
│   │       └── static/                    ← CLIENTE (HTML + JS + CSS)
│   │           ├── index.html             ← Página principal
│   │           ├── consulta-notas.html    ← Consulta de notas del estudiante
│   │           ├── registrar-nota.html    ← Formulario para registrar nota
│   │           ├── css/
│   │           │   └── styles.css
│   │           └── js/
│   │               ├── api-client.js      ← Módulo JS que encapsula las llamadas al servidor
│   │               ├── consulta-notas.js  ← Lógica de la página de consulta
│   │               └── registrar-nota.js  ← Lógica del formulario
│   │
│   └── test/
│       └── java/com/universidad/notas/
│           └── server/
│               ├── controller/
│               │   └── NotaApiControllerTest.java  ← Test de integración del API
│               └── service/
│                   └── NotaServiceTest.java        ← Test unitario del servicio
```

### Separación Intencional

La estructura tiene dos paquetes raíz (`server/` y `client/`) para hacer **visualmente explícita** la separación Client-Server:

- **`server/`** contiene TODO lo que es el servidor: API REST, lógica de negocio, acceso a datos
- **`client/`** contiene solo un controlador auxiliar para servir las páginas HTML
- **`static/`** contiene el cliente web: HTML, CSS y JavaScript que hace fetch() al servidor

En un proyecto real, `static/` sería un proyecto aparte (React, Angular, Vue) desplegado en otro servidor.

---

## Reglas Arquitectónicas OBLIGATORIAS

### Para el Servidor

1. **Los endpoints REST solo devuelven JSON**, nunca HTML
2. **El servidor no sabe nada del cliente:** no genera vistas, no asume un tipo de cliente
3. **CORS habilitado:** el servidor permite peticiones desde cualquier origen (para que funcione con clientes externos)
4. **API documentada con Swagger:** cada endpoint tiene descripción, parámetros y respuestas documentadas
5. **Internamente sigue Layered:** Controller → Service → Repository (las mismas reglas del proyecto anterior)

### Para el Cliente

1. **Toda comunicación con el servidor es vía HTTP (fetch API):** nunca accede a la BD directamente
2. **El cliente maneja errores del servidor:** muestra mensajes amigables cuando el servidor responde con error
3. **El JavaScript tiene un módulo centralizado (api-client.js)** que encapsula todas las llamadas HTTP. Las páginas individuales NUNCA hacen fetch() directamente
4. **El cliente podría funcionar con CUALQUIER servidor** que respete el mismo contrato API

### Para el Contrato (API REST)

1. **Endpoints RESTful con convenciones estándar:**
   - `GET /api/notas?estudianteId=1` → Consultar notas de un estudiante
   - `GET /api/notas/{id}` → Consultar una nota específica
   - `POST /api/notas` → Registrar una nota nueva
   - `GET /api/notas/promedio?estudianteId=1&materiaId=1` → Calcular promedio
   - `GET /api/estudiantes` → Listar estudiantes
   - `GET /api/materias` → Listar materias
2. **Códigos HTTP semánticos:** 200 OK, 201 Created, 400 Bad Request, 404 Not Found, 500 Internal Server Error
3. **Formato JSON para request y response**
4. **Respuestas de error con estructura consistente:** `{ "codigo": "...", "mensaje": "..." }`

---

## Patrones de Código

### API REST del Servidor

```java
@RestController
@RequestMapping("/api/notas")
@RequiredArgsConstructor
@Tag(name = "Notas", description = "Gestión de calificaciones")  // Swagger
public class NotaApiController {

    private final NotaService notaService;

    @GetMapping
    @Operation(summary = "Consultar notas de un estudiante")
    public ResponseEntity<List<NotaResponse>> consultarNotas(
            @RequestParam Long estudianteId) {
        return ResponseEntity.ok(notaService.consultarNotas(estudianteId));
    }

    @PostMapping
    @Operation(summary = "Registrar una nota")
    public ResponseEntity<NotaResponse> registrarNota(
            @Valid @RequestBody RegistrarNotaRequest request) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(notaService.registrarNota(request));
    }
}
```

### Cliente JavaScript (api-client.js)

```javascript
/**
 * Módulo que encapsula TODA la comunicación con el servidor.
 * 
 * PRINCIPIO CLIENT-SERVER: El cliente solo conoce la URL base
 * del servidor y los endpoints del contrato. No sabe nada de
 * la implementación interna (Java, Spring, MySQL, etc.).
 */
const API_BASE = 'http://localhost:8080/api';

const ApiClient = {

    async consultarNotas(estudianteId) {
        const response = await fetch(`${API_BASE}/notas?estudianteId=${estudianteId}`);
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.mensaje || 'Error consultando notas');
        }
        return response.json();
    },

    async registrarNota(nota) {
        const response = await fetch(`${API_BASE}/notas`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(nota)
        });
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.mensaje || 'Error registrando nota');
        }
        return response.json();
    },

    async consultarPromedio(estudianteId, materiaId) {
        const response = await fetch(
            `${API_BASE}/notas/promedio?estudianteId=${estudianteId}&materiaId=${materiaId}`
        );
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.mensaje || 'Error calculando promedio');
        }
        return response.json();
    },

    async listarEstudiantes() {
        const response = await fetch(`${API_BASE}/estudiantes`);
        return response.json();
    },

    async listarMaterias() {
        const response = await fetch(`${API_BASE}/materias`);
        return response.json();
    }
};
```

### Página del Cliente (consulta-notas.html)

```html
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Consulta de Notas</title>
    <link rel="stylesheet" href="/css/styles.css">
</head>
<body>
    <h1>Consulta de Notas</h1>
    
    <div id="filtros">
        <select id="estudiante-select">
            <option value="">Seleccione un estudiante...</option>
        </select>
        <button id="btn-consultar">Consultar Notas</button>
    </div>

    <div id="resultado">
        <!-- Las notas se renderizan aquí dinámicamente via JS -->
    </div>

    <div id="error" class="error-msg" style="display:none;"></div>

    <!-- IMPORTANTE: primero el módulo API, luego la lógica de la página -->
    <script src="/js/api-client.js"></script>
    <script src="/js/consulta-notas.js"></script>
</body>
</html>
```

### Lógica de la Página (consulta-notas.js)

```javascript
/**
 * Lógica de la página de consulta de notas.
 * 
 * NOTA: Esta página SOLO usa ApiClient para comunicarse con el servidor.
 * No hace fetch() directamente ni conoce URLs del servidor.
 */
document.addEventListener('DOMContentLoaded', async () => {
    const select = document.getElementById('estudiante-select');
    const btnConsultar = document.getElementById('btn-consultar');
    const resultado = document.getElementById('resultado');
    const errorDiv = document.getElementById('error');

    // Cargar lista de estudiantes al abrir la página
    try {
        const estudiantes = await ApiClient.listarEstudiantes();
        estudiantes.forEach(est => {
            const option = document.createElement('option');
            option.value = est.id;
            option.textContent = `${est.nombre} (${est.codigo})`;
            select.appendChild(option);
        });
    } catch (err) {
        mostrarError('No se pudo conectar con el servidor');
    }

    // Consultar notas al hacer clic
    btnConsultar.addEventListener('click', async () => {
        const estudianteId = select.value;
        if (!estudianteId) return;

        try {
            errorDiv.style.display = 'none';
            const notas = await ApiClient.consultarNotas(estudianteId);
            renderizarNotas(notas);
        } catch (err) {
            mostrarError(err.message);
        }
    });

    function renderizarNotas(notas) {
        if (notas.length === 0) {
            resultado.innerHTML = '<p>No hay notas registradas.</p>';
            return;
        }
        let html = '<table><tr><th>Materia</th><th>Corte</th><th>Nota</th></tr>';
        notas.forEach(n => {
            html += `<tr><td>${n.materiaNombre}</td><td>${n.corte}</td><td>${n.valor}</td></tr>`;
        });
        html += '</table>';
        resultado.innerHTML = html;
    }

    function mostrarError(mensaje) {
        errorDiv.textContent = mensaje;
        errorDiv.style.display = 'block';
    }
});
```

---

## Configuración CORS

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * CORS es necesario en Client-Server cuando el cliente
     * y el servidor están en dominios o puertos diferentes.
     * 
     * En este ejercicio ambos corren en localhost:8080, pero
     * configuramos CORS para demostrar el concepto y para que
     * funcione si el cliente se sirve desde otro origen.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("*")
            .allowedMethods("GET", "POST", "PUT", "DELETE")
            .allowedHeaders("*");
    }
}
```

---

## Datos de Ejemplo (data.sql)

```sql
-- Estudiantes
INSERT INTO estudiantes (id, nombre, codigo, email) VALUES
(1, 'Carlos Martínez', '20241001', 'carlos.martinez@unisabana.edu.co'),
(2, 'Laura Gómez', '20241002', 'laura.gomez@unisabana.edu.co'),
(3, 'Andrés Rodríguez', '20241003', 'andres.rodriguez@unisabana.edu.co');

-- Materias (pesos suman 100)
INSERT INTO materias (id, nombre, codigo, creditos, peso_corte1, peso_corte2, peso_corte3) VALUES
(1, 'Arquitectura de Software', 'ARQ-301', 3, 30, 30, 40),
(2, 'Bases de Datos', 'BD-201', 3, 35, 35, 30);

-- Notas de ejemplo
INSERT INTO notas (id, estudiante_id, materia_id, corte, valor) VALUES
(1, 1, 1, 1, 4.2),
(2, 1, 1, 2, 3.8),
(3, 2, 1, 1, 4.5),
(4, 2, 2, 1, 3.0);
```

---

## Atributos de Calidad que Favorece el Estilo Client-Server

| QA | Cómo lo favorece | Evidencia en este proyecto |
|---|---|---|
| **Escalabilidad** | Múltiples clientes → un servidor. Se puede escalar el servidor sin tocar los clientes | La misma API podría servir a web, móvil, otros sistemas |
| **Modificabilidad** | Cambiar el frontend no requiere tocar el backend y viceversa | El cliente es HTML/JS puro; se podría reemplazar por React sin cambiar el servidor |
| **Integrabilidad** | El servidor expone un contrato estándar (REST/JSON) que cualquier sistema puede consumir | Swagger documenta el contrato; cualquier cliente HTTP puede usarlo |
| **Desplegabilidad** | Cliente y servidor se despliegan de forma independiente | En producción real irían en servidores diferentes |

| QA | Cómo lo sacrifica |
|---|---|
| **Rendimiento** | Cada operación requiere una ida y vuelta por red (latencia HTTP) |
| **Disponibilidad** | Si el servidor cae, TODOS los clientes dejan de funcionar (punto único de falla) |

---

## Anti-patrones a EVITAR

1. **El servidor genera HTML:** Los endpoints de `/api/` SOLO devuelven JSON. Si devuelve HTML, no es Client-Server puro
2. **El cliente accede a la BD:** El JavaScript NUNCA hace queries SQL ni conexiones JDBC
3. **Lógica de negocio en el cliente:** Las validaciones de negocio (nota entre 0-5) están en el servidor. El cliente puede hacer validación de formato (campo vacío) pero la validación de NEGOCIO la hace el servidor
4. **Acoplar cliente y servidor:** El cliente no debe importar clases Java. Solo conoce URLs y formato JSON
5. **Fetch() disperso:** Todas las llamadas HTTP deben pasar por api-client.js. Las páginas individuales NUNCA hacen fetch() directamente
6. **Ignorar errores del servidor:** El cliente SIEMPRE maneja las respuestas de error (4xx, 5xx) y muestra mensajes amigables al usuario

---

## Comandos Útiles

```bash
# Compilar y ejecutar
mvn spring-boot:run

# El servidor queda en:
# http://localhost:8080

# El cliente web queda en:
# http://localhost:8080/index.html
# http://localhost:8080/consulta-notas.html
# http://localhost:8080/registrar-nota.html

# Swagger (documentación del API):
# http://localhost:8080/swagger-ui.html

# Consola H2 (ver la BD):
# http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:notasdb
```

---

## Notas para Claude Code

- El objetivo es **educativo**: el código debe hacer visible el estilo Client-Server en cada archivo.
- Los comentarios en el código deben mencionar explícitamente cuándo algo es una decisión del estilo Client-Server (ej: "// CLIENT-SERVER: el servidor solo devuelve JSON, nunca HTML").
- El `api-client.js` es clave pedagógicamente: es el conector entre cliente y servidor. Debe estar bien documentado.
- El frontend debe ser **sencillo y legible** (HTML semántico + CSS básico + vanilla JS). No usar frameworks frontend. El objetivo es ver las llamadas HTTP, no lucir bonito.
- Incluir la configuración CORS y explicar con comentarios POR QUÉ es necesaria en Client-Server.
- El data.sql debe cargar datos de ejemplo para que la demo funcione inmediatamente al arrancar.
- La consola H2 debe estar habilitada para que los estudiantes puedan ver los datos directamente.
