package com.safetynet.safetynetalerts.controller;

import com.safetynet.safetynetalerts.SafetyNetAlertsApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour le contrôleur FirestationController.
 * Utilise MockMvc pour simuler de vraies requêtes HTTP sur l'API.
 */
@SpringBootTest(classes = SafetyNetAlertsApplication.class)
@AutoConfigureMockMvc
class FirestationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Vérifie que l'endpoint /firestation répond avec un statut 200
     * et renvoie un JSON contenant le champ "persons".
     */
    @Test
    void givenStationNumber_whenCallFirestationEndpoint_thenReturnOkAndJson() throws Exception {
        mockMvc.perform(get("/firestation")
                        .param("stationNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.persons").exists());
    }
}