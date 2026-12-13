package fr.esgi.dvf.application.port.out;

import fr.esgi.dvf.domain.Bien;

import java.util.List;

public interface BienRepositoryPort {

    /**
     * Enregistre les biens avec leur mutation et leur commune
     * (une mutation ou une commune déjà présente n'est pas dupliquée).
     */
    void enregistrer(List<Bien> biens);

    List<Bien> chercherDansZone(double latitudeMin, double latitudeMax,
                                double longitudeMin, double longitudeMax);
}
