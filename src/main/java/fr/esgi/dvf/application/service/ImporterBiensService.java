package fr.esgi.dvf.application.service;

import fr.esgi.dvf.application.port.in.ImporterBiensUseCase;
import fr.esgi.dvf.application.port.out.BienRepositoryPort;
import fr.esgi.dvf.application.port.out.SourceBiensPort;
import fr.esgi.dvf.domain.Bien;

import java.util.List;

public class ImporterBiensService implements ImporterBiensUseCase {

    private final SourceBiensPort source;
    private final BienRepositoryPort repository;
    private final int tailleLot;
    private int position;

    public ImporterBiensService(SourceBiensPort source, BienRepositoryPort repository, int tailleLot) {
        this.source = source;
        this.repository = repository;
        this.tailleLot = tailleLot;
    }

    @Override
    public int importerLotSuivant() {
        List<Bien> biens = source.lire(position, tailleLot);
        position += tailleLot;

        if (!biens.isEmpty()) {
            repository.enregistrer(biens);
        }
        return biens.size();
    }
}
