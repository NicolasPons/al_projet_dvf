package fr.esgi.dvf.adapter.out.csv;

import fr.esgi.dvf.domain.Bien;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ConvertisseurLigneDvfTest {

    private static final String LIGNE_APPARTEMENT =
            "2026-1,2026-01-08,000001,Vente,130000.00,27,,RUE DE GENEVE,0410,01800,01244,Meximieux,01,,,"
                    + "012440000G0135,,,10,,,,,,,,,,1,2,Appartement,41,2,,,,,,5.19438755,45.90438890965008";

    private static final String LIGNE_SANS_COORDONNEES =
            "2026-2,2026-01-09,000001,Vente,50000.00,,,LES CHAMPS,B001,01800,01244,Meximieux,01,,,"
                    + "012440000A0001,,,,,,,,,,,,,0,,,,,T,terres,,,1500,,";

    private final ConvertisseurLigneDvf convertisseur = new ConvertisseurLigneDvf();

    @Test
    void convertir_ligneComplete_renseigneBienMutationEtCommune() {
        Bien bien = convertisseur.convertir(LIGNE_APPARTEMENT).orElseThrow();

        assertThat(bien.typeLocal()).isEqualTo("Appartement");
        assertThat(bien.adresseNumero()).isEqualTo("27");
        assertThat(bien.adresseNomVoie()).isEqualTo("RUE DE GENEVE");
        assertThat(bien.surfaceReelleBati()).isEqualTo(41);
        assertThat(bien.nombrePieces()).isEqualTo(2);
        assertThat(bien.surfaceTerrain()).isNull();
        assertThat(bien.latitude()).isEqualTo(45.90438890965008);
        assertThat(bien.longitude()).isEqualTo(5.19438755);

        assertThat(bien.mutation().idMutation()).isEqualTo("2026-1");
        assertThat(bien.mutation().dateMutation()).isEqualTo(LocalDate.of(2026, 1, 8));
        assertThat(bien.mutation().valeurFonciere()).isEqualTo(130_000.0);

        assertThat(bien.commune().codeCommune()).isEqualTo("01244");
        assertThat(bien.commune().nomCommune()).isEqualTo("Meximieux");
        assertThat(bien.commune().codePostal()).isEqualTo("01800");
    }

    @Test
    void convertir_ligneSansCoordonnees_renvoieVide() {
        Optional<Bien> bien = convertisseur.convertir(LIGNE_SANS_COORDONNEES);

        assertThat(bien).isEmpty();
    }
}
