package com.fit.writingservice.repository;

import com.fit.writingservice.constant.Level;
import com.fit.writingservice.entity.Writing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WritingRepository extends JpaRepository<Writing, Long> {
    List<Writing> findByLevel(Level level);

    // Tìm các bài viết theo cả title và requirement chứa keyword
    List<Writing> findByTitleContainingIgnoreCaseOrRequirementContainingIgnoreCase(String titleKeyword, String requirementKeyword);

    // Lấy ngẫu nhiên một bài viết theo level
    @Query(value = "SELECT * FROM writings WHERE level = :level ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    Writing findRandomByLevel(@Param("level") String level);

    Page<Writing> findByLevel(Level level, Pageable pageable);

}
