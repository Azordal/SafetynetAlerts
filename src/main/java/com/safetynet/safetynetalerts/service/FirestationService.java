package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.FirestationPersonsResponseDto;
import com.safetynet.safetynetalerts.dto.PersonSummaryDto;
import com.safetynet.safetynetalerts.model.Firestation;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.repository.DataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des casernes de pompiers.
 *
 * Cette classe contient la logique de filtrage des données
 * pour répondre aux besoins de l'endpoint /firestation.
 */
@Service
public class FirestationService {

    private static final Logger logger = LoggerFactory.getLogger(FirestationService.class);

    /** Format des dates de naissance dans le JSON (MM/dd/yyyy). */
    private static final DateTimeFormatter BIRTHDATE_FORMATTER =
            DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final DataRepository dataRepository;

    public FirestationService(DataRepository dataRepository) {
        this.dataRepository = dataRepository;
    }

    /**
     * Récupère toutes les personnes couvertes par une caserne donnée,
     * puis calcule le nombre d'adultes et d'enfants.
     *
     * @param stationNumber numéro de la caserne (ex : "1")
     * @return DTO contenant la liste des personnes et les statistiques adultes/enfants
     */
    public FirestationPersonsResponseDto getPersonsByStationNumber(String stationNumber) {
        logger.info("Requête reçue pour /firestation avec stationNumber={}", stationNumber);

        // 1) Récupérer les adresses couvertes par la caserne
        Set<String> addresses = dataRepository.getFirestations().stream()
                .filter(f -> stationNumber.equals(f.getStation()))
                .map(Firestation::getAddress)
                .collect(Collectors.toSet());

        // 2) Récupérer les personnes vivant à ces adresses
        List<Person> persons = dataRepository.getPersons().stream()
                .filter(p -> addresses.contains(p.getAddress()))
                .toList();

        // 3) Transformer les objets Person en DTO légers pour la réponse
        List<PersonSummaryDto> personDtos = persons.stream()
                .map(p -> new PersonSummaryDto(
                        p.getFirstName(),
                        p.getLastName(),
                        p.getAddress(),
                        p.getPhone()))
                .toList();

        // 4) Comptage des adultes / enfants
        long adultCount = persons.stream()
                .filter(this::isAdult)
                .count();

        long childCount = persons.size() - adultCount;

        logger.info("Réponse préparée pour station={} -> {} personnes (adultes={}, enfants={})",
                stationNumber, persons.size(), adultCount, childCount);

        return new FirestationPersonsResponseDto(personDtos, adultCount, childCount);
    }

    /**
     * Détermine si une personne est adulte à partir de son dossier médical.
     * Si aucun dossier n'est trouvé, on considère la personne comme adulte par défaut.
     *
     * @param person personne à évaluer
     * @return true si la personne a plus de 18 ans, false sinon
     */
    private boolean isAdult(Person person) {
        MedicalRecord record = dataRepository.getMedicalrecords().stream()
                .filter(m -> m.getFirstName().equals(person.getFirstName())
                        && m.getLastName().equals(person.getLastName()))
                .findFirst()
                .orElse(null);

        if (record == null) {
            // Par défaut, si pas de dossier, on considère adulte
            return true;
        }

        LocalDate birthdate = LocalDate.parse(record.getBirthdate(), BIRTHDATE_FORMATTER);
        int age = Period.between(birthdate, LocalDate.now()).getYears();

        return age > 18;
    }
}
