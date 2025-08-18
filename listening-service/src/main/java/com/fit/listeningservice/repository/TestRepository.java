package com.fit.listeningservice.repository;

import com.fit.listeningservice.entity.PartContainer;
import com.fit.listeningservice.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TestRepository extends JpaRepository<Test, Long> {
    Optional<Test> findByTestTitleAndPartContainer(String title, PartContainer partContainer);
}
