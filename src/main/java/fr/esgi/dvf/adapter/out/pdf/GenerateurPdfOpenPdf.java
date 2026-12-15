//By Léo Piton M1 AL
package fr.esgi.dvf.adapter.out.pdf;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import fr.esgi.dvf.application.port.out.GenerateurPdfPort;
import fr.esgi.dvf.domain.Bien;
import fr.esgi.dvf.domain.Commune;
import fr.esgi.dvf.domain.DemandePdf;
import fr.esgi.dvf.domain.Mutation;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class GenerateurPdfOpenPdf implements GenerateurPdfPort {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Font TITRE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
    private static final Font ENTETE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
    private static final Font TEXTE = FontFactory.getFont(FontFactory.HELVETICA, 9);
    private static final Font NOTE = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);
    private static final Color BLEU = new Color(31, 78, 121);

    @Override
    public byte[] generer(DemandePdf demande, List<Bien> biens) {
        List<List<Bien>> mutations = regrouperParMutation(biens);

        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
        try {
            PdfWriter.getInstance(document, sortie);
            document.open();
            ajouterEntete(document, demande, mutations.size());
            if (mutations.isEmpty()) {
                document.add(new Paragraph("Aucune transaction trouvée dans cette zone.", TEXTE));
            } else {
                document.add(tableau(mutations));
            }
            document.add(new Paragraph(
                    "La valeur foncière est le prix total de la vente, tous biens confondus. "
                  + "Source : Demandes de valeurs foncières géolocalisées (data.gouv.fr).", NOTE));
        } catch (DocumentException e) {
            throw new IllegalStateException("Impossible de générer le PDF", e);
        } finally {
            document.close();
        }
        return sortie.toByteArray();
    }

    private List<List<Bien>> regrouperParMutation(List<Bien> biens) {
        Map<String, List<Bien>> parMutation = biens.stream().collect(Collectors.groupingBy(
                b -> b.mutation().idMutation(), LinkedHashMap::new, Collectors.toList()));

        return parMutation.values().stream()
                .sorted(Comparator.comparing(
                        (List<Bien> groupe) -> groupe.get(0).mutation().dateMutation(),
                        Comparator.nullsLast(Comparator.<LocalDate>reverseOrder())))
                .toList();
    }

    private void ajouterEntete(Document document, DemandePdf demande, int nombre) {
        document.add(new Paragraph("Transactions immobilières (DVF)", TITRE));
        document.add(new Paragraph(String.format(Locale.FRANCE,
                "Zone : latitude %.5f, longitude %.5f, rayon %d m", 
                demande.getLatitude(), demande.getLongitude(), demande.getRayon()), TEXTE));
        document.add(new Paragraph("Généré le " + LocalDateTime.now().format(DATE_HEURE)
                + " · " + nombre + " mutation(s)", TEXTE));
        document.add(Chunk.NEWLINE);
    }

    private PdfPTable tableau(List<List<Bien>> mutations) {
        PdfPTable table = new PdfPTable(new float[]{1.2f, 1.8f, 1.4f, 3.5f, 3f});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);   

        for (String titre : List.of("Date", "Nature", "Valeur foncière", "Adresse(s)", "Bien(s)")) {
            PdfPCell cellule = new PdfPCell(new Phrase(titre, ENTETE));
            cellule.setBackgroundColor(BLEU);
            cellule.setPadding(5);
            table.addCell(cellule);
        }

        NumberFormat euros = NumberFormat.getCurrencyInstance(Locale.FRANCE);
        for (List<Bien> groupe : mutations) {
            Mutation m = groupe.get(0).mutation();
            table.addCell(cellule(m.dateMutation() == null ? "" : m.dateMutation().format(DATE)));
            table.addCell(cellule(texte(m.natureMutation())));
            table.addCell(cellule(m.valeurFonciere() == null ? "Non renseignée" : euros.format(m.valeurFonciere())));
            table.addCell(cellule(groupe.stream().map(this::adresse).distinct().collect(Collectors.joining("\n"))));
            table.addCell(cellule(groupe.stream().map(this::description).collect(Collectors.joining("\n"))));
        }
        return table;
    }

    private PdfPCell cellule(String valeur) {
        PdfPCell cellule = new PdfPCell(new Phrase(valeur, TEXTE));
        cellule.setPadding(4);
        return cellule;
    }

    private String adresse(Bien b) {
        Commune c = b.commune();
        String rue = (texte(b.adresseNumero()) + " " + texte(b.adresseNomVoie())).trim();
        String ville = c == null ? "" : (texte(c.codePostal()) + " " + texte(c.nomCommune())).trim();
        return rue.isEmpty() ? ville : rue + ", " + ville;
    }

    private String description(Bien b) {
        StringBuilder sb = new StringBuilder(b.typeLocal() == null ? "Terrain / sans local" : b.typeLocal());
        if (b.surfaceReelleBati() != null) sb.append(" · ").append(b.surfaceReelleBati()).append(" m²");
        if (b.nombrePieces() != null && b.nombrePieces() > 0) sb.append(" · ").append(b.nombrePieces()).append(" p.");
        if (b.surfaceTerrain() != null) sb.append(" · terrain ").append(b.surfaceTerrain()).append(" m²");
        return sb.toString();
    }

    private String texte(String valeur) {
        return valeur == null ? "" : valeur;
    }
}