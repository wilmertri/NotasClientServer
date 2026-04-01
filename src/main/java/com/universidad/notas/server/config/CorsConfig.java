package com.universidad.notas.server.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * SERVIDOR - Configuración CORS (Cross-Origin Resource Sharing).
 *
 * CLIENT-SERVER: CORS es un mecanismo de seguridad del navegador que bloquea
 * las peticiones HTTP cuando el cliente y el servidor están en dominios o
 * puertos DIFERENTES.
 *
 * ¿Por qué es necesario en el estilo Client-Server?
 * En un despliegue real:
 *   - El SERVIDOR corre en: https://api.universidad.edu.co (puerto 443)
 *   - El CLIENTE corre en:  https://notas.universidad.edu.co (puerto 443)
 *
 * Son orígenes DIFERENTES → el navegador bloquea las peticiones fetch().
 * El servidor debe indicar explícitamente qué orígenes puede atender.
 *
 * En este ejercicio ambos corren en localhost:8080, pero configuramos CORS
 * para demostrar el concepto y para que funcione si el cliente se sirve
 * desde otro origen (ej: con Live Server de VS Code en puerto 5500).
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                // CLIENT-SERVER: En producción esto sería el dominio del cliente,
                // no "*". Usamos "*" solo para simplificar el ejercicio.
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
