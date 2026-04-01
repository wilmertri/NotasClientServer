package com.universidad.notas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación.
 *
 * CLIENT-SERVER: Este proceso es el SERVIDOR. Al arrancar, expone una API REST
 * en http://localhost:8080/api/** que cualquier cliente HTTP puede consumir.
 *
 * El cliente web (HTML + JavaScript) está en src/main/resources/static/ y
 * se sirve como archivos estáticos. Conceptualmente, podría desplegarse en
 * un servidor separado (Nginx, CDN) sin tocar una sola línea de este servidor.
 */
@SpringBootApplication
public class NotasApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotasApplication.class, args);
    }
}
