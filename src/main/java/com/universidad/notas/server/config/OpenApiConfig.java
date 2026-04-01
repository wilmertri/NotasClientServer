package com.universidad.notas.server.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SERVIDOR - Configuración de OpenAPI / Swagger.
 *
 * CLIENT-SERVER: La documentación Swagger es la especificación formal del CONTRATO
 * entre cliente y servidor. Define:
 *   - Qué endpoints existen
 *   - Qué parámetros aceptan
 *   - Qué respuestas devuelven (incluyendo errores)
 *   - Qué formato tiene el JSON de entrada y salida
 *
 * Acceso: http://localhost:8080/swagger-ui.html
 *
 * Cualquier cliente (web, móvil, otro servidor) puede leer este contrato
 * y saber exactamente cómo comunicarse con el servidor.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Notas Universitarias")
                        .description(
                            "API REST del sistema de consulta y registro de notas. " +
                            "Este servidor expone un contrato HTTP/JSON que cualquier cliente " +
                            "(web, móvil, escritorio) puede consumir. " +
                            "Estilo arquitectónico: Client-Server."
                        )
                        .version("1.0.0")
                );
    }
}
