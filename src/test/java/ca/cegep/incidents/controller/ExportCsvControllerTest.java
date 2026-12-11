package ca.cegep.incidents.controller;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import ca.cegep.incidents.service.ExportCsvService;
import ca.cegep.incidents.service.FiltrageIncidentService;
import ca.cegep.incidents.service.IncidentService;

class ExportCsvControllerTest {

    private MockMvc mvc;

    @BeforeEach
    void preparer() {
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

        IncidentService incidents = new IncidentService(
                repository, posteRepository);

        mvc = MockMvcBuilders.standaloneSetup(
                new ExportCsvController(
                        new FiltrageIncidentService(
                                incidents, posteRepository),
                        new ExportCsvService()
                )
        )
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void exportComplet_retourneUnFichierCsv() throws Exception {

        var reponse = mvc.perform(get("/api/incidents/export"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"incidents.csv\""
                ))
                .andReturn().getResponse();

        String csv = reponse.getContentAsString(StandardCharsets.UTF_8);

        assertTrue(csv.startsWith("\uFEFFid;"));
        assertTrue(csv.contains("Écran noir"));
        assertTrue(csv.contains("Souris"));
    }

    @Test
    void exportFiltre_retourneSeulementLesIncidentsCorrespondants()
            throws Exception {

        String csv = mvc.perform(get("/api/incidents/export")
                        .param("localId", "1")
                        .param("priorite", "HAUTE")
                        .param("statut", "OUVERT")
                        .param("dateDebut", "2026-12-07")
                        .param("dateFin", "2026-12-07")
                        .param("recherche", "ecran"))
                .andExpect(status().isOk())
                .andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        assertTrue(csv.contains("Écran noir"));
        assertFalse(csv.contains("Souris"));
    }

    @Test
    void aucunResultat_retourneEnteteSeule() throws Exception {

        String csv = mvc.perform(get("/api/incidents/export")
                        .param("statut", "FERME"))
                .andExpect(status().isOk())
                .andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        assertEquals(1, csv.lines().count());
    }

    @Test
    void periodeInvalide_retourne400() throws Exception {

        mvc.perform(get("/api/incidents/export")
                        .param("dateDebut", "2026-12-10")
                        .param("dateFin", "2026-12-01"))
                .andExpect(status().isBadRequest());
    }
}