//By Léo Piton M1 AL
package fr.esgi.dvf.adapter.in.web;

import fr.esgi.dvf.application.port.in.DemanderPdfUseCase;
import fr.esgi.dvf.domain.DemandePdf;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.NoSuchElementException;
import java.util.UUID;

@Controller
public class PdfController {

    private final DemanderPdfUseCase demanderPdf;

    public PdfController(DemanderPdfUseCase demanderPdf) {
        this.demanderPdf = demanderPdf;
    }

    @GetMapping("/")
    public String afficherFormulaire() {
        return "formulaire";
    }

    @PostMapping("/pdf")
    public String demanderPdf(@RequestParam double latitude,
                              @RequestParam double longitude,
                              @RequestParam int rayon,
                              Model model) {
        try {
            DemandePdf demande = demanderPdf.demander(latitude, longitude, rayon);
            return "redirect:/pdf/" + demande.getId();          // Post/Redirect/Get
        } catch (IllegalArgumentException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("latitude", latitude);
            model.addAttribute("longitude", longitude);
            model.addAttribute("rayon", rayon);
            return "formulaire";
        }
    }

    @GetMapping("/pdf/{id}")
    public String suivreDemande(@PathVariable UUID id, Model model) {
        DemandePdf demande = demanderPdf.consulter(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        model.addAttribute("demande", demande);
        return "suivi";
    }

    @GetMapping("/pdf/{id}/fichier")
    public ResponseEntity<byte[]> telechargerPdf(@PathVariable UUID id) {
        try {
            byte[] pdf = demanderPdf.telecharger(id);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"dvf-" + id + ".pdf\"")
                    .body(pdf);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }
}