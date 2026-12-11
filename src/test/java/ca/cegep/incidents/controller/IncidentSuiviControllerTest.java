package ca.cegep.incidents.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.LocalRepository;
import ca.cegep.incidents.repository.PosteRepository;
import ca.cegep.incidents.service.IncidentService;
import ca.cegep.incidents.service.IncidentSuiviService;
import ca.cegep.incidents.service.LocalService;

class IncidentSuiviControllerTest {

    private MockMvc mvc;
    private IncidentService incidentService;

    private static final String HISTORIQUE =
            "/api/incidents/1/historique";

    private static final String COMMENTAIRES =
            "/api/incidents/1/commentaires";

    @BeforeEach
    void preparer() {

        IncidentRepository incidents =
                new IncidentRepository();

        PosteRepository postes =
                new PosteRepository();

        LocalRepository locaux =
                new LocalRepository();

        incidentService = new IncidentService(
                incidents, postes);

        LocalService localService =
                new LocalService(locaux);

        IncidentSuiviService suivi =
                new IncidentSuiviService(
                        incidentService,
                        incidents,
                        localService,
                        postes
                );

        mvc = MockMvcBuilders.standaloneSetup(
                new IncidentSuiviController(suivi))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void historique_initial() throws Exception {

        mvc.perform(get(HISTORIQUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nouveauStatut")
                        .value("OUVERT"));
    }

    @Test
    void historique_changementStatut() throws Exception {

        incidentService.changerStatut(
                1L, Statut.EN_COURS);

        mvc.perform(get(HISTORIQUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].ancienStatut")
                        .value("OUVERT"))
                .andExpect(jsonPath("$[1].nouveauStatut")
                        .value("EN_COURS"));
    }

    @Test
    void historique_assignation() throws Exception {

        incidentService.assignerTechnicien(1L, "Alice");

        mvc.perform(get(HISTORIQUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].nouveauStatut")
                        .value("ASSIGNE"));
    }

    @Test
    void historique_statutIdentique() throws Exception {

        incidentService.changerStatut(
                1L, Statut.OUVERT);

        mvc.perform(get(HISTORIQUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void historique_incidentInexistant() throws Exception {

        mvc.perform(get("/api/incidents/999/historique"))
                .andExpect(status().isNotFound());
    }

    @Test
    void commentaires_initialementVides() throws Exception {

        mvc.perform(get(COMMENTAIRES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void commentaires_ajoutEtConsultation() throws Exception {

        mvc.perform(post(COMMENTAIRES)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "auteur": "Alice",
                                    "contenu": "Incident en traitement"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.auteur").value("Alice"));

        mvc.perform(get(COMMENTAIRES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].contenu")
                        .value("Incident en traitement"));
    }

    @Test
    void commentaires_contenuVide() throws Exception {

        mvc.perform(post(COMMENTAIRES)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "auteur": "Alice",
                                    "contenu": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void commentaires_auteurAbsent() throws Exception {

        mvc.perform(post(COMMENTAIRES)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "contenu": "Test"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void statistiques_localExistant() throws Exception {

        mvc.perform(get("/api/locaux/1/statistiques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.localId").value(1))
                .andExpect(jsonPath("$.nomLocal").value("S-021"))
                .andExpect(jsonPath("$.totalIncidents").value(2))
                .andExpect(jsonPath("$.incidentsOuverts").value(2))
                .andExpect(jsonPath("$.incidentsPrioriteHaute").value(1));
    }

    @Test
    void statistiques_apresChangementStatut() throws Exception {

        incidentService.changerStatut(
                1L, Statut.EN_COURS);

        mvc.perform(get("/api/locaux/1/statistiques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incidentsEnCours").value(1))
                .andExpect(jsonPath("$.incidentsOuverts").value(1));
    }

    @Test
    void statistiques_localInexistant() throws Exception {

        mvc.perform(get("/api/locaux/999/statistiques"))
                .andExpect(status().isNotFound());
    }
}