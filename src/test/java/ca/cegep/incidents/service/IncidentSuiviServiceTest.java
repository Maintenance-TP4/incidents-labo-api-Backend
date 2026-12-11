package ca.cegep.incidents.service;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ca.cegep.incidents.model.HistoriqueStatut;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Local;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

class IncidentSuiviServiceTest {

    private IncidentService incidentService;
    private IncidentSuiviService service;

    private static final LocalDateTime DEBUT =
            LocalDateTime.of(2026, 12, 1, 10, 0);

    @BeforeEach
    void preparer() {

        incidentService = mock(IncidentService.class);

        IncidentRepository incidentRepository =
                mock(IncidentRepository.class);

        LocalService localService =
                mock(LocalService.class);

        PosteRepository posteRepository =
                mock(PosteRepository.class);

        Local local = mock(Local.class);
        when(local.getId()).thenReturn(1L);
        when(local.getNom()).thenReturn("S-021");

        Poste poste1 = mock(Poste.class);
        when(poste1.getId()).thenReturn(10L);

        Poste poste2 = mock(Poste.class);
        when(poste2.getId()).thenReturn(20L);

        when(localService.trouver(1L))
                .thenReturn(local);

        when(posteRepository.findByLocalId(1L))
                .thenReturn(List.of(poste1, poste2));

        service = new IncidentSuiviService(
                incidentService,
                incidentRepository,
                localService,
                posteRepository);
    }

    private Incident incident(
            Long posteId,
            HistoriqueStatut... historique) {

        Incident incident = mock(Incident.class);

        when(incident.getPosteId()).thenReturn(posteId);
        when(incident.getDateSignalement()).thenReturn(DEBUT);
        when(incident.getHistorique())
                .thenReturn(List.of(historique));

        return incident;
    }

    private HistoriqueStatut resolution(int heures) {

        return new HistoriqueStatut(
                Statut.EN_COURS,
                Statut.RESOLU,
                DEBUT.plusHours(heures));
    }

    @Test
    void calculeTempsMoyenResolution() {

        List<Incident> incidents = List.of(
                incident(10L, resolution(2)),
                incident(20L, resolution(4)),
                incident(10L),
                incident(99L, resolution(100))
        );

        when(incidentService.lister()).thenReturn(incidents);

        var resultat = service.statistiques(1L);

        assertEquals(3.0,
                resultat.tempsMoyenResolutionHeures(),
                0.0001);
    }

    @Test
    void conservePremiereResolution() {

        HistoriqueStatut fermeture = new HistoriqueStatut(
                Statut.RESOLU,
                Statut.FERME,
                DEBUT.plusHours(5));

        List<Incident> incidents = List.of(
                incident(10L, resolution(2), fermeture)
        );

        when(incidentService.lister()).thenReturn(incidents);

        assertEquals(2.0,
                service.statistiques(1L)
                        .tempsMoyenResolutionHeures(),
                0.0001);
    }

    @Test
    void retourneNullSansResolutionValide() {

        List<Incident> incidents = List.of(
                incident(10L),
                incident(20L, resolution(-2))
        );

        when(incidentService.lister()).thenReturn(incidents);

        assertNull(service.statistiques(1L)
                .tempsMoyenResolutionHeures());
    }

    @Test
    void trouvePostePlusSignale() {

        List<Incident> incidents = List.of(
                incident(10L),
                incident(10L),
                incident(20L),
                incident(99L),
                incident(99L),
                incident(99L)
        );

        when(incidentService.lister()).thenReturn(incidents);

        assertEquals(Long.valueOf(10L),
                service.statistiques(1L)
                        .postePlusSignaleId());
    }

    @Test
    void choisitPlusPetitIdentifiantEnCasEgalite() {

        List<Incident> incidents = List.of(
                incident(20L),
                incident(10L)
        );

        when(incidentService.lister()).thenReturn(incidents);

        assertEquals(Long.valueOf(10L),
                service.statistiques(1L)
                        .postePlusSignaleId());
    }

    @Test
    void retourneNullPourLocalSansIncident() {

        when(incidentService.lister()).thenReturn(List.of());

        var resultat = service.statistiques(1L);

        assertNull(resultat.tempsMoyenResolutionHeures());
        assertNull(resultat.postePlusSignaleId());
        assertEquals(0L, resultat.totalIncidents());
    }
}
