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
 * DataRepository
 *
 * Repository chargé de lire le fichier data.json au démarrage et de conserver
 * les données en mémoire (RAM) sous forme de listes.
 *
 * ⚠️ Important :
 * - Les opérations CRUD (POST/PUT/DELETE) modifient uniquement ces listes en mémoire.
 * - Le fichier data.json n'est pas modifié (pas de persistance fichier / base de données).
 */
@Repository
public class DataRepository {

    private static final Logger logger = LoggerFactory.getLogger(DataRepository.class);

    /** Liste des personnes chargées depuis data.json. */
    private final List<Person> persons = new ArrayList<>();

    /** Liste des mappings caserne/adresse chargés depuis data.json. */
    private final List<Firestation> firestations = new ArrayList<>();

    /** Liste des dossiers médicaux chargés depuis data.json. */
    private final List<MedicalRecord> medicalrecords = new ArrayList<>();

    /**
     * Chargement des données au démarrage de l'application.
     * Spring appelle cette méthode automatiquement après l'instanciation du bean.
     */
    @PostConstruct
    public void loadData() {
        logger.info("Chargement des données depuis data.json");

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            ClassPathResource resource = new ClassPathResource("data.json");
            try (InputStream inputStream = resource.getInputStream()) {

                DataWrapper dataWrapper = objectMapper.readValue(inputStream, DataWrapper.class);

                persons.clear();
                firestations.clear();
                medicalrecords.clear();

                if (dataWrapper.getPersons() != null) {
                    persons.addAll(dataWrapper.getPersons());
                }
                if (dataWrapper.getFirestations() != null) {
                    firestations.addAll(dataWrapper.getFirestations());
                }
                if (dataWrapper.getMedicalrecords() != null) {
                    medicalrecords.addAll(dataWrapper.getMedicalrecords());
                }

                logger.info("Données chargées : {} persons, {} firestations, {} medicalrecords",
                        persons.size(), firestations.size(), medicalrecords.size());
            }
        } catch (IOException e) {
            logger.error("Erreur lors du chargement de data.json", e);
        }
    }

    // ==========================
    // GETTERS (accès aux données en mémoire)
    // ==========================

    public List<Person> getPersons() {
        return persons;
    }

    public List<Firestation> getFirestations() {
        return firestations;
    }

    public List<MedicalRecord> getMedicalrecords() {
        return medicalrecords;
    }

    // ==========================
    // CRUD PERSON (en mémoire)
    // ==========================

    /**
     * Ajoute une personne si elle n'existe pas déjà (clé = firstName + lastName).
     * @return true si ajout effectué, false si la personne existe déjà
     */
    public boolean addPerson(Person person) {
        boolean exists = persons.stream().anyMatch(p ->
                p.getFirstName().equals(person.getFirstName())
                        && p.getLastName().equals(person.getLastName())
        );

        if (exists) {
            return false;
        }

        persons.add(person);
        return true;
    }

    /**
     * Met à jour une personne existante (clé = firstName + lastName).
     * @return true si mise à jour effectuée, false si introuvable
     */
    public boolean updatePerson(Person person) {
        for (int i = 0; i < persons.size(); i++) {
            Person p = persons.get(i);
            if (p.getFirstName().equals(person.getFirstName())
                    && p.getLastName().equals(person.getLastName())) {

                persons.set(i, person);
                return true;
            }
        }
        return false;
    }

    /**
     * Supprime une personne (clé = firstName + lastName).
     * @return true si suppression effectuée, false si introuvable
     */
    public boolean deletePerson(String firstName, String lastName) {
        return persons.removeIf(p ->
                p.getFirstName().equals(firstName) && p.getLastName().equals(lastName)
        );
    }

    // ==========================
    // CRUD FIRESTATION (en mémoire)
    // ==========================

    /**
     * Ajoute un mapping caserne/adresse.
     * @return true si ajouté, false si un mapping identique (address + station) existe déjà
     */
    public boolean addFirestation(Firestation firestation) {
        boolean exists = firestations.stream().anyMatch(f ->
                f.getAddress().equals(firestation.getAddress())
                        && f.getStation().equals(firestation.getStation())
        );

        if (exists) {
            return false;
        }

        firestations.add(firestation);
        return true;
    }

    /**
     * Met à jour le numéro de station associé à une adresse.
     * @return true si au moins un mapping a été mis à jour, false sinon
     */
    public boolean updateFirestationStation(String address, String station) {
        boolean updated = false;

        for (Firestation f : firestations) {
            if (f.getAddress().equals(address)) {
                f.setStation(station);
                updated = true;
            }
        }

        return updated;
    }

    /**
     * Supprime un mapping par adresse OU par station (selon ce qui est fourni).
     * - si address est fourni : supprime tous les mappings de cette adresse
     * - sinon si station est fourni : supprime tous les mappings de cette station
     * @return true si suppression effectuée, false sinon
     */
    public boolean deleteFirestation(String address, String station) {
        if (address != null && !address.isBlank()) {
            return firestations.removeIf(f -> f.getAddress().equals(address));
        }
        if (station != null && !station.isBlank()) {
            return firestations.removeIf(f -> f.getStation().equals(station));
        }
        return false;
    }

    // ==========================
    // CRUD MEDICALRECORD (en mémoire)
    // ==========================

    /**
     * Ajoute un dossier médical si il n'existe pas déjà (clé = firstName + lastName).
     * @return true si ajouté, false si déjà existant
     */
    public boolean addMedicalRecord(MedicalRecord record) {
        boolean exists = medicalrecords.stream().anyMatch(m ->
                m.getFirstName().equals(record.getFirstName())
                        && m.getLastName().equals(record.getLastName())
        );

        if (exists) {
            return false;
        }

        medicalrecords.add(record);
        return true;
    }

    /**
     * Met à jour un dossier médical existant (clé = firstName + lastName).
     * @return true si mise à jour effectuée, false si introuvable
     */
    public boolean updateMedicalRecord(MedicalRecord record) {
        for (int i = 0; i < medicalrecords.size(); i++) {
            MedicalRecord m = medicalrecords.get(i);
            if (m.getFirstName().equals(record.getFirstName())
                    && m.getLastName().equals(record.getLastName())) {

                medicalrecords.set(i, record);
                return true;
            }
        }
        return false;
    }

    /**
     * Supprime un dossier médical (clé = firstName + lastName).
     * @return true si suppression effectuée, false si introuvable
     */
    public boolean deleteMedicalRecord(String firstName, String lastName) {
        return medicalrecords.removeIf(m ->
                m.getFirstName().equals(firstName) && m.getLastName().equals(lastName)
        );
    }
}

