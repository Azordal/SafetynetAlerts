package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.FirestationPersonsResponseDto;
import com.safetynet.safetynetalerts.service.FirestationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FirestationController {

    private static final Logger logger = LoggerFactory.getLogger(FirestationController.class);

    private final FirestationService firestationService;

    public FirestationController(FirestationService firestationService) {
        this.firestationService = firestationService;
    }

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
