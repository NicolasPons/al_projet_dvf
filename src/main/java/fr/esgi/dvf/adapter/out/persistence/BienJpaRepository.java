package fr.esgi.dvf.adapter.out.persistence;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface BienJpaRepository extends JpaRepository<BienEntity, Long> {

    @EntityGraph(attributePaths = {"mutation", "commune"})
    List<BienEntity> findByLatitudeBetweenAndLongitudeBetween(double latitudeMin, double latitudeMax,
                                                             double longitudeMin, double longitudeMax);
}
