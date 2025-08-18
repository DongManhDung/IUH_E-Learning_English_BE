package com.fit.readingservice.repository;

import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    @Query(value = "SELECT DISTINCT section_title FROM section", nativeQuery = true)
    List<String> findAllSectionTitle();

    @Query(value = "SELECT DISTINCT type FROM section", nativeQuery = true)
    List<String> findAllSectionType();

    List<Section> findBySectionTitle(SectionTitle sectionTitle);
}
