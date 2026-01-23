package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.model.Firestation;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import com.safetynet.safetynetalerts.repository.DataRepository;
import com.safetynet.safetynetalerts.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AlertController
 *
 * Ce contrôleur regroupe les endpoints GET "métier" demandés par le cahier des charges :
 * - /childAlert
 * - /phoneAlert
 * - /fire
 * - /flood/stations
 * - /personInfo (et alias /personInfolastName)
 * - /communityEmail
 *
 * Objectif : rester compact (1 seule classe) tout en respectant le format des réponses.
 */
@RestController
public class AlertController {

    private static final Logger logger = LoggerFactory.getLogger(AlertController.class);

    private final DataRepository repo;

    public AlertController(DataRepository repo) {
        this.repo = repo;
    }

    // =========================================================
    // GET /childAlert?address=<address>
    // =========================================================
    @GetMapping(value = "/childAlert", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> childAlert(@RequestParam("address") String address) {
        logger.info("GET /childAlert address={}", address);

        List<Person> household = repo.getPersons().stream()
                .filter(p -> address.equals(p.getAddress()))
                .toList();

        // Adresse introuvable -> JSON vide
        if (household.isEmpty()) {
            return ResponseEntity.ok(Map.of());
        }

        Map<String, MedicalRecord> mrIndex = medicalRecordIndex();

        List<Map<String, Object>> children = new ArrayList<>();
        List<Map<String, Object>> otherMembers = new ArrayList<>();

        for (Person p : household) {
            MedicalRecord mr = mrIndex.get(key(p.getFirstName(), p.getLastName()));
            int age = (mr == null) ? 999 : DateUtil.calculateAge(mr.getBirthdate());

            if (age <= 18) {
                children.add(Map.of(
                        "firstName", p.getFirstName(),
                        "lastName", p.getLastName(),
                        "age", age
                ));
            } else {
                otherMembers.add(Map.of(
                        "firstName", p.getFirstName(),
                        "lastName", p.getLastName()
                ));
            }
        }

        // S'il n'y a pas d'enfant -> la spec autorise une chaîne vide
        if (children.isEmpty()) {
            return ResponseEntity.ok("");
        }

        // Réponse attendue : enfants + autres membres du foyer
        return ResponseEntity.ok(Map.of(
                "children", children,
                "otherHouseholdMembers", otherMembers
        ));
    }

    // =========================================================
    // GET /phoneAlert?firestation=<firestation_number>
    // =========================================================
    @GetMapping(value = "/phoneAlert", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<String>> phoneAlert(@RequestParam("firestation") String firestationNumber) {
        logger.info("GET /phoneAlert firestation={}", firestationNumber);

        Set<String> addresses = repo.getFirestations().stream()
                .filter(f -> firestationNumber.equals(f.getStation()))
                .map(Firestation::getAddress)
                .collect(Collectors.toSet());

        // Station introuvable -> liste vide
        if (addresses.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }

        List<String> phones = repo.getPersons().stream()
                .filter(p -> addresses.contains(p.getAddress()))
                .map(Person::getPhone)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return ResponseEntity.ok(phones);
    }

    // =========================================================
    // GET /fire?address=<address>
    // =========================================================
    @GetMapping(value = "/fire", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> fire(@RequestParam("address") String address) {
        logger.info("GET /fire address={}", address);

        // Si adresse inconnue -> JSON vide
        boolean addressExists = repo.getPersons().stream().anyMatch(p -> address.equals(p.getAddress()));
        if (!addressExists) {
            return ResponseEntity.ok(Map.of());
        }

        // Station qui dessert l'adresse (première trouvée)
        String stationNumber = repo.getFirestations().stream()
                .filter(f -> address.equals(f.getAddress()))
                .map(Firestation::getStation)
                .findFirst()
                .orElse("");

        Map<String, MedicalRecord> mrIndex = medicalRecordIndex();

        List<Map<String, Object>> residents = repo.getPersons().stream()
                .filter(p -> address.equals(p.getAddress()))
                .map(p -> {
                    MedicalRecord mr = mrIndex.get(key(p.getFirstName(), p.getLastName()));
                    int age = (mr == null) ? 0 : DateUtil.calculateAge(mr.getBirthdate());

                    List<String> meds = (mr == null || mr.getMedications() == null) ? List.of() : mr.getMedications();
                    List<String> alls = (mr == null || mr.getAllergies() == null) ? List.of() : mr.getAllergies();

                    return Map.<String, Object>of(
                            "firstName", p.getFirstName(),
                            "lastName", p.getLastName(),
                            "phone", p.getPhone(),
                            "age", age,
                            "medications", meds,
                            "allergies", alls
                    );
                })
                .toList();

        return ResponseEntity.ok(Map.of(
                "stationNumber", stationNumber,
                "residents", residents
        ));
    }

    // =========================================================
    // GET /flood/stations?stations=1,2,3
    // =========================================================
    @GetMapping(value = "/flood/stations", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> floodStations(@RequestParam("stations") String stations) {
        logger.info("GET /flood/stations stations={}", stations);

        List<String> stationList = Arrays.stream(stations.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();

        Set<String> stationSet = new HashSet<>(stationList);

        Set<String> addresses = repo.getFirestations().stream()
                .filter(f -> stationSet.contains(f.getStation()))
                .map(Firestation::getAddress)
                .collect(Collectors.toSet());

        Map<String, MedicalRecord> mrIndex = medicalRecordIndex();

        // Réponse : liste groupée par adresse
        List<Map<String, Object>> households = addresses.stream()
                .map(addr -> {
                    List<Map<String, Object>> residents = repo.getPersons().stream()
                            .filter(p -> addr.equals(p.getAddress()))
                            .map(p -> {
                                MedicalRecord mr = mrIndex.get(key(p.getFirstName(), p.getLastName()));
                                int age = (mr == null) ? 0 : DateUtil.calculateAge(mr.getBirthdate());

                                List<String> meds = (mr == null || mr.getMedications() == null) ? List.of() : mr.getMedications();
                                List<String> alls = (mr == null || mr.getAllergies() == null) ? List.of() : mr.getAllergies();

                                return Map.<String, Object>of(
                                        "firstName", p.getFirstName(),
                                        "lastName", p.getLastName(),
                                        "phone", p.getPhone(),
                                        "age", age,
                                        "medications", meds,
                                        "allergies", alls
                                );
                            })
                            .toList();

                    return Map.<String, Object>of(
                            "address", addr,
                            "residents", residents
                    );
                })
                .toList();

        return ResponseEntity.ok(households);
    }

    // =========================================================
    // GET /personInfo?lastName=<lastName>
    // + alias /personInfolastName?lastName=<lastName> (spec typo)
    // =========================================================
    @GetMapping(value = {"/personInfo", "/personInfolastName"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Map<String, Object>>> personInfo(@RequestParam("lastName") String lastName) {
        logger.info("GET /personInfo lastName={}", lastName);

        Map<String, MedicalRecord> mrIndex = medicalRecordIndex();

        List<Map<String, Object>> result = repo.getPersons().stream()
                .filter(p -> lastName.equals(p.getLastName()))
                .map(p -> {
                    MedicalRecord mr = mrIndex.get(key(p.getFirstName(), p.getLastName()));
                    int age = (mr == null) ? 0 : DateUtil.calculateAge(mr.getBirthdate());

                    List<String> meds = (mr == null || mr.getMedications() == null) ? List.of() : mr.getMedications();
                    List<String> alls = (mr == null || mr.getAllergies() == null) ? List.of() : mr.getAllergies();

                    return Map.<String, Object>of(
                            "firstName", p.getFirstName(),
                            "lastName", p.getLastName(),
                            "address", p.getAddress(),
                            "age", age,
                            "email", p.getEmail(),
                            "medications", meds,
                            "allergies", alls
                    );
                })
                .toList();

        // Spec: si nom introuvable -> peut être liste vide (JSON vide)
        return ResponseEntity.ok(result);
    }

    // =========================================================
    // GET /communityEmail?city=<city>
    // =========================================================
    @GetMapping(value = "/communityEmail", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<String>> communityEmail(@RequestParam("city") String city) {
        logger.info("GET /communityEmail city={}", city);

        List<String> emails = repo.getPersons().stream()
                .filter(p -> city.equals(p.getCity()))
                .map(Person::getEmail)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return ResponseEntity.ok(emails);
    }

    // =========================
    // Helpers
    // =========================
    private Map<String, MedicalRecord> medicalRecordIndex() {
        return repo.getMedicalrecords().stream()
                .collect(Collectors.toMap(
                        m -> key(m.getFirstName(), m.getLastName()),
                        m -> m,
                        (a, b) -> a
                ));
    }

    private String key(String firstName, String lastName) {
        return firstName + "|" + lastName;
    }
}