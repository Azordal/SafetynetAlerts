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
 * Tests d'intégration du CRUD /firestation via MockMvc.
 * On accepte n'importe quelle réponse 2xx (selon ton implémentation : 200/201/204).
 */
@SpringBootTest
@AutoConfigureMockMvc
class FirestationCrudTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void firestationCrud_create_update_delete_shouldWork() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String address = "10 Test Street " + id;

        String createJson = """
            { "address": "%s", "station": "5" }
            """.formatted(address);

        String updateJson = """
            { "address": "%s", "station": "2" }
            """.formatted(address);

        mockMvc.perform(post("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(put("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(delete("/firestation")
                        .param("address", address)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is2xxSuccessful());
    }
}