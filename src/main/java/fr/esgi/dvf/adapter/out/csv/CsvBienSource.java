package fr.esgi.dvf.adapter.out.csv;

import fr.esgi.dvf.application.port.out.SourceBiensPort;
import fr.esgi.dvf.domain.Bien;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.zip.GZIPInputStream;

/**
 * Lit le fichier DVF compressé (.csv.gz). Il est téléchargé une seule fois,
 * puis relu depuis le disque à chaque import.
 */
@Component
public class CsvBienSource implements SourceBiensPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(CsvBienSource.class);
    private static final int LIGNE_EN_TETE = 1;

    private final URI urlSource;
    private final Path fichierLocal;
    private final ConvertisseurLigneDvf convertisseur = new ConvertisseurLigneDvf();

    public CsvBienSource(@Value("${dvf.import.url-source}") URI urlSource,
                         @Value("${dvf.import.fichier-local}") Path fichierLocal) {
        this.urlSource = urlSource;
        this.fichierLocal = fichierLocal;
    }

    @Override
    public List<Bien> lire(int debut, int nombre) {
        telechargerSiAbsent();

        try (BufferedReader lecteur = ouvrirFichier()) {
            return lecteur.lines()
                    .skip(LIGNE_EN_TETE + (long) debut)
                    .limit(nombre)
                    .map(convertisseur::convertir)
                    .flatMap(Optional::stream)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture du fichier DVF impossible : " + fichierLocal, e);
        }
    }

    private BufferedReader ouvrirFichier() throws IOException {
        InputStream fichierDecompresse = new GZIPInputStream(Files.newInputStream(fichierLocal));
        return new BufferedReader(new InputStreamReader(fichierDecompresse, StandardCharsets.UTF_8));
    }

    private void telechargerSiAbsent() {
        if (Files.exists(fichierLocal)) {
            return;
        }
        LOGGER.info("Téléchargement du fichier DVF depuis {}", urlSource);
        try (HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()) {
            Path fichierTemporaire = fichierLocal.resolveSibling(fichierLocal.getFileName() + ".part");
            Files.createDirectories(fichierLocal.toAbsolutePath().getParent());
            client.send(HttpRequest.newBuilder(urlSource).build(), HttpResponse.BodyHandlers.ofFile(fichierTemporaire));
            Files.move(fichierTemporaire, fichierLocal);
            LOGGER.info("Fichier DVF enregistré dans {}", fichierLocal.toAbsolutePath());
        } catch (IOException e) {
            throw new UncheckedIOException("Téléchargement du fichier DVF impossible", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Téléchargement du fichier DVF interrompu", e);
        }
    }
}
