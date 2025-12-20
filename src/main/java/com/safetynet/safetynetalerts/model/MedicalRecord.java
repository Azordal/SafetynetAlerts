package com.safetynet.safetynetalerts.model;

import java.util.List;

/**
 * Représente un dossier médical tel que décrit dans la section "medicalrecords" du JSON.
 * Il contient les informations nécessaires pour calculer l'âge et connaître
 * les médicaments et allergies d'une personne.
 */
public class MedicalRecord {

    /** Prénom de la personne concernée. */
    private String firstName;

    /** Nom de famille de la personne concernée. */
    private String lastName;

    /** Date de naissance au format MM/dd/yyyy (ex : 03/06/1984). */
    private String birthdate;

    /** Liste des médicaments prescrits (avec dosage). */
    private List<String> medications;

    /** Liste des allergies connues. */
    private List<String> allergies;

    public MedicalRecord() {
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(String birthdate) {
        this.birthdate = birthdate;
    }

    public List<String> getMedications() {
        return medications;
    }

    public void setMedications(List<String> medications) {
        this.medications = medications;
    }

    public List<String> getAllergies() {
        return allergies;
    }

    public void setAllergies(List<String> allergies) {
        this.allergies = allergies;
    }
}
