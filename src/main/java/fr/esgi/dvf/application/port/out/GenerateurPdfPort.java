package fr.esgi.dvf.application.port.out;

import fr.esgi.dvf.domain.Bien;
import fr.esgi.dvf.domain.DemandePdf;

import java.util.List;

public interface GenerateurPdfPort {

    /**
     * @return le contenu du PDF listant les biens trouvés pour la demande
     */
    byte[] generer(DemandePdf demande, List<Bien> biens);
}
