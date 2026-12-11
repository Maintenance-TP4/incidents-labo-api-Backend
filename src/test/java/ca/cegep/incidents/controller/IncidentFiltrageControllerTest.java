package ca.cegep.incidents.controller;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import ca.cegep.incidents.service.FiltrageIncidentService;
import ca.cegep.incidents.service.IncidentService;

class IncidentFiltrageControllerTest {

    private MockMvc mvc;

    @BeforeEach
    void preparerControleur() {

        IncidentRepository repository = new IncidentRepository();

        repository.findAll().forEach(
                i -> repository.deleteById(i.getId()));

        repository.save(new Incident(
                11L,
                "Écran noir",
                Priorite.HAUTE,
                Statut.OUVERT,
                3L,
                LocalDateTime.of(2026, 12, 7, 14, 0),
                null
        ));

        repository.save(new Incident(
                12L,
                "Souris",
                Priorite.BASSE,
                Statut.RESOLU,
                4L,
                LocalDateTime.of(2026, 12, 9, 23, 59),
                null
        ));

        PosteRepository posteRepository = new PosteRepository();

        IncidentService service = new IncidentService(
                repository, posteRepository);

        mvc = MockMvcBuilders.standaloneSetup(
                new IncidentController(
                        service,
                        new FiltrageIncidentService(
                                service, posteRepository)
                )
        )
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void sansParametre_retourneTousLesIncidents() throws Exception {

        mvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void parametresCombines_retournentLeBonIncident() throws Exception {

        mvc.perform(get("/api/incidents")
                        .param("localId", "1")
                        .param("priorite", "HAUTE")
                        .param("statut", "OUVERT")
                        .param("dateDebut", "2026-12-07")
                        .param("dateFin", "2026-12-07")
                        .param("recherche", "ECRAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(11));
    }

    @Test
    void aucunResultat_retourneTableauVide() throws Exception {

        mvc.perform(get("/api/incidents")
                        .param("statut", "FERME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void periodeInvalide_retourne400() throws Exception {

        mvc.perform(get("/api/incidents")
                        .param("dateDebut", "2026-12-10")
                        .param("dateFin", "2026-12-07"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dateMalFormee_retourne400() throws Exception {

        mvc.perform(get("/api/incidents")
                        .param("dateDebut", "pas-une-date"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void prioriteInvalide_retourne400() throws Exception {

        mvc.perform(get("/api/incidents")
                        .param("priorite", "URGENTE"))
                .andExpect(status().isBadRequest());
    }
}