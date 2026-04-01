# Estilo Arquitectónico Client-Server

Proyecto educativo que implementa el estilo arquitectónico **Client-Server** con Java 21, Spring Boot 3 y JavaScript vanilla.

El dominio es una **consulta de notas universitarias**: el servidor expone una API REST y el cliente web la consume con `fetch()`, haciendo visible la separación física y lógica entre ambos roles.

---

## Arquitectura

```
┌──────────────────┐        HTTP/JSON          ┌──────────────────┐
│                  │  ──────────────────────►  │                  │
│   CLIENTE        │   GET /api/notas          │   SERVIDOR       │
│   (Frontend)     │   POST /api/notas         │   (Backend)      │
│                  │  ◄──────────────────────  │                  │
│  HTML + JS       │   200 OK + JSON           │  Spring Boot     │
│  fetch()         │   4xx / 5xx + JSON        │  H2 en memoria   │
└──────────────────┘                           └──────────────────┘
   Componente 1          Conector (REST)          Componente 2
```

### Principios del estilo que se hacen explícitos

| Principio | Implementación |
|---|---|
| El servidor solo devuelve JSON | Endpoints `/api/**` nunca devuelven HTML |
| El cliente nunca accede a la BD | JavaScript usa `fetch()` al servidor, nunca JDBC |
| Contrato explícito | API documentada con Swagger/OpenAPI |
| Independencia de despliegue | Cliente y servidor son desplegables por separado |
| Un conector centralizado | `api-client.js` encapsula todas las llamadas HTTP |

---

## Stack Tecnológico

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.2.3 |
| Persistencia | Spring Data JPA + H2 (en memoria) |
| Documentación API | SpringDoc OpenAPI 2.3 (Swagger UI) |
| Validación | Jakarta Bean Validation |
| Build | Maven |
| Frontend | HTML + CSS + JavaScript (vanilla) |

---

## Estructura del Proyecto

```
notas-client-server/
├── src/
│   ├── main/
│   │   ├── java/com/universidad/notas/
│   │   │   ├── NotasApplication.java
│   │   │   ├── server/                        ← Todo lo del SERVIDOR
│   │   │   │   ├── controller/                ← API REST (solo JSON)
│   │   │   │   │   ├── NotaApiController.java
│   │   │   │   │   ├── EstudianteApiController.java
│   │   │   │   │   ├── MateriaApiController.java
│   │   │   │   │   └── dto/request/ y response/
│   │   │   │   ├── service/                   ← Lógica de negocio
│   │   │   │   ├── repository/                ← Acceso a datos
│   │   │   │   ├── model/                     ← Entidades JPA
│   │   │   │   ├── exception/                 ← Manejo global de errores
│   │   │   │   └── config/                    ← CORS y OpenAPI
│   │   │   └── client/
│   │   │       └── PaginaController.java      ← Sirve las páginas HTML
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── data.sql                       ← Datos de ejemplo
│   │       └── static/                        ← CLIENTE (HTML + JS + CSS)
│   │           ├── index.html
│   │           ├── consulta-notas.html
│   │           ├── registrar-nota.html
│   │           ├── css/styles.css
│   │           └── js/
│   │               ├── api-client.js          ← Conector HTTP centralizado
│   │               ├── consulta-notas.js
│   │               └── registrar-nota.js
│   └── test/
│       └── java/com/universidad/notas/server/
│           ├── controller/NotaApiControllerTest.java
│           └── service/NotaServiceTest.java
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

---

## Endpoints de la API REST

| Método | URL | Descripción | Respuesta |
|---|---|---|---|
| `GET` | `/api/notas?estudianteId={id}` | Notas de un estudiante | `200 OK` + lista JSON |
| `GET` | `/api/notas/{id}` | Una nota por ID | `200 OK` o `404` |
| `POST` | `/api/notas` | Registrar nueva nota | `201 Created` |
| `GET` | `/api/notas/promedio?estudianteId={id}&materiaId={id}` | Promedio ponderado | `200 OK` |
| `GET` | `/api/estudiantes` | Listar estudiantes | `200 OK` + lista JSON |
| `GET` | `/api/materias` | Listar materias | `200 OK` + lista JSON |

**Formato de error consistente:**
```json
{ "codigo": "RECURSO_NO_ENCONTRADO", "mensaje": "Estudiante con ID 99 no encontrado" }
```

---

## Ejecutar el Proyecto

### Requisitos

- Java 21+
- Maven 3.9+

### Arrancar

```bash
mvn spring-boot:run
```

### URLs disponibles

| Recurso | URL |
|---|---|
| Aplicación web | http://localhost:8080 |
| Consulta de notas | http://localhost:8080/consulta-notas.html |
| Registrar nota | http://localhost:8080/registrar-nota.html |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| API docs (JSON) | http://localhost:8080/api-docs |
| Consola H2 | http://localhost:8080/h2-console |

**Consola H2:** JDBC URL `jdbc:h2:mem:notasdb`, usuario `sa`, sin contraseña.

### Ejecutar tests

```bash
mvn test
```

---

## Ejecutar con Docker

### Opción 1: Docker Compose (recomendado)

```bash
docker compose up --build
```

La aplicación queda disponible en http://localhost:8080.

### Opción 2: Docker manual

```bash
# Construir el JAR
mvn package -DskipTests

# Construir la imagen
docker build -t notas-client-server .

# Ejecutar el contenedor
docker run -p 8080:8080 notas-client-server
```

---

## Datos de Ejemplo

Al arrancar, `data.sql` carga automáticamente:

- **3 estudiantes:** Carlos Martínez, Laura Gómez, Andrés Rodríguez
- **2 materias:** Arquitectura de Software (ARQ-301), Bases de Datos (BD-201)
- **4 notas** distribuidas entre los estudiantes

---

## Atributos de Calidad

| QA | Impacto del estilo Client-Server |
|---|---|
| **Escalabilidad** | Multiples clientes conectados al mismo servidor; el servidor escala independientemente |
| **Modificabilidad** | Se puede reemplazar el frontend (React, móvil) sin tocar el backend |
| **Integrabilidad** | Cualquier sistema HTTP puede consumir la API (Swagger documenta el contrato) |
| **Desplegabilidad** | Cliente y servidor se despliegan por separado |
| **Rendimiento** | Cada operacion tiene latencia de red (trade-off inherente del estilo) |
| **Disponibilidad** | El servidor es punto único de falla para todos los clientes |
