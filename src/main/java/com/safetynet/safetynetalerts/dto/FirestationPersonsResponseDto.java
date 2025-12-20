package com.safetynet.safetynetalerts.dto;

import java.util.List;

/**
 * DTO représentant la réponse complète de l'endpoint /firestation.
 *
 * Il contient :
 *  - la liste des personnes desservies par une caserne
 *  - le nombre d'adultes
 *  - le nombre d'enfants
 */
public class FirestationPersonsResponseDto {

    /** Liste des personnes couvertes par la caserne. */
    private List<PersonSummaryDto> persons;

    /** Nombre total d'adultes. */
    private long adultCount;

    /** Nombre total d'enfants. */
    private long childCount;

    public FirestationPersonsResponseDto() {
    }

    public FirestationPersonsResponseDto(List<PersonSummaryDto> persons, long adultCount, long childCount) {
        this.persons = persons;
        this.adultCount = adultCount;
        this.childCount = childCount;
    }

    public List<PersonSummaryDto> getPersons() {
        return persons;
    }

    public void setPersons(List<PersonSummaryDto> persons) {
        this.persons = persons;
    }

    public long getAdultCount() {
        return adultCount;
    }

    public void setAdultCount(long adultCount) {
        this.adultCount = adultCount;
    }

    public long getChildCount() {
        return childCount;
    }

    public void setChildCount(long childCount) {
        this.childCount = childCount;
    }
}
