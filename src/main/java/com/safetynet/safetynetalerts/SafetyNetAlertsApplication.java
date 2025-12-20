package com.safetynet.safetynetalerts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principale de l'application SafetyNetAlerts.
 *
 * Cette classe démarre l'application Spring Boot.
 * C'est le point d'entrée du programme (méthode main).
 */
@SpringBootApplication
public class SafetyNetAlertsApplication {

    /**
     * Point d'entrée de l'application.
     * @param args arguments de la ligne de commande (non utilisés ici)
     */
    public static void main(String[] args) {
        SpringApplication.run(SafetyNetAlertsApplication.class, args);
    }
}
