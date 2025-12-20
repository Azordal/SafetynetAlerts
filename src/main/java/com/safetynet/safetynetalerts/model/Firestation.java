package com.safetynet.safetynetalerts.model;

/**
 * Représente un mapping "adresse ↔ numéro de caserne",
 * tel que défini dans la section "firestations" du fichier JSON.
 */
public class Firestation {

    /** Adresse couverte par une caserne. */
    private String address;

    /** Numéro de la caserne de pompiers couvrant cette adresse. */
    private String station;

    public Firestation() {
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getStation() {
        return station;
    }

    public void setStation(String station) {
        this.station = station;
    }
}
