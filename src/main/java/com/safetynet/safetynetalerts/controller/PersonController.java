package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.repository.DataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Endpoint CRUD /person
 *
 * - POST   /person : ajouter une personne
 * - PUT    /person : mettre à jour une personne (clé = firstName + lastName)
 * - DELETE /person : supprimer une personne (firstName + lastName)
 *
 * Les modifications sont faites en mémoire (RAM). Le fichier data.json n'est pas modifié.
 */
@RestController
public class PersonController {

    private static final Logger logger = LoggerFactory.getLogger(PersonController.class);

    private final DataRepository dataRepository;

    public PersonController(DataRepository dataRepository) {
        this.dataRepository = dataRepository;
    }

    @PostMapping(value = "/person",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addPerson(@RequestBody Person person) {
        logger.info("POST /person {} {}", person.getFirstName(), person.getLastName());

        boolean created = dataRepository.addPerson(person);

        if (created) {
            // 201 = créé
            return ResponseEntity.status(HttpStatus.CREATED).body(person);
        }
        // 409 = conflit (déjà existant)
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "Person already exists"));
    }

    @PutMapping(value = "/person",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updatePerson(@RequestBody Person person) {
        logger.info("PUT /person {} {}", person.getFirstName(), person.getLastName());

        boolean updated = dataRepository.updatePerson(person);

        if (updated) {
            return ResponseEntity.ok(person); // 200 OK
        }
        // 404 = pas trouvé
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Person not found"));
    }

    @DeleteMapping(value = "/person", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deletePerson(@RequestParam String firstName, @RequestParam String lastName) {
        logger.info("DELETE /person {} {}", firstName, lastName);

        boolean deleted = dataRepository.deletePerson(firstName, lastName);

        if (deleted) {
            return ResponseEntity.noContent().build(); // 204 No Content
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Person not found"));
    }
}

