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
 * Tests d'intégration du CRUD /person via MockMvc.
 * On accepte n'importe quelle réponse 2xx (selon ton implémentation : 200/201/204).
 */
@SpringBootTest
@AutoConfigureMockMvc
class PersonControllerCrudTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void personCrud_create_update_delete_shouldWork() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 8);

        String createJson = """
            {
              "firstName": "Test%s",
              "lastName": "User%s",
              "address": "10 Test Street",
              "city": "Culver",
              "zip": "97451",
              "phone": "000-000-0000",
              "email": "test.user@email.com"
            }
            """.formatted(id, id);

        String updateJson = """
            {
              "firstName": "Test%s",
              "lastName": "User%s",
              "address": "11 Updated Street",
              "city": "Culver",
              "zip": "97451",
              "phone": "111-111-1111",
              "email": "test.user@email.com"
            }
            """.formatted(id, id);

        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(put("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(delete("/person")
                        .param("firstName", "Test" + id)
                        .param("lastName", "User" + id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is2xxSuccessful());
    }
}
