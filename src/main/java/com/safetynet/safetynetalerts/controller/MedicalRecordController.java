package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.repository.DataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoint CRUD /medicalRecord
 *
 * - POST : ajoute un dossier médical
 * - PUT  : met à jour un dossier médical (firstName + lastName ne changent pas)
 * - DELETE : supprime un dossier médical (firstName + lastName = identifiant)
 */
@RestController
public class MedicalRecordController {

    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordController.class);

    private final DataRepository dataRepository;

    public MedicalRecordController(DataRepository dataRepository) {
        this.dataRepository = dataRepository;
    }

    /**
     * Ajoute un dossier médical.
     * Body attendu : MedicalRecord JSON.
     */
    @PostMapping("/medicalRecord")
    public ResponseEntity<Void> addMedicalRecord(@RequestBody MedicalRecord record) {
        logger.info("POST /medicalRecord {} {}", record.getFirstName(), record.getLastName());
        dataRepository.addMedicalRecord(record);
        return ResponseEntity.ok().build();
    }

    /**
     * Met à jour un dossier médical existant (clé = firstName + lastName).
     */
    @PutMapping("/medicalRecord")
    public ResponseEntity<?> updateMedicalRecord(@RequestBody MedicalRecord record) {
        logger.info("PUT /medicalRecord {} {}", record.getFirstName(), record.getLastName());
        boolean updated = dataRepository.updateMedicalRecord(record);

        if (!updated) {
            logger.info("MedicalRecord introuvable -> retour JSON vide");
            return ResponseEntity.ok(new Object());
        }
        return ResponseEntity.ok().build();
    }

    /**
     * Supprime un dossier médical via firstName/lastName.
     */
    @DeleteMapping("/medicalRecord")
    public ResponseEntity<?> deleteMedicalRecord(@RequestParam String firstName, @RequestParam String lastName) {
        logger.info("DELETE /medicalRecord {} {}", firstName, lastName);
        boolean deleted = dataRepository.deleteMedicalRecord(firstName, lastName);

        if (!deleted) {
            logger.info("MedicalRecord introuvable -> retour JSON vide");
            return ResponseEntity.ok(new Object());
        }
        return ResponseEntity.ok().build();
    }
}