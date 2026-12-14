package fr.esgi.dvf.adapter.out.file;

import fr.esgi.dvf.application.port.out.FileAttentePort;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * File d'attente commune à tous les utilisateurs.
 * Un seul thread consomme les tâches : un seul PDF est généré à la fois, dans l'ordre d'arrivée.
 */
@Component
public class FileAttenteMemoire implements FileAttentePort {

    private static final Logger log = LoggerFactory.getLogger(FileAttenteMemoire.class);

    private final ExecutorService executeur =
            Executors.newSingleThreadExecutor(r -> new Thread(r, "file-pdf"));

    @Override
    public void ajouter(Runnable tache) {
        executeur.execute(() -> {
            try {
                tache.run();
            } catch (Exception e) {
                log.error("Tâche de la file en échec", e);   // filet de sécurité
            }
        });
    }

    @PreDestroy
    public void arreter() {
        executeur.shutdown();
    }
}