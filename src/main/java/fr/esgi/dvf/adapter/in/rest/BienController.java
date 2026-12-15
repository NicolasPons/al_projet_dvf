package fr.esgi.dvf.adapter.in.rest;

import fr.esgi.dvf.application.port.in.RechercherBiensUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/biens")
@Tag(name = "Biens", description = "Consultation des biens vendus (lecture seule)")
public class BienController {

    private static final int RAYON_MAXIMUM = 5_000;

    private final RechercherBiensUseCase rechercherBiens;

    public BienController(RechercherBiensUseCase rechercherBiens) {
        this.rechercherBiens = rechercherBiens;
    }

    @GetMapping
    @Operation(summary = "Liste les biens vendus autour d'un point")
    public List<BienResponse> rechercher(
            @Parameter(description = "Latitude du centre", example = "45.74386")
            @RequestParam @DecimalMin("-90") @DecimalMax("90") double latitude,

            @Parameter(description = "Longitude du centre", example = "4.87309")
            @RequestParam @DecimalMin("-180") @DecimalMax("180") double longitude,

            @Parameter(description = "Rayon de recherche en mètres", example = "500")
            @RequestParam @Positive @Max(RAYON_MAXIMUM) int rayon) {

        return rechercherBiens.rechercher(latitude, longitude, rayon).stream()
                .map(BienResponse::depuis)
                .toList();
    }
}
