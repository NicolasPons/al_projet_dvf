package fr.esgi.dvf.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface MutationJpaRepository extends JpaRepository<MutationEntity, String> {
}
