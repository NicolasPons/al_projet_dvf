package fr.esgi.dvf.application.service;

import fr.esgi.dvf.application.port.out.SourceBiensPort;
import fr.esgi.dvf.domain.Bien;
import fr.esgi.dvf.domain.Commune;
import fr.esgi.dvf.domain.Mutation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class ImporterBiensServiceTest {

    private static final int TAILLE_LOT = 2;

    private final FausseSource source = new FausseSource(5);
    private final FauxBienRepository repository = new FauxBienRepository();
    private final ImporterBiensService service = new ImporterBiensService(source, repository, TAILLE_LOT);

    @Test
    void importerLotSuivant_premierAppel_litDepuisLeDebutEtEnregistre() {
        int nombreImportes = service.importerLotSuivant();

        assertThat(nombreImportes).isEqualTo(2);
        assertThat(source.debutsLus).containsExactly(0);
        assertThat(repository.biensEnregistres).hasSize(2);
    }

    @Test
    void importerLotSuivant_appelsSuccessifs_avanceDeTailleLot() {
        service.importerLotSuivant();
        service.importerLotSuivant();
        service.importerLotSuivant();

        assertThat(source.debutsLus).containsExactly(0, 2, 4);
        assertThat(repository.biensEnregistres).hasSize(5);
    }

    @Test
    void importerLotSuivant_finDuFichierAtteinte_renvoieZero() {
        service.importerLotSuivant();
        service.importerLotSuivant();
        service.importerLotSuivant();

        int nombreImportes = service.importerLotSuivant();

        assertThat(nombreImportes).isZero();
        assertThat(repository.biensEnregistres).hasSize(5);
    }

    private static final class FausseSource implements SourceBiensPort {

        private final List<Bien> biens;
        private final List<Integer> debutsLus = new ArrayList<>();

        private FausseSource(int nombreDeBiens) {
            biens = IntStream.range(0, nombreDeBiens).mapToObj(FausseSource::bien).toList();
        }

        @Override
        public List<Bien> lire(int debut, int nombre) {
            debutsLus.add(debut);
            return biens.subList(Math.min(debut, biens.size()), Math.min(debut + nombre, biens.size()));
        }

        private static Bien bien(int numero) {
            Mutation mutation = new Mutation("M" + numero, LocalDate.of(2026, 1, 1), "Vente", 100_000.0);
            Commune commune = new Commune("69123", "Lyon", "69003", "69");
            return new Bien("P" + numero, "1", "RUE TEST", "Maison", 80, 4, 200, 0, 4.87, 45.74, mutation, commune);
        }
    }
}
