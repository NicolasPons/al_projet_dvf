package fr.esgi.dvf.application.port.out;

import fr.esgi.dvf.domain.DemandePdf;

import java.util.Optional;
import java.util.UUID;

public interface DemandePdfRepositoryPort {

    void enregistrer(DemandePdf demande);

    Optional<DemandePdf> trouver(UUID id);
}
