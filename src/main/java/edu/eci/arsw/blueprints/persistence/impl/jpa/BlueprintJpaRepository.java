package edu.eci.arsw.blueprints.persistence.impl.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlueprintJpaRepository extends JpaRepository<BlueprintJpaEntity, Long> {
    Optional<BlueprintJpaEntity> findByAuthorAndName(String author, String name);
    List<BlueprintJpaEntity> findByAuthor(String author);
    boolean existsByAuthorAndName(String author, String name);
}
