package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.dto.FirestationPersonsResponseDto;
import com.safetynet.safetynetalerts.model.Firestation;
import com.safetynet.safetynetalerts.repository.DataRepository;
import com.safetynet.safetynetalerts.service.FirestationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Contrôleur REST pour l'endpoint /firestation :
 * - GET  /firestation?stationNumber=X  : infos habitants + compte adultes/enfants
 * - POST /firestation                 : ajoute mapping (address, station)
 * - PUT  /firestation                 : met à jour mapping (address, station) via JSON
 * - DELETE /firestation?address=... ou ?station=... : supprime mapping
 */
@RestController
public class FirestationController {

    private static final Logger logger = LoggerFactory.getLogger(FirestationController.class);

    private final FirestationService firestationService;
    private final DataRepository dataRepository;

    public FirestationController(FirestationService firestationService, DataRepository dataRepository) {
        this.firestationService = firestationService;
        this.dataRepository = dataRepository;
    }

    // ==========================
    // GET : /firestation?stationNumber=X
    // ==========================
    @GetMapping(value = "/firestation", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FirestationPersonsResponseDto> getPersonsByStation(
            @RequestParam("stationNumber") String stationNumber) {

        logger.info("GET /firestation?stationNumber={}", stationNumber);

        try {
            FirestationPersonsResponseDto response =
                    firestationService.getPersonsByStationNumber(stationNumber);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Erreur GET /firestation", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // ==========================
    // POST : /firestation (JSON body)
    // ==========================
    @PostMapping(value = "/firestation",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addMapping(@RequestBody Firestation mapping) {
        logger.info("POST /firestation address={} station={}", mapping.getAddress(), mapping.getStation());

        try {
            dataRepository.addFirestation(mapping);
            return ResponseEntity.ok(Map.of("status", "created"));

        } catch (Exception e) {
            logger.error("Erreur POST /firestation", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // ==========================
    // PUT : /firestation (JSON body)
    // ==========================
    @PutMapping(value = "/firestation",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateMapping(@RequestBody Firestation mapping) {
        logger.info("PUT /firestation address={} station={}", mapping.getAddress(), mapping.getStation());

        try {
            boolean updated = dataRepository.updateFirestationStation(mapping.getAddress(), mapping.getStation());

            // IMPORTANT : si introuvable => JSON vide {} (spec)
            if (!updated) {
                return ResponseEntity.ok(Map.of());
            }
            return ResponseEntity.ok(Map.of("status", "updated"));

        } catch (Exception e) {
            logger.error("Erreur PUT /firestation", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // ==========================
    // DELETE : /firestation?address=...  ou  /firestation?station=...
    // ==========================
    @DeleteMapping(value = "/firestation", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deleteMapping(
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "station", required = false) String station) {

        logger.info("DELETE /firestation address={} station={}", address, station);

        try {
            boolean deleted = dataRepository.deleteFirestation(address, station);

            // si introuvable => JSON vide {}
            if (!deleted) {
                return ResponseEntity.ok(Map.of());
            }
            return ResponseEntity.ok(Map.of("status", "deleted"));

        } catch (Exception e) {
            logger.error("Erreur DELETE /firestation", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}