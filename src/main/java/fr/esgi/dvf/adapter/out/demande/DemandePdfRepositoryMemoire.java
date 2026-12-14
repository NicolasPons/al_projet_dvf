package fr.esgi.dvf.adapter.out.demande;

import fr.esgi.dvf.application.port.out.DemandePdfRepositoryPort;
import fr.esgi.dvf.domain.DemandePdf;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DemandePdfRepositoryMemoire implements DemandePdfRepositoryPort {

    private final Map<UUID, DemandePdf> demandes = new ConcurrentHashMap<>();

    @Override
    public void enregistrer(DemandePdf demande) {
        demandes.put(demande.getId(), demande);
    }

    @Override
    public Optional<DemandePdf> trouver(UUID id) {
        return Optional.ofNullable(demandes.get(id));
    }
}