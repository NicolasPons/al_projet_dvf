//By Léo Piton M1 AL
package fr.esgi.dvf.application.service;

import fr.esgi.dvf.application.port.in.DemanderPdfUseCase;
import fr.esgi.dvf.application.port.in.RechercherBiensUseCase;
import fr.esgi.dvf.application.port.out.*;
import fr.esgi.dvf.domain.*;
import java.util.*;

public class DemanderPdfService implements DemanderPdfUseCase {

    private final DemandePdfRepositoryPort demandes;
    private final FileAttentePort fileAttente;
    private final GenerateurPdfPort generateur;
    private final StockagePdfPort stockage;
    private final RechercherBiensUseCase recherche;
    private static final System.Logger LOG = System.getLogger(DemanderPdfService.class.getName());

    public DemanderPdfService(DemandePdfRepositoryPort demandes, FileAttentePort fileAttente,
                              GenerateurPdfPort generateur, StockagePdfPort stockage,
                              RechercherBiensUseCase recherche) {
        this.demandes = demandes;
        this.fileAttente = fileAttente;
        this.generateur = generateur;
        this.stockage = stockage;
        this.recherche = recherche;
    }

    private void valider(double latitude, double longitude, int rayon) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("La latitude doit être comprise entre -90 et 90");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("La longitude doit être comprise entre -180 et 180");
        }
        if (rayon <= 0) {
            throw new IllegalArgumentException("Le rayon doit être strictement positif");
        }
    }

    @Override
    public DemandePdf demander(double latitude, double longitude, int rayon) {

        
        valider(latitude, longitude, rayon);

        DemandePdf demande = new DemandePdf(latitude, longitude, rayon);
        demandes.enregistrer(demande);

        UUID id = demande.getId();
        fileAttente.ajouter(() -> traiter(id));

        return demande;
    }

    @Override
    public Optional<DemandePdf> consulter(UUID id) {
        return demandes.trouver(id);
    }

    @Override
    public byte[] telecharger(UUID id) {

        DemandePdf demande = demandes.trouver(id).orElseThrow(() -> new NoSuchElementException("Demande introuvable : " + id));

        if (demande.getStatut() != StatutDemande.TERMINEE) {
            throw new IllegalStateException("Le PDF n'est pas encore disponible, voici le statut actuel : " + demande.getStatut());
        }
        return stockage.lire(demande.getNomFichier());
    }

    private void traiter(UUID id) {
         DemandePdf demande = demandes.trouver(id).orElse(null);
        if (demande == null) {
            LOG.log(System.Logger.Level.WARNING, "Demande {0} introuvable au moment du traitement", id);
            return;
        }
        demande.demarrer();
        demandes.enregistrer(demande);
        try {
            List<Bien> biens = recherche.rechercher(demande.getLatitude(), demande.getLongitude(), demande.getRayon());
            byte[] pdf = generateur.generer(demande, biens);
            String nomFichier = "dvf-" + id + ".pdf";
            stockage.enregistrer(nomFichier, pdf);
            demande.terminer(nomFichier);
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "Échec de la génération du PDF " + id, e);
            demande.echouer();
        }

        demandes.enregistrer(demande);
    }

}