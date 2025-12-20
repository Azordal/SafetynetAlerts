package com.safetynet.safetynetalerts.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetynet.safetynetalerts.model.DataWrapper;
import com.safetynet.safetynetalerts.model.Firestation;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsable du chargement des données depuis le fichier JSON.
 * Ce composant est au cœur de la couche "d'accès aux données" de l'application.
 *
 * Les listes sont chargées une seule fois au démarrage de l'application
 * (grâce à l'annotation @PostConstruct).
 */
@Repository
public class DataRepository {

    private static final Logger logger = LoggerFactory.getLogger(DataRepository.class);

    /** Liste des personnes chargées depuis data.json. */
    private final List<Person> persons = new ArrayList<>();

    /** Liste des mappings caserne/adresse. */
    private final List<Firestation> firestations = new ArrayList<>();

    /** Liste des dossiers médicaux. */
    private final List<MedicalRecord> medicalrecords = new ArrayList<>();

    /**
     * Charge les données JSON au démarrage de l'application.
     * Les données sont stockées en mémoire dans les listes internes.
     */
    @PostConstruct
    public void loadData() {
        logger.info("Chargement des données depuis data.json");

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // Récupération du fichier data.json dans le classpath (src/main/resources)
            ClassPathResource resource = new ClassPathResource("data.json");

            try (InputStream inputStream = resource.getInputStream()) {

                // Désérialisation du JSON vers un DataWrapper
                DataWrapper dataWrapper = objectMapper.readValue(inputStream, DataWrapper.class);

                persons.clear();
                firestations.clear();
                medicalrecords.clear();

                persons.addAll(dataWrapper.getPersons());
                firestations.addAll(dataWrapper.getFirestations());
                medicalrecords.addAll(dataWrapper.getMedicalrecords());

                logger.info("Données chargées : {} persons, {} firestations, {} medicalrecords",
                        persons.size(), firestations.size(), medicalrecords.size());
            }

        } catch (IOException e) {
            // En cas de problème de lecture ou de parsing du fichier JSON
            logger.error("Erreur lors du chargement de data.json", e);
        }
    }

    // Getters qui exposent les listes aux services (lecture seule au niveau logique).

    public List<Person> getPersons() {
        return persons;
    }

    public List<Firestation> getFirestations() {
        return firestations;
    }

    public List<MedicalRecord> getMedicalrecords() {
        return medicalrecords;
    }
}
