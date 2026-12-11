package ca.cegep.incidents.service;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;

class FiltrageIncidentServiceTest {

    private final IncidentRepository repository =
            new IncidentRepository();

    private final PosteRepository posteRepository =
            new PosteRepository();

    private final FiltrageIncidentService service =
            new FiltrageIncidentService(
                    new IncidentService(repository, posteRepository),
                    posteRepository
            );

    private final LocalDate jour7 = LocalDate.of(2026, 12, 7);
    private final LocalDate jour9 = LocalDate.of(2026, 12, 9);

    @BeforeEach
    void preparerDonnees() {

        repository.findAll().forEach(
                i -> repository.deleteById(i.getId()));

        repository.save(new Incident(
                11L, "Écran noir",
                Priorite.HAUTE, Statut.OUVERT, 3L,
                jour7.atTime(0, 0), null));

        repository.save(new Incident(
                12L, "Souris défectueuse",
                Priorite.BASSE, Statut.RESOLU, 1L,
                jour9.atTime(23, 59, 59), null));

        repository.save(new Incident(
                13L, "Écran intermittent",
                Priorite.HAUTE, Statut.EN_COURS, 4L,
                jour9.plusDays(1).atStartOfDay(), null));
    }

    private List<Long> ids(
            Long localId,
            String priorite,
            String statut,
            LocalDate debut,
            LocalDate fin,
            String recherche) {

        return service.lister(
                localId, priorite, statut,
                debut, fin, recherche)
                .stream()
                .map(Incident::getId)
                .toList();
    }

    @Test
    void sansFiltre_conserveTousLesIncidents() {

        assertEquals(List.of(11L, 12L, 13L),
                ids(null, null, null, null, null, null));
    }

    @Test
    void local_filtreSelonLesPostesDuLocal() {

        assertEquals(List.of(11L, 12L),
                ids(1L, null, null, null, null, null));

        assertEquals(List.of(13L),
                ids(2L, null, null, null, null, null));

        assertTrue(
                ids(999L, null, null, null, null, null).isEmpty());
    }

    @Test
    void priorite_et_statut() {

        assertEquals(List.of(11L, 13L),
                ids(null, "HAUTE", null, null, null, null));

        assertEquals(List.of(12L),
                ids(null, null, "RESOLU", null, null, null));

        assertTrue(
                ids(null, "BASSE", "OUVERT",
                        null, null, null).isEmpty());
    }

    @Test
    void dates_inclusives_et_bornesFacultatives() {

        assertEquals(List.of(11L, 12L),
                ids(null, null, null, jour7, jour9, null));

        assertEquals(List.of(12L, 13L),
                ids(null, null, null, jour9, null, null));

        assertEquals(List.of(11L),
                ids(null, null, null, null, jour7, null));

        assertEquals(List.of(12L),
                ids(null, null, null, jour9, jour9, null));
    }

    @Test
    void recherche_ignoreAccentsCasseEtEspaces() {

        assertEquals(List.of(11L, 13L),
                ids(null, null, null, null, null, "  ECRAN  "));

        assertEquals(List.of(12L),
                ids(null, null, null, null, null, "défectueuse"));

        assertEquals(3,
                ids(null, null, null, null, null, "   ").size());

        assertTrue(
                ids(null, null, null,
                        null, null, "imprimante").isEmpty());
    }

    @Test
    void filtresCombinables_et_stockageInchange() {

        assertEquals(List.of(11L),
                ids(1L, "HAUTE", "OUVERT",
                        jour7, jour9, "ecran"));

        assertEquals(3, repository.findAll().size());
    }

    @Test
    void datesInversees_sontRefusees() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ids(null, null, null,
                        jour9, jour7, null));
    }

    @Test
    void valeursInvalides_sontRefusees() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ids(0L, null, null,
                        null, null, null));

        assertThrows(
                IllegalArgumentException.class,
                () -> ids(null, "URGENTE", null,
                        null, null, null));

        assertThrows(
                IllegalArgumentException.class,
                () -> ids(null, null, "INCONNU",
                        null, null, null));
    }

    @Test
    void dateAbsente_neCorrespondPasAUnePeriode() {

        repository.save(new Incident(
                14L,
                "Sans date",
                Priorite.BASSE,
                Statut.OUVERT,
                1L,
                null,
                null
        ));

        assertEquals(List.of(11L, 12L),
                ids(null, null, null, jour7, jour9, null));

        assertEquals(4,
                ids(null, null, null,
                        null, null, null).size());
    }
}