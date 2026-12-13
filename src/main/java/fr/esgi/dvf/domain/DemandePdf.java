package fr.esgi.dvf.domain;

import java.util.UUID;

/**
 * Demande de génération d'un PDF listant les biens vendus dans une zone.
 */
public class DemandePdf {

    private final UUID id;
    private final double latitude;
    private final double longitude;
    private final int rayon;
    private StatutDemande statut;
    private String nomFichier;

    public DemandePdf(double latitude, double longitude, int rayon) {
        this.id = UUID.randomUUID();
        this.latitude = latitude;
        this.longitude = longitude;
        this.rayon = rayon;
        this.statut = StatutDemande.EN_ATTENTE;
    }

    public void demarrer() {
        statut = StatutDemande.EN_COURS;
    }

    public void terminer(String nomFichierGenere) {
        nomFichier = nomFichierGenere;
        statut = StatutDemande.TERMINEE;
    }

    public void echouer() {
        statut = StatutDemande.ERREUR;
    }

    public UUID getId() {
        return id;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public int getRayon() {
        return rayon;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public String getNomFichier() {
        return nomFichier;
    }
}
