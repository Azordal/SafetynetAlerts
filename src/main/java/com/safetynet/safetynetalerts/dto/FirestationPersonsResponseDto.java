package com.safetynet.safetynetalerts.dto;

import java.util.List;

public class FirestationPersonsResponseDto {

    private List<PersonSummaryDto> persons;
    private long adultCount;
    private long childCount;

    // Constructeur vide pour Jackson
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
