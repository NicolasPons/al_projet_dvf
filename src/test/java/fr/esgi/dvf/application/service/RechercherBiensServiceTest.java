package fr.esgi.dvf.application.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class RechercherBiensServiceTest {

    private final FauxBienRepository repository = new FauxBienRepository();
    private final RechercherBiensService service = new RechercherBiensService(repository);

    @Test
    void rechercher_rayonDe111Kilometres_chercheDansUnCarreDeUnDegreAutourDuPoint() {
        service.rechercher(45.0, 4.0, 111_000);

        assertThat(repository.derniereZone).containsExactly(new double[]{44.0, 46.0, 3.0, 5.0}, within(1e-9));
    }

    @Test
    void rechercher_rayonDe500Metres_chercheDansUnPetitCarreCentreSurLePoint() {
        service.rechercher(45.74386, 4.87309, 500);

        double ecartAttendu = 500 / 111_000.0;
        assertThat(repository.derniereZone).containsExactly(new double[]{
                45.74386 - ecartAttendu, 45.74386 + ecartAttendu,
                4.87309 - ecartAttendu, 4.87309 + ecartAttendu}, within(1e-9));
    }
}
