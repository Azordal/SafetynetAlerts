package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.FirestationPersonsResponseDto;
import com.safetynet.safetynetalerts.service.FirestationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST exposant l'endpoint /firestation.
 *
 * Il reçoit un numéro de caserne en paramètre,
 * appelle la couche service pour récupérer les données,
 * puis renvoie la réponse au format JSON.
 */
@RestController
public class FirestationController {

    private static final Logger logger = LoggerFactory.getLogger(FirestationController.class);

    /** Service métier utilisé pour traiter la logique liée aux casernes. */
    private final FirestationService firestationService;

    /**
     * Injection du service via le constructeur (bonne pratique Spring).
     *
     * @param firestationService service gérant la logique métier
     */
    public FirestationController(FirestationService firestationService) {
        this.firestationService = firestationService;
    }

    /**
     * Endpoint HTTP GET : /firestation?stationNumber={X}
     *
     * @param stationNumber numéro de la caserne (ex : "1")
     * @return 200 OK avec la liste des personnes et le nombre d'adultes / enfants,
     *         ou 500 Internal Server Error en cas de problème.
     */
    @GetMapping("/firestation")
    public ResponseEntity<FirestationPersonsResponseDto> getPersonsByStation(
            @RequestParam("stationNumber") String stationNumber) {

        logger.info("Requête HTTP GET /firestation?stationNumber={}", stationNumber);

        try {
            FirestationPersonsResponseDto response =
                    firestationService.getPersonsByStationNumber(stationNumber);

            logger.info("Réponse HTTP 200 pour /firestation stationNumber={}", stationNumber);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Erreur lors du traitement de /firestation stationNumber={}", stationNumber, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
