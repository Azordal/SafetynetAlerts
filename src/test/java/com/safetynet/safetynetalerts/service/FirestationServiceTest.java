package com.safetynet.safetynetalerts.service;

import com.safetynet.safetynetalerts.dto.FirestationPersonsResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FirestationServiceTest {

    @Autowired
    private FirestationService firestationService;

    @Test
    void givenValidStation_whenGetPersons_thenReturnNonEmptyList() {
        FirestationPersonsResponseDto response =
                firestationService.getPersonsByStationNumber("1");

        assertThat(response.getPersons()).isNotNull();
        assertThat(response.getPersons().size()).isGreaterThan(0);
    }
}
