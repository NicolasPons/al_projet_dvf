package fr.esgi.dvf.domain;

/**
 * Bien concerné par une mutation : correspond à une ligne du fichier DVF.
 * Les surfaces et le nombre de pièces peuvent être absents (terrain nu, dépendance...).
 */
public record Bien(
        String idParcelle,
        String adresseNumero,
        String adresseNomVoie,
        String typeLocal,
        Integer surfaceReelleBati,
        Integer nombrePieces,
        Integer surfaceTerrain,
        Integer nombreLots,
        double longitude,
        double latitude,
        Mutation mutation,
        Commune commune) {
}
