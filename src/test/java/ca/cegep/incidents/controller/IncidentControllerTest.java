package ca.cegep.incidents.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import ca.cegep.incidents.service.IncidentService;
import ca.cegep.incidents.service.FiltrageIncidentService;

class IncidentControllerTest {

    private MockMvc mvc;

    private static final String BASE = "/api/incidents";

    private static final String CORPS = """
            {
                "description": "Test écran",
                "priorite": "HAUTE",
                "posteId": 1
            }
            """;

    @BeforeEach
    void preparer() {

        PosteRepository postes = new PosteRepository();

        IncidentService service = new IncidentService(
                new IncidentRepository(),
                postes
        );

        mvc = MockMvcBuilders.standaloneSetup(
                new IncidentController(
                        service,
                        new FiltrageIncidentService(service, postes)
                )
        )
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void trouver() throws Exception {

        mvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("OUVERT"));
    }

    @Test
    void introuvable() throws Exception {

        mvc.perform(get(BASE + "/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creer() throws Exception {

        mvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("OUVERT"));
    }

    @Test
    void modifier() throws Exception {

        mvc.perform(put(BASE + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description")
                        .value("Test écran"));
    }

    @Test
    void statut() throws Exception {

        mvc.perform(patch(BASE + "/1/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"FERME\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("FERME"));

        mvc.perform(patch(BASE + "/1/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"OUVERT\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void statutInvalide() throws Exception {

        mvc.perform(patch(BASE + "/1/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"INCONNU\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void assigner() throws Exception {

        mvc.perform(patch(BASE + "/1/assigner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"technicien\":\"Alice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ASSIGNE"));
    }

    @Test
    void supprimer() throws Exception {

        mvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        mvc.perform(get(BASE + "/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delai() throws Exception {

        mvc.perform(get(BASE + "/1/delai-cible")
                        .param("heuresEcoulees", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.delaiCibleHeures").value(4));
    }

    @Test
    void posteAbsent() throws Exception {

        mvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "description": "Test",
                                    "priorite": "HAUTE"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}