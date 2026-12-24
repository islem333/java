package com.heroforge.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests de bout en bout de l'API (serveur + base H2 en mémoire). */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApiPersonnagesTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private long creer(String nom, String classe) throws Exception {
        String corps = "{\"nom\":\"" + nom + "\",\"classe\":\"" + classe + "\",\"race\":\"HUMAIN\",\"niveau\":3}";
        String reponse = mvc.perform(post("/api/personnages").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(reponse).get("id").asLong();
    }

    @Test
    void creerPuisRelirePersonnage() throws Exception {
        long id = creer("Aragorn", "GUERRIER");
        mvc.perform(get("/api/personnages/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Aragorn"))
                .andExpect(jsonPath("$.classe").value("GUERRIER"))
                .andExpect(jsonPath("$.niveau").value(3))
                .andExpect(jsonPath("$.equipements.length()").value(2))
                .andExpect(jsonPath("$.competences[0]").value("Frappe puissante"));
    }

    @Test
    void nomVideRenvoieErreur400() throws Exception {
        mvc.perform(post("/api/personnages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\" \",\"classe\":\"MAGE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void personnageInconnuRenvoie404() throws Exception {
        mvc.perform(get("/api/personnages/9999")).andExpect(status().isNotFound());
    }

    @Test
    void enchantementEstEnregistrePuisAnnule() throws Exception {
        long id = creer("Merlin", "MAGE");
        int avant = degats(id);
        mvc.perform(post("/api/personnages/" + id + "/equipements/ARME/amelioration")).andExpect(status().isOk());
        assertThat(degats(id)).isGreaterThan(avant);
        mvc.perform(post("/api/actions/annuler")).andExpect(status().isOk());
        assertThat(degats(id)).isEqualTo(avant);
    }

    @Test
    void combatEnregistreVictoireEtEvenements() throws Exception {
        long a = creer("Boromir", "GUERRIER");
        long b = creer("Saroumane", "MAGE");
        mvc.perform(post("/api/combats").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"premierId\":" + a + ",\"secondId\":" + b + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.journal").isArray());
        String evts = mvc.perform(get("/api/evenements")).andReturn().getResponse().getContentAsString();
        assertThat(evts).contains("PERSONNAGE_CREE");
        assertThat(evts).containsAnyOf("VICTOIRE", "MATCH_NUL");
    }

    @Test
    void suppression() throws Exception {
        long id = creer("Gimli", "GUERRIER");
        mvc.perform(delete("/api/personnages/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/personnages/" + id)).andExpect(status().isNotFound());
    }

    private int degats(long id) throws Exception {
        JsonNode n = json.readTree(mvc.perform(get("/api/personnages/" + id))
                .andReturn().getResponse().getContentAsString());
        return n.get("degats").asInt();
    }
}
