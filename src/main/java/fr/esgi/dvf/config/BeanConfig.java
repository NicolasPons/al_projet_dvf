//By Léo Piton M1 AL
package fr.esgi.dvf.config;

import fr.esgi.dvf.application.port.in.DemanderPdfUseCase;
import fr.esgi.dvf.application.port.in.ImporterBiensUseCase;
import fr.esgi.dvf.application.port.in.RechercherBiensUseCase;
import fr.esgi.dvf.application.port.out.BienRepositoryPort;
import fr.esgi.dvf.application.port.out.DemandePdfRepositoryPort;
import fr.esgi.dvf.application.port.out.FileAttentePort;
import fr.esgi.dvf.application.port.out.GenerateurPdfPort;
import fr.esgi.dvf.application.port.out.SourceBiensPort;
import fr.esgi.dvf.application.port.out.StockagePdfPort;
import fr.esgi.dvf.application.service.DemanderPdfService;
import fr.esgi.dvf.application.service.ImporterBiensService;
import fr.esgi.dvf.application.service.RechercherBiensService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class BeanConfig {

    // Nico 
    @Bean
    public ImporterBiensUseCase importerBiensUseCase(SourceBiensPort source,
                                                     BienRepositoryPort repository,
                                                     @Value("${dvf.import.taille-lot}") int tailleLot) {
        return new ImporterBiensService(source, repository, tailleLot);
    }

    @Bean
    public RechercherBiensUseCase rechercherBiensUseCase(BienRepositoryPort repository) {
        return new RechercherBiensService(repository);
    }

    // Léo

    @Bean
    public DemanderPdfUseCase demanderPdfUseCase(DemandePdfRepositoryPort demandes,
                                                 FileAttentePort fileAttente,
                                                 GenerateurPdfPort generateur,
                                                 StockagePdfPort stockage,
                                                 RechercherBiensUseCase recherche) {
        return new DemanderPdfService(demandes, fileAttente, generateur, stockage, recherche);
    }
}
