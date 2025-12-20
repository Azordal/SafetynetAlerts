package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.FirestationPersonsResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration de la couche service pour FirestationService.
 * On vérifie ici que la logique métier fonctionne sur les vraies données JSON.
 */
@SpringBootTest
class FirestationServiceTest {

    @Autowired
    private FirestationService firestationService;

    /**
     * Vérifie que l'appel du service avec une station existante
     * renvoie une réponse non nulle et cohérente.
     */
    @Test
    void getPersonsByStationNumber_shouldReturnResult() {
        // GIVEN
        String stationNumber = "1";

        // WHEN
        FirestationPersonsResponseDto result = firestationService.getPersonsByStationNumber(stationNumber);

        // THEN
        assertNotNull(result);
        assertFalse(result.getPersons().isEmpty(), "La liste de personnes ne doit pas être vide");
    }
}
