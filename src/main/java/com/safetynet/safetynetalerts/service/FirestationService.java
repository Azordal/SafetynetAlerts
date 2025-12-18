package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.FirestationPersonsResponseDto;
import com.safetynet.safetynetalerts.dto.PersonSummaryDto;
import com.safetynet.safetynetalerts.model.Firestation;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.repository.DataRepository;
import com.safetynet.safetynetalerts.util.DateUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FirestationService {

    private static final Logger logger = LogManager.getLogger(FirestationService.class);

    private final DataRepository dataRepository;

    public FirestationService(DataRepository dataRepository) {
        this.dataRepository = dataRepository;
    }

    public FirestationPersonsResponseDto getPersonsByStationNumber(String stationNumber) {
        logger.info("Requête reçue pour /firestation avec stationNumber={}", stationNumber);

        // 1. Adresses couvertes par cette station
        Set<String> addresses = dataRepository.getFirestations().stream()
                .filter(f -> stationNumber.equals(f.getStation()))
                .map(Firestation::getAddress)
                .collect(Collectors.toSet());

        logger.debug("Adresses couvertes par la station {} : {}", stationNumber, addresses);

        // 2. Personnes habitant à ces adresses
        List<Person> persons = dataRepository.getPersons().stream()
                .filter(p -> addresses.contains(p.getAddress()))
                .collect(Collectors.toList());

        logger.debug("Nombre de personnes trouvées pour la station {} : {}", stationNumber, persons.size());

        // 3. Calcul adultes / enfants
        List<MedicalRecord> medicalRecords = dataRepository.getMedicalrecords();

        long childCount = persons.stream()
                .filter(p -> isChild(p, medicalRecords))
                .count();

        long adultCount = persons.size() - childCount;

        // 4. Transformation en DTO pour la réponse
        List<PersonSummaryDto> personDtos = persons.stream()
                .map(p -> new PersonSummaryDto(
                        p.getFirstName(),
                        p.getLastName(),
                        p.getAddress(),
                        p.getPhone()))
                .collect(Collectors.toList());

        FirestationPersonsResponseDto response =
                new FirestationPersonsResponseDto(personDtos, adultCount, childCount);

        logger.info("Réponse préparée pour /firestation station={} -> {} personnes (adultes={}, enfants={})",
                stationNumber, persons.size(), adultCount, childCount);

        return response;
    }

    private boolean isChild(Person person, List<MedicalRecord> medicalRecords) {
        Optional<MedicalRecord> optRecord = medicalRecords.stream()
                .filter(m -> m.getFirstName().equals(person.getFirstName())
                        && m.getLastName().equals(person.getLastName()))
                .findFirst();

        if (optRecord.isEmpty()) {
            return false;
        }

        MedicalRecord record = optRecord.get();
        int age = DateUtil.calculateAge(record.getBirthdate());
        return age <= 18;
    }
}
