package fr.esgi.dvf.application.port.in;

import fr.esgi.dvf.domain.Bien;

import java.util.List;

public interface RechercherBiensUseCase {

    /**
     * Recherche les biens situés autour d'un point.
     *
     * @param rayon distance en mètres autour du point
     */
    List<Bien> rechercher(double latitude, double longitude, int rayon);
}
