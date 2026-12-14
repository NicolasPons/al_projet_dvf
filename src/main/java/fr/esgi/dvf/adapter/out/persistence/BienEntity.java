package fr.esgi.dvf.adapter.out.persistence;

import fr.esgi.dvf.domain.Bien;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "bien", indexes = @Index(name = "idx_bien_coordonnees", columnList = "latitude, longitude"))
public class BienEntity {

    @Id
    @GeneratedValue
    private Long id;
    private String idParcelle;
    private String adresseNumero;
    private String adresseNomVoie;
    private String typeLocal;
    private Integer surfaceReelleBati;
    private Integer nombrePieces;
    private Integer surfaceTerrain;
    private Integer nombreLots;
    private double longitude;
    private double latitude;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_mutation")
    private MutationEntity mutation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code_commune")
    private CommuneEntity commune;

    protected BienEntity() {
    }

    static BienEntity depuis(Bien bien, MutationEntity mutation, CommuneEntity commune) {
        BienEntity entity = new BienEntity();
        entity.idParcelle = bien.idParcelle();
        entity.adresseNumero = bien.adresseNumero();
        entity.adresseNomVoie = bien.adresseNomVoie();
        entity.typeLocal = bien.typeLocal();
        entity.surfaceReelleBati = bien.surfaceReelleBati();
        entity.nombrePieces = bien.nombrePieces();
        entity.surfaceTerrain = bien.surfaceTerrain();
        entity.nombreLots = bien.nombreLots();
        entity.longitude = bien.longitude();
        entity.latitude = bien.latitude();
        entity.mutation = mutation;
        entity.commune = commune;
        return entity;
    }

    Bien versDomaine() {
        return new Bien(idParcelle, adresseNumero, adresseNomVoie, typeLocal,
                surfaceReelleBati, nombrePieces, surfaceTerrain, nombreLots,
                longitude, latitude, mutation.versDomaine(), commune.versDomaine());
    }
}
