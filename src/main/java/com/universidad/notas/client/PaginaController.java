package com.universidad.notas.client;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * CLIENTE - Controlador que sirve las páginas HTML del cliente web.
 *
 * CLIENT-SERVER: Este controlador NO es parte de la API REST del servidor.
 * Su único propósito es redirigir rutas amigables a los archivos HTML estáticos.
 *
 * En un proyecto real, las páginas HTML estarían en un servidor completamente
 * separado (Nginx, CDN, servidor Node.js). Aquí los servimos desde el mismo
 * proceso Spring Boot solo por simplicidad del ejercicio.
 *
 * IMPORTANTE: Este controller devuelve nombres de vistas (redirecciones a HTML),
 * no JSON. Es la excepción al principio "el servidor solo devuelve JSON" porque
 * técnicamente es la parte CLIENTE del proyecto, no la API.
 *
 * Los endpoints /api/** son el servidor → solo JSON.
 * Las rutas / ** sin /api son el cliente → sirven HTML.
 */
@Controller
public class PaginaController {

    @GetMapping("/")
    public String index() {
        // CLIENT-SERVER: Redirige a la página principal del cliente web.
        return "redirect:/index.html";
    }
}
