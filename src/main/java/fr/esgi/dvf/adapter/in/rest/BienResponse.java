package fr.esgi.dvf.adapter.in.rest;

import fr.esgi.dvf.domain.Bien;

import java.time.LocalDate;

/**
 * Format JSON renvoyé par l'API : le domaine peut évoluer sans changer le contrat de l'API.
 */
public record BienResponse(
        String idMutation,
        LocalDate dateMutation,
        String natureMutation,
        Double valeurFonciere,
        String adresse,
        String codePostal,
        String nomCommune,
        String typeLocal,
        Integer surfaceReelleBati,
        Integer nombrePieces,
        double latitude,
        double longitude) {

    public static BienResponse depuis(Bien bien) {
        return new BienResponse(
                bien.mutation().idMutation(),
                bien.mutation().dateMutation(),
                bien.mutation().natureMutation(),
                bien.mutation().valeurFonciere(),
                adresse(bien),
                bien.commune().codePostal(),
                bien.commune().nomCommune(),
                bien.typeLocal(),
                bien.surfaceReelleBati(),
                bien.nombrePieces(),
                bien.latitude(),
                bien.longitude());
    }

    private static String adresse(Bien bien) {
        if (bien.adresseNumero() == null) {
            return bien.adresseNomVoie();
        }
        return bien.adresseNumero() + " " + bien.adresseNomVoie();
    }
}
