package fr.esgi.dvf.application.port.out;

import fr.esgi.dvf.domain.Bien;

import java.util.List;

public interface SourceBiensPort {

    /**
     * Lit des lignes du fichier DVF (en-tête non compté).
     *
     * @param debut  numéro de la première ligne à lire, en partant de 0
     * @param nombre nombre de lignes à lire
     * @return les biens lus, liste vide une fois la fin du fichier atteinte
     */
    List<Bien> lire(int debut, int nombre);
}
