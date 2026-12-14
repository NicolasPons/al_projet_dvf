//By Léo Piton M1 AL
package fr.esgi.dvf.config;

import fr.esgi.dvf.application.port.in.DemanderPdfUseCase;
import fr.esgi.dvf.application.port.in.RechercherBiensUseCase;
import fr.esgi.dvf.application.port.out.DemandePdfRepositoryPort;
import fr.esgi.dvf.application.port.out.FileAttentePort;
import fr.esgi.dvf.application.port.out.GenerateurPdfPort;
import fr.esgi.dvf.application.port.out.StockagePdfPort;
import fr.esgi.dvf.application.service.DemanderPdfService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    DemanderPdfUseCase demanderPdfUseCase(DemandePdfRepositoryPort demandes,
                                          FileAttentePort fileAttente,
                                          GenerateurPdfPort generateur,
                                          StockagePdfPort stockage,
                                          RechercherBiensUseCase recherche) {
        return new DemanderPdfService(demandes, fileAttente, generateur, stockage, recherche);
    }
}