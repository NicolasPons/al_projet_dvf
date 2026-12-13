package fr.esgi.dvf.application.port.in;

public interface ImporterBiensUseCase {

    /**
     * Importe le lot de lignes suivant du fichier DVF.
     *
     * @return le nombre de biens enregistrés
     */
    int importerLotSuivant();
}
