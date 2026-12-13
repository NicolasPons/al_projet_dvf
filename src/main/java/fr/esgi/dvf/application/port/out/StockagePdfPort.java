package fr.esgi.dvf.application.port.out;

public interface StockagePdfPort {

    void enregistrer(String nomFichier, byte[] contenu);

    byte[] lire(String nomFichier);
}
