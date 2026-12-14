package fr.esgi.dvf.adapter.out.persistence;

import fr.esgi.dvf.domain.Mutation;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "mutation")
public class MutationEntity {

    @Id
    private String idMutation;
    private LocalDate dateMutation;
    private String natureMutation;
    private Double valeurFonciere;

    protected MutationEntity() {
    }

    static MutationEntity depuis(Mutation mutation) {
        MutationEntity entity = new MutationEntity();
        entity.idMutation = mutation.idMutation();
        entity.dateMutation = mutation.dateMutation();
        entity.natureMutation = mutation.natureMutation();
        entity.valeurFonciere = mutation.valeurFonciere();
        return entity;
    }

    Mutation versDomaine() {
        return new Mutation(idMutation, dateMutation, natureMutation, valeurFonciere);
    }
}
