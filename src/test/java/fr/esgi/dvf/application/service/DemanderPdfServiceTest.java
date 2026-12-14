//By Léo Piton M1 AL
package fr.esgi.dvf.application.service;

import fr.esgi.dvf.adapter.out.demande.DemandePdfRepositoryMemoire;
import fr.esgi.dvf.application.port.in.RechercherBiensUseCase;
import fr.esgi.dvf.application.port.out.FileAttentePort;
import fr.esgi.dvf.application.port.out.GenerateurPdfPort;
import fr.esgi.dvf.application.port.out.StockagePdfPort;
import fr.esgi.dvf.domain.DemandePdf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.*;

import static fr.esgi.dvf.domain.StatutDemande.*;
import static org.assertj.core.api.Assertions.*;

class DemanderPdfServiceTest {

    private final DemandePdfRepositoryMemoire demandes = new DemandePdfRepositoryMemoire();
    private final StockageFactice stockage = new StockageFactice();

    private final List<Runnable> tachesEnAttente = new ArrayList<>();
    private final FileAttentePort fileManuelle = tachesEnAttente::add;
    private final FileAttentePort fileImmediate = Runnable::run;

    private final RechercherBiensUseCase rechercheVide = (lat, lng, rayon) -> List.of();
    private final GenerateurPdfPort generateurOk = (demande, biens) -> "PDF".getBytes();

    private DemanderPdfService service(FileAttentePort file, GenerateurPdfPort generateur) {
        return new DemanderPdfService(demandes, file, generateur, stockage, rechercheVide);
    }

    @Test
    void une_demande_valide_est_enregistree_et_mise_en_attente() {
        DemandePdf demande = service(fileManuelle, generateurOk).demander(45.74, 4.87, 500);

        assertThat(demande.getStatut()).isEqualTo(EN_ATTENTE);
        assertThat(tachesEnAttente).hasSize(1);
        assertThat(demandes.trouver(demande.getId())).isPresent();
    }

    @Test
    void une_demande_traitee_est_terminee_et_son_pdf_telechargeable() {
        DemanderPdfService service = service(fileImmediate, generateurOk);

        DemandePdf demande = service.demander(45.74, 4.87, 500);

        assertThat(demande.getStatut()).isEqualTo(TERMINEE);
        assertThat(service.telecharger(demande.getId())).isEqualTo("PDF".getBytes());
    }

    @Test
    void la_demande_ne_passe_en_terminee_qu_apres_le_passage_de_la_file() {
        DemandePdf demande = service(fileManuelle, generateurOk).demander(45.74, 4.87, 500);
        assertThat(demande.getStatut()).isEqualTo(EN_ATTENTE);

        tachesEnAttente.get(0).run();   // la file « tourne »

        assertThat(demande.getStatut()).isEqualTo(TERMINEE);
    }

    @Test
    void une_erreur_de_generation_passe_la_demande_en_erreur() {
        GenerateurPdfPort enPanne = (demande, biens) -> { throw new RuntimeException("boom"); };

        DemandePdf demande = service(fileImmediate, enPanne).demander(45.74, 4.87, 500);

        assertThat(demande.getStatut()).isEqualTo(ERREUR);
        assertThat(stockage.fichiers).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"91, 4.87, 500", "45.74, 181, 500", "45.74, 4.87, 0", "45.74, 4.87, -10"})
    void des_parametres_invalides_sont_refuses(double lat, double lng, int rayon) {
        assertThatThrownBy(() -> service(fileManuelle, generateurOk).demander(lat, lng, rayon))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(tachesEnAttente).isEmpty();
    }

    @Test
    void telecharger_avant_la_fin_est_refuse() {
        DemanderPdfService service = service(fileManuelle, generateurOk);
        DemandePdf demande = service.demander(45.74, 4.87, 500);

        assertThatThrownBy(() -> service.telecharger(demande.getId()))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void telecharger_une_demande_inconnue_est_refuse() {
        assertThatThrownBy(() -> service(fileImmediate, generateurOk).telecharger(UUID.randomUUID()))
                .isInstanceOf(NoSuchElementException.class);
    }

    static class StockageFactice implements StockagePdfPort {
        final Map<String, byte[]> fichiers = new HashMap<>();
        @Override public void enregistrer(String nom, byte[] contenu) { fichiers.put(nom, contenu); }
        @Override public byte[] lire(String nom) { return fichiers.get(nom); }
    }
}