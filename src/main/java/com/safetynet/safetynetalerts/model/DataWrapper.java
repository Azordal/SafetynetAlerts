package com.safetynet.safetynetalerts.model;

import java.util.List;

/**
 * Classe utilitaire pour mapper la structure globale du fichier data.json.
 *
 * Le JSON contient trois listes au même niveau :
 *  - persons
 *  - firestations
 *  - medicalrecords
 *
 * Cette classe permet à Jackson de désérialiser tout le fichier en un seul objet.
 */
public class DataWrapper {

    /** Liste de toutes les personnes. */
    private List<Person> persons;

    /** Liste de tous les mappings caserne/adresse. */
    private List<Firestation> firestations;

    /** Liste de tous les dossiers médicaux. */
    private List<MedicalRecord> medicalrecords;

    public DataWrapper() {
    }

    public List<Person> getPersons() {
        return persons;
    }

    public void setPersons(List<Person> persons) {
        this.persons = persons;
    }

    public List<Firestation> getFirestations() {
        return firestations;
    }

    public void setFirestations(List<Firestation> firestations) {
        this.firestations = firestations;
    }

    public List<MedicalRecord> getMedicalrecords() {
        return medicalrecords;
    }

    public void setMedicalrecords(List<MedicalRecord> medicalrecords) {
        this.medicalrecords = medicalrecords;
    }
}