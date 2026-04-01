# ─────────────────────────────────────────────────────────────────────────────
# ETAPA 1: BUILD
# Compila el proyecto y genera el JAR ejecutable.
# Usa una imagen Maven con JDK 21 para no requerir Maven instalado localmente.
# ─────────────────────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copia el pom.xml primero para aprovechar el cache de capas de Docker:
# si el pom no cambia, Maven no vuelve a descargar dependencias.
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copia el código fuente y compila (sin ejecutar tests)
COPY src ./src
RUN mvn package -DskipTests -q

# ─────────────────────────────────────────────────────────────────────────────
# ETAPA 2: RUNTIME
# Imagen final: solo el JRE + el JAR. Sin Maven, sin código fuente.
# Imagen más pequeña y con menor superficie de ataque.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Usuario no-root por seguridad
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copia solo el JAR generado en la etapa de build
COPY --from=build /app/target/notas-client-server-*.jar app.jar

# Puerto que expone el servidor Spring Boot
EXPOSE 8080

# CLIENT-SERVER: el servidor arranca en el puerto 8080.
# El cliente web se sirve desde /static/ dentro del mismo JAR.
ENTRYPOINT ["java", "-jar", "app.jar"]
