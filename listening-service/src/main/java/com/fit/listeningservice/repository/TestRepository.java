package com.fit.listeningservice.repository;

import com.fit.listeningservice.dto.TestSummaryDTO;
import com.fit.listeningservice.entity.PartContainer;
import com.fit.listeningservice.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestRepository extends JpaRepository<Test, Long> {
    Optional<Test> findByTestTitleAndPartContainer(String title, PartContainer partContainer);

    @Query("SELECT new com.fit.listeningservice.dto.TestSummaryDTO(t.id, t.testTitle, t.part) " +
            "FROM Test t JOIN t.partContainer p WHERE p.part = :part")
    List<TestSummaryDTO> findTestSummariesByPart(@Param("part") String part);

    Optional<Test> findByTestTitleAndPart(String testTitle, String part);
}
