package com.agence.location;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Démarre le contexte complet sur H2 (profil « test ») et vérifie la sécurité de bout en bout. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LocationVoituresApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void ressourceProtegeeSansJetonRenvoie401() throws Exception {
        mockMvc.perform(get("/api/v1/vehicules"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTHENTIFICATION"));
    }

    @Test
    void connexionAdministrateurEtAccesAuxStatistiques() throws Exception {
        String reponse = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"username\":\"admin\",\"password\":\"Admin@12345\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String token = new com.fasterxml.jackson.databind.ObjectMapper().readTree(reponse).get("accessToken").asText();

        mockMvc.perform(get("/api/v1/statistiques").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nbVehicules").exists());
    }

    @Test
    void inscriptionClientPuisInterdictionDesRessourcesAdministrateur() throws Exception {
        String reponse = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {"username":"client1","password":"MotDePasse1!","email":"client1@test.tn",
                                 "nom":"Ben Ali","prenom":"Sami","telephone":"20123456",
                                 "dateNaissance":"1995-05-10","numeroPermis":"P-0001","datePermis":"2018-06-01"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String token = new com.fasterxml.jackson.databind.ObjectMapper().readTree(reponse).get("accessToken").asText();

        mockMvc.perform(get("/api/v1/utilisateurs").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/clients/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroPermis").value("P-0001"));
    }

    @Test
    void inscriptionAvecDonneesInvalidesRenvoie400() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("{\"username\":\"x\",\"password\":\"court\",\"email\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"))
                .andExpect(jsonPath("$.violations").exists());
    }
}
