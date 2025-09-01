package org.example.urlcompactor.repository;

import org.example.urlcompactor.entity.Link;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LinkRepository extends JpaRepository<Link, Long> {
    boolean existsById(UUID id);
    boolean existsBySlug(String slug);

    Optional<Link> findById(UUID id);
    Optional<Link> findBySlug(String slug);

    void deleteById(UUID id);
}
