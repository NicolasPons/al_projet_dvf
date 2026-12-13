package fr.esgi.dvf.domain;

public record Commune(
        String codeCommune,
        String nomCommune,
        String codePostal,
        String codeDepartement) {
}
