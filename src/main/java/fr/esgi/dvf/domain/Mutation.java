package fr.esgi.dvf.domain;

import java.time.LocalDate;

/**
 * Opération immobilière (vente, échange...) portant sur un ou plusieurs biens.
 */
public record Mutation(
        String idMutation,
        LocalDate dateMutation,
        String natureMutation,
        Double valeurFonciere) {
}
