package com.safetynet.safetynetalerts.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration du CRUD /medicalRecord via MockMvc.
 * On accepte n'importe quelle réponse 2xx.
 *
 * ⚠️ Si tu obtiens 406, c'est que ton controller renvoie encore un objet non sérialisable
 * (ex: new Object()) au lieu d'un {} (Map.of()).
 */
@SpringBootTest
@AutoConfigureMockMvc
class MedicalRecordCrudTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void medicalRecordCrud_create_update_delete_shouldWork() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String firstName = "Test" + id;
        String lastName = "User" + id;

        String createJson = """
            {
              "firstName": "%s",
              "lastName": "%s",
              "birthdate": "01/01/2000",
              "medications": ["aznol:10mg"],
              "allergies": ["peanut"]
            }
            """.formatted(firstName, lastName);

        String updateJson = """
            {
              "firstName": "%s",
              "lastName": "%s",
              "birthdate": "01/01/2000",
              "medications": ["aznol:20mg"],
              "allergies": []
            }
            """.formatted(firstName, lastName);

        mockMvc.perform(post("/medicalRecord")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(put("/medicalRecord")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(delete("/medicalRecord")
                        .param("firstName", firstName)
                        .param("lastName", lastName)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is2xxSuccessful());
    }
}