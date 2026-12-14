package fr.esgi.dvf.adapter.in.scheduler;

import fr.esgi.dvf.application.port.in.ImporterBiensUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Déclenche l'import au démarrage, puis à intervalle régulier.
 */
@Component
@ConditionalOnProperty(name = "dvf.import.actif", havingValue = "true", matchIfMissing = true)
public class ImportScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ImportScheduler.class);

    private final ImporterBiensUseCase importerBiens;

    public ImportScheduler(ImporterBiensUseCase importerBiens) {
        this.importerBiens = importerBiens;
    }

    @Scheduled(initialDelay = 0, fixedDelayString = "${dvf.import.intervalle}")
    public void lancerImport() {
        LOGGER.info("Import d'un nouveau lot de biens...");
        long debut = System.currentTimeMillis();

        int nombreImportes = importerBiens.importerLotSuivant();

        LOGGER.info("{} biens importés en {} ms", nombreImportes, System.currentTimeMillis() - debut);
    }
}
