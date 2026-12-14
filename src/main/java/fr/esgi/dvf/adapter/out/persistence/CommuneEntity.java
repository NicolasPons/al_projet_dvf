package fr.esgi.dvf.adapter.out.persistence;

import fr.esgi.dvf.domain.Commune;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "commune")
public class CommuneEntity {

    @Id
    private String codeCommune;
    private String nomCommune;
    private String codePostal;
    private String codeDepartement;

    protected CommuneEntity() {
    }

    static CommuneEntity depuis(Commune commune) {
        CommuneEntity entity = new CommuneEntity();
        entity.codeCommune = commune.codeCommune();
        entity.nomCommune = commune.nomCommune();
        entity.codePostal = commune.codePostal();
        entity.codeDepartement = commune.codeDepartement();
        return entity;
    }

    Commune versDomaine() {
        return new Commune(codeCommune, nomCommune, codePostal, codeDepartement);
    }
}
