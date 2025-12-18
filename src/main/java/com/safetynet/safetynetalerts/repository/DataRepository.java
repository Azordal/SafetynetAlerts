package com.safetynet.safetynetalerts.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetynet.safetynetalerts.model.DataWrapper;
import com.safetynet.safetynetalerts.model.Firestation;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DataRepository {

    private static final Logger logger = LogManager.getLogger(DataRepository.class);

    private final List<Person> persons = new ArrayList<>();
    private final List<Firestation> firestations = new ArrayList<>();
    private final List<MedicalRecord> medicalrecords = new ArrayList<>();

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

                persons.addAll(dataWrapper.getPersons());
                firestations.addAll(dataWrapper.getFirestations());
                medicalrecords.addAll(dataWrapper.getMedicalrecords());

                logger.info("Données chargées : {} persons, {} firestations, {} medicalrecords",
                        persons.size(), firestations.size(), medicalrecords.size());
            }

        } catch (IOException e) {
            logger.error("Erreur lors du chargement de data.json", e);
        }
    }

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
