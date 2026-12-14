//By Léo Piton M1 AL
@Configuration
public class BeanConfig {

    @Bean
    DemanderPdfUseCase demanderPdfUseCase(DemandePdfRepositoryPort demandes,
                                          FileAttentePort fileAttente,
                                          GenerateurPdfPort generateur,
                                          StockagePdfPort stockage,
                                          RechercherBiensUseCase recherche) {
        return new DemanderPdfService(demandes, fileAttente, generateur, stockage, recherche);
    }
}