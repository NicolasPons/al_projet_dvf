package fr.esgi.dvf.adapter.out.persistence;

import fr.esgi.dvf.application.port.out.BienRepositoryPort;
import fr.esgi.dvf.domain.Bien;
import fr.esgi.dvf.domain.Commune;
import fr.esgi.dvf.domain.Mutation;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class BienRepositoryAdapter implements BienRepositoryPort {

    private final BienJpaRepository bienJpaRepository;
    private final MutationJpaRepository mutationJpaRepository;
    private final CommuneJpaRepository communeJpaRepository;

    public BienRepositoryAdapter(BienJpaRepository bienJpaRepository,
                                 MutationJpaRepository mutationJpaRepository,
                                 CommuneJpaRepository communeJpaRepository) {
        this.bienJpaRepository = bienJpaRepository;
        this.mutationJpaRepository = mutationJpaRepository;
        this.communeJpaRepository = communeJpaRepository;
    }

    /**
     * Plusieurs biens partagent souvent la même mutation ou la même commune :
     * chacune n'est enregistrée qu'une fois, puis réutilisée par tous ses biens.
     */
    @Override
    @Transactional
    public void enregistrer(List<Bien> biens) {
        Map<String, MutationEntity> mutations = new HashMap<>();
        Map<String, CommuneEntity> communes = new HashMap<>();

        List<BienEntity> entites = biens.stream()
                .map(bien -> BienEntity.depuis(bien,
                        mutations.computeIfAbsent(bien.mutation().idMutation(), id -> enregistrer(bien.mutation())),
                        communes.computeIfAbsent(bien.commune().codeCommune(), code -> enregistrer(bien.commune()))))
                .toList();

        bienJpaRepository.saveAll(entites);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Bien> chercherDansZone(double latitudeMin, double latitudeMax,
                                       double longitudeMin, double longitudeMax) {
        return bienJpaRepository
                .findByLatitudeBetweenAndLongitudeBetween(latitudeMin, latitudeMax, longitudeMin, longitudeMax)
                .stream()
                .map(BienEntity::versDomaine)
                .toList();
    }

    private MutationEntity enregistrer(Mutation mutation) {
        return mutationJpaRepository.save(MutationEntity.depuis(mutation));
    }

    private CommuneEntity enregistrer(Commune commune) {
        return communeJpaRepository.save(CommuneEntity.depuis(commune));
    }
}
