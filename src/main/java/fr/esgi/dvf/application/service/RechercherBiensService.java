package fr.esgi.dvf.application.service;

import fr.esgi.dvf.application.port.in.RechercherBiensUseCase;
import fr.esgi.dvf.application.port.out.BienRepositoryPort;
import fr.esgi.dvf.domain.Bien;

import java.util.List;

/**
 * Recherche dans un carré centré sur le point, de côté 2 × rayon.
 * Approximation volontaire : on considère qu'un degré vaut environ 111 km,
 * en latitude comme en longitude.
 */
public class RechercherBiensService implements RechercherBiensUseCase {

    private static final double METRES_PAR_DEGRE = 111_000;

    private final BienRepositoryPort repository;

    public RechercherBiensService(BienRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public List<Bien> rechercher(double latitude, double longitude, int rayon) {
        double ecart = rayon / METRES_PAR_DEGRE;

        return repository.chercherDansZone(
                latitude - ecart, latitude + ecart,
                longitude - ecart, longitude + ecart);
    }
}
