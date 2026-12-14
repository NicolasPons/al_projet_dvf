package fr.esgi.dvf.config;

import fr.esgi.dvf.application.port.in.ImporterBiensUseCase;
import fr.esgi.dvf.application.port.in.RechercherBiensUseCase;
import fr.esgi.dvf.application.port.out.BienRepositoryPort;
import fr.esgi.dvf.application.port.out.SourceBiensPort;
import fr.esgi.dvf.application.service.ImporterBiensService;
import fr.esgi.dvf.application.service.RechercherBiensService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Les services de l'application ne connaissent pas Spring : c'est ici qu'ils sont créés
 * et reliés aux adaptateurs qui implémentent leurs ports.
 */
@Configuration
@EnableScheduling
public class BeanConfig {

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
}
