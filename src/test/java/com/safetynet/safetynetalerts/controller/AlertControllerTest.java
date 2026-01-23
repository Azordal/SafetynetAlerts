package com.safetynet.safetynetalerts.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour AlertController (endpoints "métier" GET) :
 * - /childAlert
 * - /phoneAlert
 * - /fire
 * - /flood/stations
 * - /personInfo (et alias /personInfolastName)
 * - /communityEmail
 *
 * Ces tests se basent sur le data.json fourni (Culver / Boyd / 1509 Culver St etc.).
 */
@SpringBootTest
@AutoConfigureMockMvc
class AlertControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ==========================
    // /childAlert
    // ==========================

    @Test
    void childAlert_shouldReturnChildrenAndHousehold_whenChildrenExist() throws Exception {
        // 1509 Culver St contient des Boyd dont au moins un enfant dans ton JSON
        mockMvc.perform(get("/childAlert")
                        .param("address", "1509 Culver St")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                // children doit exister et être non vide
                .andExpect(jsonPath("$.children").exists())
                .andExpect(jsonPath("$.children", not(empty())))
                // otherHouseholdMembers doit exister (peut être vide ou non selon l'adresse)
                .andExpect(jsonPath("$.otherHouseholdMembers").exists());
    }

    @Test
    void childAlert_shouldReturnEmptyObject_whenAddressNotFound() throws Exception {
        mockMvc.perform(get("/childAlert")
                        .param("address", "Unknown Address")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                // le controller renvoie Map.of() => {}
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{}"));
    }

    @Test
    void childAlert_shouldReturnEmptyString_whenNoChildrenAtAddress() throws Exception {
        // 644 Gershwin Cir (Peter Duncan né en 2000) => foyer sans enfant dans le JSON fourni
        mockMvc.perform(get("/childAlert")
                        .param("address", "644 Gershwin Cir")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                // selon ton implémentation : ResponseEntity.ok("") => corps vide (ou chaîne vide)
                .andExpect(content().string(anyOf(is(""), is("\"\""))));
    }

    // ==========================
    // /phoneAlert
    // ==========================

    @Test
    void phoneAlert_shouldReturnListOfPhones() throws Exception {
        mockMvc.perform(get("/phoneAlert")
                        .param("firestation", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                // réponse = JSON array
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", not(empty())));
    }

    // ==========================
    // /fire
    // ==========================

    @Test
    void fire_shouldReturnStationAndResidents_whenAddressExists() throws Exception {
        mockMvc.perform(get("/fire")
                        .param("address", "1509 Culver St")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.stationNumber").exists())
                .andExpect(jsonPath("$.residents").exists())
                .andExpect(jsonPath("$.residents", not(empty())))
                // un resident a des champs attendus
                .andExpect(jsonPath("$.residents[0].firstName").exists())
                .andExpect(jsonPath("$.residents[0].lastName").exists())
                .andExpect(jsonPath("$.residents[0].age").exists())
                .andExpect(jsonPath("$.residents[0].medications").exists())
                .andExpect(jsonPath("$.residents[0].allergies").exists());
    }

    @Test
    void fire_shouldReturnEmptyObject_whenAddressNotFound() throws Exception {
        mockMvc.perform(get("/fire")
                        .param("address", "Unknown Address")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{}"));
    }

    // ==========================
    // /flood/stations
    // ==========================

    @Test
    void floodStations_shouldReturnHouseholdsGroupedByAddress() throws Exception {
        mockMvc.perform(get("/flood/stations")
                        .param("stations", "1,2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                // selon ton implémentation, la réponse est une LISTE de foyers (JSON array)
                .andExpect(jsonPath("$").isArray());
    }

    // ==========================
    // /personInfo (+ alias spec)
    // ==========================

    @Test
    void personInfo_shouldReturnList_whenLastNameExists() throws Exception {
        mockMvc.perform(get("/personInfo")
                        .param("lastName", "Boyd")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0].address").exists())
                .andExpect(jsonPath("$[0].age").exists())
                .andExpect(jsonPath("$[0].email").exists())
                .andExpect(jsonPath("$[0].medications").exists())
                .andExpect(jsonPath("$[0].allergies").exists());
    }

    @Test
    void personInfo_aliasRoute_shouldAlsoWork() throws Exception {
        // Alias pour gérer la typo des specs (personInfolastName=...)
        mockMvc.perform(get("/personInfolastName")
                        .param("lastName", "Boyd")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    // ==========================
    // /communityEmail
    // ==========================

    @Test
    void communityEmail_shouldReturnEmailsByCity() throws Exception {
        mockMvc.perform(get("/communityEmail")
                        .param("city", "Culver")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", not(empty())))
                // dans ton JSON, il y a notamment "jaboyd@email.com" à Culver
                .andExpect(jsonPath("$", hasItem("jaboyd@email.com")));
    }
}