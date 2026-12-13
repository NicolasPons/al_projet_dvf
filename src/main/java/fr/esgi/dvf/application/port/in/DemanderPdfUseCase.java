package fr.esgi.dvf.application.port.in;

import fr.esgi.dvf.domain.DemandePdf;

import java.util.Optional;
import java.util.UUID;

public interface DemanderPdfUseCase {

    /**
     * Enregistre la demande et la place dans la file d'attente.
     * Le PDF est généré plus tard : la demande renvoyée est EN_ATTENTE.
     */
    DemandePdf demander(double latitude, double longitude, int rayon);

    Optional<DemandePdf> consulter(UUID id);

    /**
     * @return le contenu du PDF d'une demande terminée
     */
    byte[] telecharger(UUID id);
}
