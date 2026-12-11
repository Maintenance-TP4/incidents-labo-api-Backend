package ca.cegep.incidents.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

/**
 * Tests unitaires de la logique métier des incidents.
 */
@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;

    @Mock
    private PosteRepository posteRepository;

    private IncidentService service;

    @BeforeEach
    void setUp() {

        service = new IncidentService(
                repository, posteRepository);
    }

    /** Crée un incident pour les tests. */
    private Incident creerIncident(Statut statut) {

        return new Incident(
                1L,
                "Écran défectueux",
                Priorite.HAUTE,
                statut,
                1L,
                null,
                null
        );
    }

    /** Simule la présence d'un incident dans le repository. */
    private Incident simulerIncident(Statut statut) {

        Incident incident = creerIncident(statut);

        when(repository.findById(1L))
                .thenReturn(Optional.of(incident));

        return incident;
    }

    /** Simule la présence d'un poste informatique. */
    private void simulerPoste(Long id) {

        Poste poste = new Poste(
                id,
                "Poste " + id,
                "FONCTIONNEL",
                1L
        );

        when(posteRepository.findById(id))
                .thenReturn(Optional.of(poste));
    }

    /** Simule la sauvegarde d'un incident. */
    private void simulerSauvegarde() {

        when(repository.save(any(Incident.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));
    }

    // ========================================
    // TESTS DU CALCUL DES DÉLAIS
    // ========================================

    @Test
    void calculerDelaiCibleHeures_prioriteHaute_estPlafonneA4Heures() {

        int resultat = service.calculerDelaiCibleHeures(
                Priorite.HAUTE, 10);

        assertEquals(4, resultat);
        assertTrue(resultat <= 4);
    }

    @Test
    void calculerDelaiCibleHeures_prioriteMoyenne_estPlafonneA24Heures() {

        int resultat = service.calculerDelaiCibleHeures(
                Priorite.MOYENNE, 30);

        assertEquals(24, resultat);
    }

    @Test
    void calculerDelaiCibleHeures_prioriteBasse_estPlafonneA72Heures() {

        int resultat = service.calculerDelaiCibleHeures(
                Priorite.BASSE, 200);

        assertEquals(72, resultat);
    }

    @Test
    void calculerDelaiCibleHeures_heuresNegatives_retourneZero() {

        int resultat = service.calculerDelaiCibleHeures(
                Priorite.HAUTE, -5);

        assertEquals(0, resultat);
    }

    @Test
    void calculerDelaiCibleHeures_zeroHeure_retourneZero() {

        int resultat = service.calculerDelaiCibleHeures(
                Priorite.MOYENNE, 0);

        assertEquals(0, resultat);
    }

    @Test
    void calculerDelaiCibleHeures_prioriteNull_lanceException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculerDelaiCibleHeures(null, 10)
        );
    }

    @Test
    void delaiHaute_neDebordePas() {

        assertEquals(
                4,
                service.calculerDelaiCibleHeures(
                        Priorite.HAUTE, Integer.MAX_VALUE)
        );
    }

    // ========================================
    // TESTS DE CRÉATION
    // ========================================

    @Test
    void creer_incidentValide_estSauvegardeParLeRepository() {

        // Arrange
        simulerPoste(1L);
        simulerSauvegarde();

        // Act
        Incident resultat = service.creer(
                "Écran défectueux",
                Priorite.HAUTE,
                1L,
                null
        );

        // Assert
        assertNotNull(resultat);
        assertEquals("Écran défectueux", resultat.getDescription());
        assertEquals(Priorite.HAUTE, resultat.getPriorite());
        assertEquals(Statut.OUVERT, resultat.getStatut());
        assertEquals(1L, resultat.getPosteId());

        verify(posteRepository).findById(1L);
        verify(repository).save(any(Incident.class));
    }

    @Test
    void creer_posteInexistant_lanceException() {

        when(posteRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RessourceIntrouvableException.class,
                () -> service.creer(
                        "Écran défectueux",
                        Priorite.HAUTE,
                        999L,
                        null
                )
        );

        verify(repository, never())
                .save(any(Incident.class));
    }

    // ========================================
    // TESTS DE MODIFICATION
    // ========================================

    @Test
    void modifier_posteInexistant_lanceException() {

        simulerIncident(Statut.OUVERT);

        when(posteRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RessourceIntrouvableException.class,
                () -> service.modifier(
                        1L,
                        "Nouvelle description",
                        Priorite.MOYENNE,
                        999L,
                        null
                )
        );

        verify(repository, never())
                .save(any(Incident.class));
    }

    @Test
    void modifier_incidentValide_estSauvegarde() {

        Incident incident = simulerIncident(Statut.OUVERT);

        simulerPoste(2L);
        simulerSauvegarde();

        Incident resultat = service.modifier(
                1L,
                "Nouvelle description",
                Priorite.MOYENNE,
                2L,
                "Alice"
        );

        assertEquals(
                "Nouvelle description",
                resultat.getDescription());

        assertEquals(
                Priorite.MOYENNE,
                resultat.getPriorite());

        assertEquals(2L, resultat.getPosteId());
        assertEquals("Alice", resultat.getTechnicienAssigne());

        verify(repository).save(incident);
    }

    @Test
    void modifier_descriptionVide_lanceException() {

        simulerIncident(Statut.OUVERT);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.modifier(
                        1L,
                        "",
                        Priorite.MOYENNE,
                        2L,
                        null
                )
        );

        verify(repository, never())
                .save(any(Incident.class));
    }

    // ========================================
    // TESTS DE SUPPRESSION
    // ========================================

    @Test
    void supprimer_incidentExistant_supprimeDuRepository() {

        simulerIncident(Statut.OUVERT);

        service.supprimer(1L);

        verify(repository).findById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void supprimer_incidentInexistant_lanceException() {

        when(repository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RessourceIntrouvableException.class,
                () -> service.supprimer(999L)
        );

        verify(repository, never()).deleteById(999L);
    }

    // ========================================
    // TESTS DE CHANGEMENT DE STATUT
    // ========================================

    @Test
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {

        simulerIncident(Statut.FERME);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.changerStatut(1L, Statut.OUVERT)
        );

        assertEquals(
                "Impossible de modifier le statut d'un incident fermé",
                exception.getMessage()
        );

        verify(repository, never())
                .save(any(Incident.class));
    }

    // ========================================
    // TESTS D'ASSIGNATION
    // ========================================

    @Test
    void assignerTechnicien_nomValide_assigneEtMetAJourStatut() {

        Incident incident = simulerIncident(Statut.OUVERT);

        simulerSauvegarde();

        Incident resultat = service.assignerTechnicien(
                1L, "  aLICE  ");

        assertEquals("Alice", resultat.getTechnicienAssigne());
        assertEquals(Statut.ASSIGNE, resultat.getStatut());

        verify(repository).save(incident);
    }

    @Test
    void assignerTechnicien_nomVide_lanceException() {

        simulerIncident(Statut.OUVERT);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignerTechnicien(1L, "")
        );

        verify(repository, never())
                .save(any(Incident.class));
    }

    @Test
    void assignerTechnicien_nomNull_lanceException() {

        simulerIncident(Statut.OUVERT);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignerTechnicien(1L, null)
        );

        verify(repository, never())
                .save(any(Incident.class));
    }

    @Test
    void assignerTechnicien_incidentEnCours_conserveStatut() {

        Incident incident = simulerIncident(Statut.EN_COURS);

        simulerSauvegarde();

        Incident resultat = service.assignerTechnicien(
                1L, "DUSLY");

        assertEquals("Dusly", resultat.getTechnicienAssigne());
        assertEquals(Statut.EN_COURS, resultat.getStatut());

        verify(repository).save(incident);
    }

    @Test
    void assignerTechnicien_incidentFerme_refuseAssignation() {

        Incident incident = simulerIncident(Statut.FERME);

        assertThrows(
                IllegalStateException.class,
                () -> service.assignerTechnicien(1L, "Alice")
        );

        assertEquals(Statut.FERME, incident.getStatut());

        verify(repository, never())
                .save(any(Incident.class));
    }
}