package com.fit.listeningservice.repository;

import com.fit.listeningservice.entity.PartContainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PartContainerRepository extends JpaRepository<PartContainer, Long> {
    Optional<PartContainer> findByPart(String part);
}
