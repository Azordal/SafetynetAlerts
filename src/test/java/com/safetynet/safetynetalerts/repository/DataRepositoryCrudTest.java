package com.safetynet.safetynetalerts.repository;

import com.safetynet.safetynetalerts.model.Firestation;
import com.safetynet.safetynetalerts.model.MedicalRecord;
import com.safetynet.safetynetalerts.model.Person;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests du DataRepository (CRUD en mémoire).
 */
@SpringBootTest
class DataRepositoryCrudTest {

    @Autowired
    private DataRepository repo;

    @Test
    void personCrud_repository() {
        Person p = new Person();
        p.setFirstName("Repo");
        p.setLastName("User");
        p.setAddress("1 Repo Street");
        p.setCity("Culver");
        p.setZip("97451");
        p.setPhone("000");
        p.setEmail("repo.user@email.com");

        assertTrue(repo.addPerson(p));
        assertFalse(repo.addPerson(p)); // doublon

        p.setPhone("111");
        assertTrue(repo.updatePerson(p));

        assertTrue(repo.deletePerson("Repo", "User"));
        assertFalse(repo.deletePerson("Repo", "User"));
    }

    @Test
    void firestationCrud_repository() {
        Firestation fs = new Firestation();
        fs.setAddress("10 Repo Fire St");
        fs.setStation("9");

        assertTrue(repo.addFirestation(fs));
        assertFalse(repo.addFirestation(fs)); // doublon

        assertTrue(repo.updateFirestationStation("10 Repo Fire St", "1"));
        assertFalse(repo.updateFirestationStation("Unknown Address", "2"));

        assertTrue(repo.deleteFirestation("10 Repo Fire St", null));
        assertFalse(repo.deleteFirestation("10 Repo Fire St", null));
    }

    @Test
    void medicalRecordCrud_repository() {
        MedicalRecord mr = new MedicalRecord();
        mr.setFirstName("Repo");
        mr.setLastName("Med");
        mr.setBirthdate("01/01/2000");
        mr.setMedications(List.of("aznol:10mg"));
        mr.setAllergies(List.of("peanut"));

        assertTrue(repo.addMedicalRecord(mr));
        assertFalse(repo.addMedicalRecord(mr)); // doublon

        mr.setMedications(List.of("aznol:20mg"));
        assertTrue(repo.updateMedicalRecord(mr));

        assertTrue(repo.deleteMedicalRecord("Repo", "Med"));
        assertFalse(repo.deleteMedicalRecord("Repo", "Med"));
    }
}
