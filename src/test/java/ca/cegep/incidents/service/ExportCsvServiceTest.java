package ca.cegep.incidents.service;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;

class ExportCsvServiceTest {

    private final ExportCsvService service =
            new ExportCsvService();

    private static final String ENTETE =
            "\uFEFFid;description;priorite;statut;posteId;dateSignalement;technicienAssigne\r\n";

    private Incident incident(String description, String technicien) {

        return new Incident(
                1L,
                description,
                Priorite.HAUTE,
                Statut.OUVERT,
                3L,
                LocalDateTime.of(2026, 12, 7, 14, 0),
                technicien
        );
    }

    @Test
    void listeVide_retourneEntete() {

        assertEquals(ENTETE, service.exporter(List.of()));
    }

    @Test
    void incident_retourneToutesLesColonnesEtLesAccents() {

        assertEquals(
                ENTETE
                        + "\"1\";\"Écran noir\";\"HAUTE\";\"OUVERT\";\"3\";\"2026-12-07T14:00\";\"Alice\"\r\n",
                service.exporter(
                        List.of(incident("Écran noir", "Alice")))
        );
    }

    @Test
    void caracteresSpeciaux_sontEchappes() {

        String csv = service.exporter(
                List.of(incident(
                        "Écran; \"noir\"\nDeuxième ligne", null))
        );

        assertTrue(
                csv.contains("\"Écran; \"\"noir\"\"\nDeuxième ligne\""));

        assertTrue(csv.endsWith(";\"\"\r\n"));
    }

    @Test
    void formulesSontNeutralisees() {

        for (String texte : List.of(
                "=1+1",
                " +1",
                "-1",
                "@SUM(A1)",
                "\tTexte",
                "\rTexte",
                "\nTexte"
        )) {

            assertTrue(
                    service.exporter(
                            List.of(incident(texte, null)))
                            .contains("\"'" + texte + "\"")
            );
        }
    }

    @Test
    void plusieursIncidents_sontTousExportes() {

        String csv = service.exporter(
                List.of(
                        incident("Premier", null),
                        incident("Second", null)
                )
        );

        assertEquals(3, csv.lines().count());
        assertTrue(csv.contains("Premier"));
        assertTrue(csv.contains("Second"));
    }
}