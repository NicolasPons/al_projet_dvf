package fr.esgi.dvf.adapter.out.csv;

import fr.esgi.dvf.domain.Bien;
import fr.esgi.dvf.domain.Commune;
import fr.esgi.dvf.domain.Mutation;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Transforme une ligne du fichier DVF en {@link Bien}.
 * Les numéros de colonnes correspondent à l'en-tête du fichier DVF géolocalisé.
 */
class ConvertisseurLigneDvf {

    private static final String SEPARATEUR = ",";

    private static final int ID_MUTATION = 0;
    private static final int DATE_MUTATION = 1;
    private static final int NATURE_MUTATION = 3;
    private static final int VALEUR_FONCIERE = 4;
    private static final int ADRESSE_NUMERO = 5;
    private static final int ADRESSE_NOM_VOIE = 7;
    private static final int CODE_POSTAL = 9;
    private static final int CODE_COMMUNE = 10;
    private static final int NOM_COMMUNE = 11;
    private static final int CODE_DEPARTEMENT = 12;
    private static final int ID_PARCELLE = 15;
    private static final int NOMBRE_LOTS = 28;
    private static final int TYPE_LOCAL = 30;
    private static final int SURFACE_REELLE_BATI = 31;
    private static final int NOMBRE_PIECES = 32;
    private static final int SURFACE_TERRAIN = 37;
    private static final int LONGITUDE = 38;
    private static final int LATITUDE = 39;

    /**
     * @return le bien, ou vide si la ligne n'a pas de coordonnées (inutile pour une recherche par zone)
     */
    Optional<Bien> convertir(String ligne) {
        String[] colonnes = ligne.split(SEPARATEUR, -1);

        if (colonnes[LONGITUDE].isEmpty() || colonnes[LATITUDE].isEmpty()) {
            return Optional.empty();
        }

        Mutation mutation = new Mutation(
                colonnes[ID_MUTATION],
                LocalDate.parse(colonnes[DATE_MUTATION]),
                texte(colonnes[NATURE_MUTATION]),
                decimal(colonnes[VALEUR_FONCIERE]));

        Commune commune = new Commune(
                colonnes[CODE_COMMUNE],
                texte(colonnes[NOM_COMMUNE]),
                texte(colonnes[CODE_POSTAL]),
                texte(colonnes[CODE_DEPARTEMENT]));

        return Optional.of(new Bien(
                texte(colonnes[ID_PARCELLE]),
                texte(colonnes[ADRESSE_NUMERO]),
                texte(colonnes[ADRESSE_NOM_VOIE]),
                texte(colonnes[TYPE_LOCAL]),
                entier(colonnes[SURFACE_REELLE_BATI]),
                entier(colonnes[NOMBRE_PIECES]),
                entier(colonnes[SURFACE_TERRAIN]),
                entier(colonnes[NOMBRE_LOTS]),
                Double.parseDouble(colonnes[LONGITUDE]),
                Double.parseDouble(colonnes[LATITUDE]),
                mutation,
                commune));
    }

    private static String texte(String valeur) {
        return valeur.isEmpty() ? null : valeur;
    }

    private static Integer entier(String valeur) {
        return valeur.isEmpty() ? null : Integer.valueOf(valeur);
    }

    private static Double decimal(String valeur) {
        return valeur.isEmpty() ? null : Double.valueOf(valeur);
    }
}
