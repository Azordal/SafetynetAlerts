package com.safetynet.safetynetalerts.dto;

/**
 * DTO léger représentant les informations utiles d'une personne
 * dans la réponse de l'endpoint /firestation.
 */
public class PersonSummaryDto {

    /** Prénom de la personne. */
    private String firstName;

    /** Nom de famille de la personne. */
    private String lastName;

    /** Adresse de la personne. */
    private String address;

    /** Numéro de téléphone. */
    private String phone;

    /** Constructeur vide requis pour la sérialisation/désérialisation JSON. */
    public PersonSummaryDto() {
    }

    /** Constructeur pratique pour remplir le DTO depuis un objet Person. */
    public PersonSummaryDto(String firstName, String lastName, String address, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.phone = phone;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
