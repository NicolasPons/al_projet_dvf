package fr.esgi.dvf.application.service;

import fr.esgi.dvf.application.port.out.BienRepositoryPort;
import fr.esgi.dvf.domain.Bien;

import java.util.ArrayList;
import java.util.List;

/**
 * Faux adaptateur : grâce au port, les services se testent sans base de données.
 */
class FauxBienRepository implements BienRepositoryPort {

    final List<Bien> biensEnregistres = new ArrayList<>();
    double[] derniereZone;

    @Override
    public void enregistrer(List<Bien> biens) {
        biensEnregistres.addAll(biens);
    }

    @Override
    public List<Bien> chercherDansZone(double latitudeMin, double latitudeMax,
                                       double longitudeMin, double longitudeMax) {
        derniereZone = new double[]{latitudeMin, latitudeMax, longitudeMin, longitudeMax};
        return List.of();
    }
}
