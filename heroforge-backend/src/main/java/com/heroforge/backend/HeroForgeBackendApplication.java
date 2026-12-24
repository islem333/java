package com.heroforge.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Serveur REST de HeroForge.
 * <ul>
 *     <li>API : http://localhost:8080/api/...</li>
 *     <li>Console H2 (profil par défaut) : http://localhost:8080/h2-console</li>
 * </ul>
 */
@SpringBootApplication
public class HeroForgeBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(HeroForgeBackendApplication.class, args);
    }
}
